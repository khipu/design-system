package com.khipu.designsystem

import groovy.util.logging.Slf4j

/**
 * Safe-URL rule shared by `kds:navbar`/`kds:sidebar`/`kds:footer` (KTUF-530, contract in
 * design-system#22): normalize a copy to find the real scheme (browsers ignore control
 * characters, tabs and newlines inside a URL, so `java\tscript:` still executes), accept
 * only schemeless (relative/protocol-relative) URLs plus http/https/mailto/tel, and emit
 * the ORIGINAL value (never the normalized copy) escaped.
 */
@Slf4j
class HrefSecurity {

    private static final Set<String> ALLOWED_SCHEMES = ['http', 'https', 'mailto', 'tel'] as Set

    /**
     * Returns the original href if it's safe to emit (no scheme, or an allowed one), or
     * null if it should be omitted entirely (an unknown/dangerous scheme).
     */
    static String safeHref(String href) {
        if (href == null) return null
        String scheme = schemeOf(normalize(href))
        if (scheme != null && !ALLOWED_SCHEMES.contains(scheme)) {
            log.warn("kds: href descartado por esquema no permitido: ${scheme}")
            return null
        }
        href
    }

    private static String normalize(String href) {
        href.replaceAll(/^[\x00-\x20]+|[\x00-\x20]+$/, '').replaceAll(/[\t\n\r]/, '')
    }

    private static String schemeOf(String normalized) {
        int colonIdx = normalized.indexOf(':')
        if (colonIdx <= 0) return null
        String beforeColon = normalized.substring(0, colonIdx)
        if (beforeColon.contains('/') || beforeColon.contains('?') || beforeColon.contains('#')) return null
        beforeColon.toLowerCase()
    }
}
