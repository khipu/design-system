package com.khipu.designsystem

/**
 * Port of `KdsContract.tsx`: a scrollable, focusable contract region plus an "I accept"
 * checkbox the bundle's `Khipu.initContract` (`khipu-beercss.js`, already loaded by
 * payment) enables on reaching the end. The tag emits no JS of its own.
 *
 * **The body is NOT escaped**: it must only ever be the system's own contract template
 * (e.g. `${raw(contractContent)}`), never data entered by the user - the same rule as
 * `kds:button`/`kds:card`'s trusted bodies, but stricter: here there is no further markup
 * expected around it, just the rendered contract text.
 */
class KdsContractTagLib implements TaglibAttributes {
    static namespace = 'kds'

    def contract = { attrs, body ->
        String id = requiredAttr(attrs, 'id', 'contract')
        String name = requiredAttr(attrs, 'name', 'contract')
        String contentLabel = requiredTextOrCode(attrs, 'contentLabel', 'contentLabelCode', 'contract')
        String acceptLabel = requiredTextOrCode(attrs, 'acceptLabel', 'acceptLabelCode', 'contract')
        String hint = resolveOptional(attrs, 'hint', 'hintCode')

        String idEsc = id.encodeAsHTML()
        String nameEsc = name.encodeAsHTML()

        out << '<div class="kds-contract" data-kds-contract>'
        out << "<div class=\"kds-contract-content\" role=\"region\" tabindex=\"0\" aria-label=\"${contentLabel}\">"
        out << body()
        out << '</div>'
        out << '<label class="checkbox kds-contract-accept">'
        out << "<input type=\"checkbox\" id=\"${idEsc}-accept\" name=\"${nameEsc}\""
        if (hint) out << " aria-describedby=\"${idEsc}-hint\""
        out << '/>'
        out << "<span>${acceptLabel}</span>"
        out << '</label>'
        if (hint) out << "<div class=\"kds-contract-hint\" id=\"${idEsc}-hint\">${hint}</div>"
        out << '</div>'
    }
}
