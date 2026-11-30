package com.khipu.designsystem

/**
 * Shared attribute-resolution helpers for taglibs with `text`/`*Code` attribute pairs and
 * required-attribute validation (KTUF-510/511/512/513/515). Relies on `message()` and
 * `throwTagError()` being available on the implementing taglib instance.
 *
 * `message(code:, default:)`'s return is treated as already HTML-safe by Grails: a later
 * `.encodeAsHTML()` on it is a no-op. The `default:` is escaped before the call instead.
 */
trait TaglibAttributes {

    String requiredAttr(Map attrs, String name, String tagName) {
        def value = attrs.remove(name)
        if (value == null) throwTagError("kds:${tagName}: falta el atributo ${name}")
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
            return message(code: resolvedCode, default: resolvedCode.encodeAsHTML())
        }
        null
    }

    String requiredTextOrCode(Map attrs, String textAttr, String codeAttr, String tagName) {
        String resolved = resolveOptional(attrs, textAttr, codeAttr)
        if (resolved == null) throwTagError("kds:${tagName}: falta el atributo ${textAttr} o ${codeAttr}")
        resolved
    }
}
