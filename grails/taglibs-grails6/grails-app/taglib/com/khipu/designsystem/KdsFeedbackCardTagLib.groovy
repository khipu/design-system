package com.khipu.designsystem

/**
 * Port of `KdsFeedbackCard.tsx`: an optional question with a submit button that flips, in
 * the same `aria-live="polite"` region, to a thank-you state. In GSP there is no client
 * "enable on choice" JS: that's left to `required` on the field in the body (React's
 * `disabled` submit has no GSP equivalent here, so the button is never emitted disabled).
 *
 * The body (the field(s)) is only evaluated when not submitted - once submitted, the tag
 * doesn't even call it, matching React dropping the form entirely in that state.
 */
class KdsFeedbackCardTagLib implements TaglibAttributes {
    static namespace = 'kds'

    def feedbackCard = { attrs, body ->
        String id = requiredAttr(attrs, 'id', 'feedbackCard')
        boolean submitted = boolAttr(attrs, 'submitted')
        String icon = attrs.remove('icon')?.toString()

        String title
        String description
        if (submitted) {
            title = requiredTextOrCode(attrs, 'thanksTitle', 'thanksTitleCode', 'feedbackCard')
            description = resolveOptional(attrs, 'thanksDescription', 'thanksDescriptionCode')
        } else {
            title = requiredTextOrCode(attrs, 'title', 'titleCode', 'feedbackCard')
            description = resolveOptional(attrs, 'description', 'descriptionCode')
        }

        String idEsc = id.encodeAsHTML()
        String resolvedIcon = (submitted ? 'check' : ((icon && icon.trim()) ? icon.trim() : 'auto_awesome')).encodeAsHTML()

        def classes = ['kds-feedback-card']
        if (submitted) classes << 'kds-feedback-card--submitted'

        out << "<section class=\"${classes.join(' ')}\" aria-labelledby=\"${idEsc}-title\" aria-live=\"polite\">"
        out << "<span class=\"kds-feedback-card-icon\" aria-hidden=\"true\"><i class=\"material-symbols-outlined\">${resolvedIcon}</i></span>"
        out << '<div class="kds-feedback-card-body">'
        out << '<div class="kds-feedback-card-text">'
        out << "<div class=\"kds-feedback-card-title\" id=\"${idEsc}-title\"${submitted ? ' tabindex="-1"' : ''}>${title}</div>"
        if (description) out << "<div class=\"kds-feedback-card-description\">${description}</div>"
        out << '</div>'
        if (!submitted) {
            out << body()
            String submitLabelCode = (attrs.remove('submitLabelCode') ?: 'default.button.send.label').toString()
            String submitLabel = attrs.remove('submitLabel')?.toString()
            String resolvedSubmitLabel = (submitLabel && submitLabel.trim()) ?
                submitLabel.encodeAsHTML() : message(code: submitLabelCode, default: submitLabelCode.encodeAsHTML())
            out << "<button type=\"submit\" class=\"kds-btn kds-btn-outlined\"><span class=\"kds-btn-label\">${resolvedSubmitLabel}</span></button>"
        }
        out << '</div>'
        out << '</section>'
    }
}
