package com.khipu.designsystem

/**
 * Port of `KdsSidebar.tsx`'s static markup. The body is the header's dropdown menu
 * (links); with no body, the header isn't a button at all - just the icon/avatar and
 * title/subtitle directly. `items` and each `columns`-like entry are plain data maps, not
 * Grails tag attrs.
 *
 * An item with an unsafe or missing `href` (see `HrefSecurity`) or an unresolvable label
 * is skipped entirely, same as an unsafe link elsewhere in the module - it never prints
 * the literal word "null". At most one item keeps `active`/`aria-current`: later ones with
 * `active` are rendered as plain items.
 */
class KdsSidebarTagLib implements TaglibAttributes {
    static namespace = 'kds'

    def sidebar = { attrs, body ->
        String id = (attrs.remove('id') ?: 'material-sidebar').toString()
        String title = requiredTextOrCode(attrs, 'title', 'titleCode', 'sidebar')
        String subtitle = optionalText(attrs, 'subtitle')
        String icon = attrs.remove('icon')?.toString()
        String avatar = attrs.remove('avatar')?.toString()
        def items = attrs.remove('items')
        if (items == null) throwTagError('kds:sidebar: falta el atributo items')
        String navLabel = resolveTextOrCode(attrs.remove('navLabel'), attrs.remove('navLabelCode') ?: 'menu.label')
        String mobileTitle = resolveTextOrCode(attrs.remove('mobileTitle'), attrs.remove('mobileTitleCode') ?: 'menuEntry.menu.label')
        String closeLabel = resolveTextOrCode(attrs.remove('closeLabel'), attrs.remove('closeLabelCode') ?: 'default.button.close.label')

        String idEsc = id.encodeAsHTML()

        out << "<aside class=\"kds-sidebar\" id=\"${idEsc}\">"
        out << '<div class="kds-sidebar-mobile-header">'
        out << "<span>${mobileTitle}</span>"
        out << "<button type=\"button\" class=\"kds-sidebar-close-btn\" aria-label=\"${closeLabel}\">"
        out << '<i class="material-symbols-outlined" aria-hidden="true">close</i>'
        out << '</button>'
        out << '</div>'

        String headerContent = headerContent(icon, avatar, title, subtitle)
        String menuBody = body()?.toString()

        out << '<div class="kds-sidebar-header">'
        if (menuBody?.trim()) {
            out << "<button type=\"button\" class=\"kds-sidebar-header-toggle\" aria-haspopup=\"true\" " +
                "aria-expanded=\"false\" aria-controls=\"${idEsc}-menu\">"
            out << headerContent
            out << '<i class="material-symbols-outlined kds-sidebar-dropdown-icon" aria-hidden="true">expand_more</i>'
            out << '</button>'
            out << "<div id=\"${idEsc}-menu\" class=\"kds-sidebar-header-dropdown surface elevate border small-round\">${menuBody}</div>"
        } else {
            out << headerContent
        }
        out << '</div>'

        out << "<nav class=\"kds-sidebar-nav\" aria-label=\"${navLabel}\">"
        boolean activeUsed = false
        items.each { item ->
            String href = HrefSecurity.safeHref(item.href?.toString())
            if (href == null) return
            String label = resolveTextOrCode(item.label, item.labelCode)
            if (label == null) return
            String itemIcon = item.icon?.toString()
            boolean active = !activeUsed && item.active?.toString() == 'true'
            boolean external = item.external?.toString() == 'true'
            if (active) activeUsed = true

            def classes = ['kds-sidebar-nav-item']
            if (active) classes << 'active'
            out << "<a href=\"${href.encodeAsHTML()}\" class=\"${classes.join(' ')}\""
            if (active) out << ' aria-current="page"'
            if (external) out << ' target="_blank" rel="noopener noreferrer"'
            out << '>'
            if (itemIcon) out << "<i class=\"material-symbols-outlined\" aria-hidden=\"true\">${itemIcon.encodeAsHTML()}</i>"
            out << "<span>${label}</span>"
            out << '</a>'
        }
        out << '</nav>'
        out << '</aside>'
    }

    private String headerContent(String icon, String avatar, String title, String subtitle) {
        StringBuilder sb = new StringBuilder()
        if (icon) {
            sb << "<i class=\"material-symbols-outlined kds-sidebar-icon\" aria-hidden=\"true\">${icon.encodeAsHTML()}</i>"
        } else if (avatar) {
            sb << "<div class=\"kds-sidebar-avatar\" aria-hidden=\"true\">${avatar.encodeAsHTML()}</div>"
        }
        sb << '<div class="kds-sidebar-header-text">'
        sb << "<div class=\"kds-sidebar-title\">${title}</div>"
        if (subtitle) sb << "<div class=\"kds-sidebar-subtitle\">${subtitle}</div>"
        sb << '</div>'
        sb.toString()
    }
}
