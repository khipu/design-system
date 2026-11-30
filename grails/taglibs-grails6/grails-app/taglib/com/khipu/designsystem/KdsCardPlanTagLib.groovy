package com.khipu.designsystem

/**
 * Port of `KdsCardPlan.tsx`'s onboarding-relevant shape: an informational card, or - with
 * `name`+`value` - a `.kds-card-plan--selectable` radio option (React's `action` slot is
 * out of scope; it isn't used in the onboarding flow, KTUF-536).
 */
class KdsCardPlanTagLib implements TaglibAttributes {
    static namespace = 'kds'

    def cardPlanGroup = { attrs, body ->
        String label = requiredTextOrCode(attrs, 'label', 'labelCode', 'cardPlanGroup')

        out << "<div class=\"kds-card-plan-group\" role=\"radiogroup\" aria-label=\"${label}\">"
        out << body()
        out << '</div>'
    }

    def cardPlan = { attrs, body ->
        String name = attrs.remove('name')?.toString()
        String value = attrs.remove('value')?.toString()
        boolean selectable = (name as boolean) && (value != null)

        String id = attrs.remove('id')?.toString()
        if (selectable && !id) throwTagError('kds:cardPlan: falta el atributo id')

        String title = requiredAttr(attrs, 'title', 'cardPlan')
        String price = requiredAttr(attrs, 'price', 'cardPlan')
        String period = optionalText(attrs, 'period')
        String description = optionalText(attrs, 'description')
        boolean recommended = boolAttr(attrs, 'recommended')
        String badge = resolveOptional(attrs, 'badge', 'badgeCode')
        boolean checked = boolAttr(attrs, 'checked')
        boolean required = boolAttr(attrs, 'required')
        boolean checkFeatures = boolAttr(attrs, 'checkFeatures')
        def featuresRaw = attrs.remove('features')
        def features = featuresRaw instanceof Collection ? featuresRaw : (featuresRaw ? [featuresRaw] : [])

        String idEsc = selectable ? id.encodeAsHTML() : null

        def classes = ['kds-card-plan']
        if (selectable) classes << 'kds-card-plan--selectable'
        if (recommended) classes << 'recommended'

        out << "<div class=\"${classes.join(' ')}\">"
        if (selectable) {
            def describedBy = ["${idEsc}-price"]
            if (badge) describedBy << "${idEsc}-badge"
            out << "<input type=\"radio\" class=\"kds-card-plan-radio\" id=\"${idEsc}\" name=\"${name.encodeAsHTML()}\" " +
                "value=\"${value.encodeAsHTML()}\" aria-describedby=\"${describedBy.join(' ')}\""
            if (required) out << ' required'
            if (checked) out << ' checked'
            out << '/>'
        }
        out << '<div class="kds-card-plan-header"><h3>'
        out << (selectable ? "<label for=\"${idEsc}\">${title.encodeAsHTML()}</label>" : title.encodeAsHTML())
        out << '</h3></div>'
        out << "<div class=\"kds-card-plan-price\"${selectable ? " id=\"${idEsc}-price\"" : ''}>"
        out << "<span class=\"kds-price\">${price.encodeAsHTML()}</span>"
        if (period) out << "<span class=\"kds-price-period\">/${period}</span>"
        out << '</div>'
        if (description) out << "<div class=\"kds-card-plan-description\">${description}</div>"
        if (badge) out << "<span class=\"kds-card-plan-badge\"${selectable ? " id=\"${idEsc}-badge\"" : ''}>${badge}</span>"
        if (features) {
            def featureClasses = ['kds-card-plan-features']
            if (checkFeatures) featureClasses << 'kds-card-plan-features--check'
            out << "<ul class=\"${featureClasses.join(' ')}\">"
            features.each { feature ->
                out << '<li>'
                if (checkFeatures) out << '<i class="material-symbols-outlined" aria-hidden="true">check</i>'
                out << feature?.toString()?.encodeAsHTML()
                out << '</li>'
            }
            out << '</ul>'
        }
        out << '</div>'
    }
}
