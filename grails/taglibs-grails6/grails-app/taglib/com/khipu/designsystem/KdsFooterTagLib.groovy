package com.khipu.designsystem

/**
 * Port of `KdsFooter.tsx`: one `.kds-col-sm-12 kds-col-md-6 kds-col-lg-2` per column, each
 * named with its own title. `columns` is a plain data list, not Grails tag attrs. A column
 * left with no safe/resolvable links (see `HrefSecurity`), or without a resolvable title,
 * isn't emitted at all - never a blank `<h6>` or the literal word "null".
 */
class KdsFooterTagLib implements TaglibAttributes {
    static namespace = 'kds'

    def footer = { attrs, body ->
        def columns = attrs.remove('columns')
        if (columns == null) throwTagError('kds:footer: falta el atributo columns')

        out << '<footer class="primary">'
        out << '<div class="kds-container-center">'
        out << '<div class="kds-grid">'
        columns.each { column ->
            StringBuilder linksHtml = new StringBuilder()
            (column.links ?: []).each { link ->
                String href = HrefSecurity.safeHref(link.href?.toString())
                if (href == null) return
                String label = resolveTextOrCode(link.label, link.labelCode)
                if (label == null) return
                boolean external = link.external?.toString() == 'true'
                linksHtml << "<a href=\"${href.encodeAsHTML()}\""
                if (external) linksHtml << ' target="_blank" rel="noopener noreferrer"'
                linksHtml << ">${label}</a>"
            }
            if (linksHtml.length() == 0) return

            String title = resolveTextOrCode(column.title, column.titleCode)
            if (title == null) return

            out << '<div class="kds-col-sm-12 kds-col-md-6 kds-col-lg-2">'
            out << "<h6 class=\"kds-text-center\">${title}</h6>"
            out << "<nav class=\"kds-footer-nav\" aria-label=\"${title}\">${linksHtml}</nav>"
            out << '</div>'
        }
        out << '</div>'
        out << body()
        out << '</div>'
        out << '</footer>'
    }
}
