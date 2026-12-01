package com.khipu.designsystem

/**
 * Shared attribute-resolution helpers for taglibs with `text`/`*Code` attribute pairs and
 * required-attribute validation (KTUF-510/511/512/513/515). Relies on `message()` and
 * `throwTagError()` being available on the implementing taglib instance.
 *
 * `message()`'s returned String carries a per-instance "already encoded" marker - even for
 * a real bundle hit, not just a passed-through default - so `.encodeAsHTML()` on that exact
 * object is a silent no-op (confirmed empirically: a registered message containing a literal
 * `"` came through completely unescaped, breaking an attribute it was placed in). A fresh
 * String with the same content (forced via GString interpolation, which builds a new
 * instance) has no such marker and gets genuinely encoded. `resolveTextOrCode` relies on
 * that: it passes the RAW `default:` to `message()` and force-encodes the final result
 * exactly once, whichever path produced it.
 */
trait TaglibAttributes {

    String requiredAttr(Map attrs, String name, String tagName) {
        def value = attrs.remove(name)
        if (value == null || !value.toString().trim()) throwTagError("kds:${tagName}: falta el atributo ${name}")
        value.toString()
    }

    boolean boolAttr(Map attrs, String name) {
        attrs.remove(name)?.toString() == 'true'
    }

    String optionalText(Map attrs, String name) {
        def value = attrs.remove(name)
        (value != null && value.toString().trim()) ? value.toString().encodeAsHTML() : null
    }

    String resolveOptional(Map attrs, String textAttr, String codeAttr) {
        resolveTextOrCode(attrs.remove(textAttr), attrs.remove(codeAttr))
    }

    /**
     * Core of `resolveOptional`, usable directly on plain data (e.g. a `sections` list
     * item) that isn't a Grails tag attrs map and so has nothing to `remove()`.
     */
    String resolveTextOrCode(Object text, Object code) {
        if (text != null && text.toString().trim()) return text.toString().encodeAsHTML()
        if (code != null && code.toString().trim()) {
            String resolvedCode = code.toString()
            String resolved = message(code: resolvedCode, default: resolvedCode)
            return "${resolved}".encodeAsHTML()
        }
        null
    }

    String requiredTextOrCode(Map attrs, String textAttr, String codeAttr, String tagName) {
        String resolved = resolveOptional(attrs, textAttr, codeAttr)
        if (resolved == null) throwTagError("kds:${tagName}: falta el atributo ${textAttr} o ${codeAttr}")
        resolved
    }
}
