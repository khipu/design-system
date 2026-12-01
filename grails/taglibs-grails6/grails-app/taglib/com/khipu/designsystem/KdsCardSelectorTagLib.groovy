package com.khipu.designsystem

/**
 * Port of `KdsCardSelector.tsx`'s radio variant (`.kds-card-selector--radio`): a native
 * `<input type="radio">` with its `<label>` as the title and the rest described via
 * `aria-describedby`. The plain-button variant isn't covered: every onboarding use case
 * (KTUF-536) is a radio group.
 *
 * The body is markup of confianza (not escaped): it goes into
 * `.kds-card-selector-details` and the div is omitted entirely when the body is empty.
 */
class KdsCardSelectorTagLib implements TaglibAttributes {
    static namespace = 'kds'

    def cardSelectorGroup = { attrs, body ->
        String label = requiredTextOrCode(attrs, 'label', 'labelCode', 'cardSelectorGroup')
        String layout = (attrs.remove('layout') ?: 'grid').toString()

        def classes = ['kds-card-selector-group']
        if (layout == 'list') classes << 'kds-card-selector-group--list'

        out << "<div class=\"${classes.join(' ')}\" role=\"radiogroup\" aria-label=\"${label}\">"
        out << body()
        out << '</div>'
    }

    def cardSelector = { attrs, body ->
        String id = requiredAttr(attrs, 'id', 'cardSelector')
        String name = requiredAttr(attrs, 'name', 'cardSelector')
        String value = requiredAttr(attrs, 'value', 'cardSelector')
        String title = requiredTextOrCode(attrs, 'title', 'titleCode', 'cardSelector')
        String description = resolveOptional(attrs, 'description', 'descriptionCode')
        String badge = resolveOptional(attrs, 'badge', 'badgeCode')
        String badgeColor = (attrs.remove('badgeColor') ?: 'info').toString().encodeAsHTML()
        String icon = attrs.remove('icon')?.toString()
        String layout = (attrs.remove('layout') ?: 'stacked').toString()
        boolean checked = boolAttr(attrs, 'checked')
        boolean required = boolAttr(attrs, 'required')
        boolean disabled = boolAttr(attrs, 'disabled')

        String idEsc = id.encodeAsHTML()

        def classes = ['kds-card-selector', 'kds-card-selector--radio']
        if (layout == 'row' || layout == 'compact') classes << 'kds-card-selector--row'
        if (layout == 'compact') classes << 'kds-card-selector--compact'

        def describedBy = []
        if (badge) describedBy << "${idEsc}-badge"
        if (description) describedBy << "${idEsc}-description"

        out << "<div class=\"${classes.join(' ')}\">"
        out << "<input type=\"radio\" class=\"kds-card-selector-radio\" id=\"${idEsc}\" name=\"${name.encodeAsHTML()}\" value=\"${value.encodeAsHTML()}\""
        if (describedBy) out << " aria-describedby=\"${describedBy.join(' ')}\""
        if (required) out << ' required'
        if (checked) out << ' checked'
        if (disabled) out << ' disabled'
        out << '/>'
        if (icon) out << "<span class=\"kds-card-selector-icon\" aria-hidden=\"true\"><i class=\"material-symbols-outlined\">${icon.encodeAsHTML()}</i></span>"
        if (badge) out << "<span class=\"kds-card-selector-badge kds-card-selector-badge--${badgeColor}\" id=\"${idEsc}-badge\">${badge}</span>"
        out << "<label for=\"${idEsc}\" class=\"kds-card-selector-title\">${title}</label>"
        if (description) out << "<span class=\"kds-card-selector-description\" id=\"${idEsc}-description\">${description}</span>"
        String bodyContent = body()?.toString()
        if (bodyContent?.trim()) out << "<div class=\"kds-card-selector-details\">${bodyContent}</div>"
        out << '</div>'
    }
}
