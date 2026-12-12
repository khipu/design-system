package com.khipu.designsystem

import spock.lang.Specification
import spock.lang.Unroll

class HrefSecuritySpec extends Specification {

    @Unroll
    void 'rejects dangerous schemes, even disguised with control chars or case (#href)'() {
        expect:
        HrefSecurity.safeHref(href) == null

        where:
        href << [
            'javascript:alert(1)',
            ' JavaScript:alert(1)',
            'data:text/html,<script>alert(1)</script>',
            'vbscript:msgbox(1)',
            "java\tscript:alert(1)",
            "java\nscript:alert(1)",
            "\u0001javascript:alert(1)",
            '  JAVASCRIPT:alert(1)',
        ]
    }

    @Unroll
    void 'accepts relative, protocol-relative and allowed schemes (#href)'() {
        expect:
        HrefSecurity.safeHref(href) == href

        where:
        href << ['/x', 'x/y', '#a', '?q', '//cdn.khipu.com/x', '/a:b', 'https://khipu.com', 'mailto:a@b.cl', 'tel:+56900000000']
    }

    void 'an entity-encoded colon has no real scheme and is accepted as-is (escaping neutralizes it)'() {
        expect:
        HrefSecurity.safeHref('javascript&colon;alert(1)') == 'javascript&colon;alert(1)'
    }

    void 'null is passed through as null'() {
        expect:
        HrefSecurity.safeHref(null) == null
    }
}
