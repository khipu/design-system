package com.khipu.designsystem

/**
 * Port of `KdsConsentCard.tsx`: bank-authorization screen ("Khipu solicita acceso a
 * {banco}"), its sections and the accept/reject submits. `loading` is React-only client
 * state and has no GSP equivalent; the tag does not emit the form itself (it goes inside
 * the view's own `g:form`).
 *
 * `sections` is `[[title | titleCode, items: [[icon?, text | code]]]]`: plain data maps,
 * not Grails tag attrs, so they're resolved with their own (non-removing) helper rather
 * than the `TaglibAttributes` trait's attrs-map ones.
 */
class KdsConsentCardTagLib implements TaglibAttributes {
    static namespace = 'kds'

    def consentCard = { attrs, body ->
        String id = requiredAttr(attrs, 'id', 'consentCard')
        String requester = requiredAttr(attrs, 'requester', 'consentCard')
        String resource = requiredAttr(attrs, 'resource', 'consentCard')
        def sections = attrs.remove('sections')
        if (sections == null) throwTagError('kds:consentCard: falta el atributo sections')
        String subtitle = resolveOptional(attrs, 'subtitle', 'subtitleCode')

        String requestsAccessCode = (attrs.remove('requestsAccessCode') ?: 'consent.requestsAccessTo').toString()
        String requestsAccess = message(code: requestsAccessCode, default: requestsAccessCode.encodeAsHTML())
        String acceptCode = (attrs.remove('acceptCode') ?: 'consent.accept').toString()
        String accept = message(code: acceptCode, default: acceptCode.encodeAsHTML())
        String rejectCode = (attrs.remove('rejectCode') ?: 'consent.reject').toString()
        String reject = message(code: rejectCode, default: rejectCode.encodeAsHTML())

        String idEsc = id.encodeAsHTML()
        String requesterEsc = requester.encodeAsHTML()
        String resourceEsc = resource.encodeAsHTML()

        out << "<section class=\"kds-card-elevated kds-consent-card\" aria-labelledby=\"${idEsc}-title\">"
        out << '<div class="kds-consent-card-header">'
        String logo = body()?.toString()
        if (logo?.trim()) out << "<div class=\"kds-consent-card-logo\">${logo}</div>"
        out << "<div class=\"kds-consent-card-title\" role=\"heading\" aria-level=\"2\" id=\"${idEsc}-title\">"
        out << "<strong>${requesterEsc}</strong> ${requestsAccess} <strong>${resourceEsc}</strong>"
        out << '</div>'
        if (subtitle) out << "<div class=\"kds-consent-card-subtitle\">${subtitle}</div>"
        out << '</div>'
        out << '<div class="kds-consent-card-body">'
        sections.eachWithIndex { section, i ->
            String sectionTitle = resolveMapText(section, 'title', 'titleCode')
            out << "<div class=\"kds-consent-card-section\" role=\"group\" aria-labelledby=\"${idEsc}-s${i}\">"
            out << "<div class=\"kds-consent-card-section-title\" role=\"heading\" aria-level=\"3\" id=\"${idEsc}-s${i}\">${sectionTitle}</div>"
            out << '<ul class="kds-consent-card-items">'
            (section.items ?: []).each { item ->
                String icon = item.icon?.toString()
                String text = resolveMapText(item, 'text', 'code')
                out << '<li class="kds-consent-card-item">'
                if (icon) out << "<i class=\"material-symbols-outlined\" aria-hidden=\"true\">${icon.encodeAsHTML()}</i>"
                out << "<span>${text}</span>"
                out << '</li>'
            }
            out << '</ul>'
            out << '</div>'
        }
        out << '<div class="kds-consent-card-actions">'
        out << "<button type=\"submit\" class=\"kds-btn kds-btn-primary kds-btn-block\" name=\"decision\" value=\"accept\"><span class=\"kds-btn-label\">${accept}</span></button>"
        out << "<button type=\"submit\" class=\"kds-btn kds-btn-outlined kds-btn-block\" name=\"decision\" value=\"reject\"><span class=\"kds-btn-label\">${reject}</span></button>"
        out << '</div>'
        out << '</div>'
        out << '</section>'
    }

    private String resolveMapText(Map data, String textKey, String codeKey) {
        def text = data[textKey]
        def code = data[codeKey]
        if (text != null && text.toString().trim()) return text.toString().encodeAsHTML()
        if (code != null && code.toString().trim()) {
            String resolvedCode = code.toString()
            return message(code: resolvedCode, default: resolvedCode.encodeAsHTML())
        }
        null
    }
}
