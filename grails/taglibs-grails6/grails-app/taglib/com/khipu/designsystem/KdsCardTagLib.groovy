package com.khipu.designsystem

/**
 * Port of `KdsCard.tsx`'s form-less card: picks `article` (default) / `section` / `div`,
 * `elevated` (default) / `outlined` variant, and the KTUF-507 payment-flow modifiers
 * (`action`/`flushTop`). Passes `id`/`role`/`aria-*`/`data-*` through, escaped, in the
 * order received; everything else (including `on*`/`style`) is discarded.
 *
 * **Not for forms**: when the card IS a form, `g:form` itself is the card
 * (`class="kds-card-elevated …"`) - it already provides action/method/token, so wrapping
 * or nesting `kds:card` around/inside it would duplicate the element.
 */
class KdsCardTagLib {
    static namespace = 'kds'

    private static final List<String> TAGS = ['article', 'section', 'div']
    private static final Map<String, String> VARIANT_CLASSES = [elevated: 'kds-card-elevated', outlined: 'kds-card-outlined']

    def card = { attrs, body ->
        String tag = (attrs.remove('tag') ?: 'article').toString()
        if (!(tag in TAGS)) throwTagError("kds:card: tag inválido: ${tag}")
        String variant = (attrs.remove('variant') ?: 'elevated').toString()
        if (!VARIANT_CLASSES.containsKey(variant)) throwTagError("kds:card: variant inválido: ${variant}")
        boolean dimmed = attrs.remove('dimmed')?.toString() == 'true'
        boolean action = attrs.remove('action')?.toString() == 'true'
        boolean flushTop = attrs.remove('flushTop')?.toString() == 'true'
        def cssClass = attrs.remove('cssClass')

        def classes = [VARIANT_CLASSES[variant]]
        if (action) classes << 'kds-card-elevated--action'
        if (flushTop) classes << 'kds-card-elevated--flush-top'
        if (dimmed) classes << 'kds-card-dimmed'
        if (cssClass) classes << cssClass.toString().encodeAsHTML()

        out << "<${tag} class=\"${classes.join(' ')}\"${passthrough(attrs)}>"
        out << body()
        out << "</${tag}>"
    }

    def cardHeader = { attrs, body -> out << section('kds-card-header', attrs, body) }

    def cardBody = { attrs, body -> out << section('kds-card-body', attrs, body) }

    def cardFooter = { attrs, body -> out << section('kds-card-footer', attrs, body) }

    private String section(String baseClass, Map attrs, Closure body) {
        def cssClass = attrs.remove('cssClass')
        def classes = [baseClass]
        if (cssClass) classes << cssClass.toString().encodeAsHTML()
        "<div class=\"${classes.join(' ')}\"${passthrough(attrs)}>${body()}</div>"
    }

    private String passthrough(Map attrs) {
        attrs.findAll { k, v -> k == 'id' || k == 'role' || k.toString().startsWith('aria-') || k.toString().startsWith('data-') }
            .collect { k, v -> " ${k}=\"${v?.toString()?.encodeAsHTML()}\"" }
            .join('')
    }
}
