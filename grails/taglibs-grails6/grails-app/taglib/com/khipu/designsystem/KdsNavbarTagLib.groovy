package com.khipu.designsystem

/**
 * Port of `KdsNavbar.tsx`: the panel's top bar. `brandSrc` must resolve to a safe URL
 * (see `HrefSecurity`) - since the logo is mandatory, an unsafe value throws rather than
 * silently omitting the image. `brandHref` falls back to `/` instead, same as an unsafe
 * value for it.
 */
class KdsNavbarTagLib implements TaglibAttributes {
    static namespace = 'kds'

    private static final Map<String, String> VARIANT_CLASSES = [
        primary: 'primary no-margin',
        surface: 'no-margin surface secondary-nav-border',
    ]

    def navbar = { attrs, body ->
        String brandSrc = requiredAttr(attrs, 'brandSrc', 'navbar')
        String safeBrandSrc = HrefSecurity.safeHref(brandSrc)
        if (safeBrandSrc == null) throwTagError('kds:navbar: brandSrc con esquema no permitido')
        String brandAlt = requiredAttr(attrs, 'brandAlt', 'navbar')

        String brandHrefRaw = (attrs.remove('brandHref') ?: '/').toString()
        String brandHref = HrefSecurity.safeHref(brandHrefRaw) ?: '/'
        String brandWidth = (attrs.remove('brandWidth') ?: '80').toString()

        String variant = (attrs.remove('variant') ?: 'primary').toString()
        if (!VARIANT_CLASSES.containsKey(variant)) throwTagError("kds:navbar: variant inválido: ${variant}")

        String menuControls = attrs.remove('menuControls')?.toString()
        String menuLabel = resolveTextOrCode(attrs.remove('menuLabel'), attrs.remove('menuLabelCode') ?: 'menuEntry.menu.label')

        out << "<nav class=\"${VARIANT_CLASSES[variant]}\">"
        out << '<div class="kds-container-center">'
        if (menuControls) {
            out << "<button type=\"button\" class=\"kds-hamburger-btn\" aria-label=\"${menuLabel}\" " +
                "aria-expanded=\"false\" aria-controls=\"${menuControls.encodeAsHTML()}\">"
            out << '<i class="material-symbols-outlined" aria-hidden="true">menu</i>'
            out << '</button>'
        }
        out << "<a href=\"${brandHref.encodeAsHTML()}\" class=\"kds-navbar-brand\">" +
            "<img src=\"${safeBrandSrc.encodeAsHTML()}\" width=\"${brandWidth.encodeAsHTML()}\" alt=\"${brandAlt.encodeAsHTML()}\"/></a>"
        out << '<div class="max"></div>'
        out << body()
        out << '</div>'
        out << '</nav>'
    }
}
