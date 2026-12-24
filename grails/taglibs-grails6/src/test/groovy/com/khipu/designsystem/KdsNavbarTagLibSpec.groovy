package com.khipu.designsystem

import grails.testing.web.taglib.TagLibUnitTest
import org.grails.taglib.GrailsTagException
import spock.lang.Specification

class KdsNavbarTagLibSpec extends Specification implements TagLibUnitTest<KdsNavbarTagLib> {

    void setup() {
        messageSource.addMessage('menuEntry.menu.label', Locale.ENGLISH, 'Menu')
    }

    void 'primary variant, without menuControls there is no hamburger'() {
        expect:
        applyTemplate('<kds:navbar brandSrc="/logo.svg" brandAlt="Khipu">x</kds:navbar>') ==
            '<nav class="primary no-margin">' +
            '<div class="kds-container-center">' +
            '<a href="/" class="kds-navbar-brand"><img src="/logo.svg" width="80" alt="Khipu"/></a>' +
            '<div class="max"></div>x</div></nav>'
    }

    void 'surface variant renders its own class list'() {
        expect:
        applyTemplate('<kds:navbar variant="surface" brandSrc="/logo.svg" brandAlt="Khipu"/>')
            .startsWith('<nav class="no-margin surface secondary-nav-border">')
    }

    void 'menuControls renders the hamburger with aria-expanded=false and aria-controls'() {
        expect:
        applyTemplate('<kds:navbar brandSrc="/logo.svg" brandAlt="Khipu" menuControls="material-sidebar"/>')
            .contains(
                '<button type="button" class="kds-hamburger-btn" aria-label="Menu" ' +
                'aria-expanded="false" aria-controls="material-sidebar">' +
                '<i class="material-symbols-outlined" aria-hidden="true">menu</i></button>'
            )
    }

    void 'brandHref and brandWidth default to / and 80'() {
        expect:
        applyTemplate('<kds:navbar brandSrc="/logo.svg" brandAlt="Khipu"/>')
            .contains('<a href="/" class="kds-navbar-brand"><img src="/logo.svg" width="80" alt="Khipu"/></a>')
    }

    void 'an unsafe brandHref falls back to /'() {
        expect:
        applyTemplate('<kds:navbar brandSrc="/logo.svg" brandAlt="Khipu" brandHref="javascript:alert(1)"/>')
            .contains('href="/"')
    }

    void 'an unsafe brandSrc throws, since the logo is mandatory'() {
        when:
        applyTemplate('<kds:navbar brandSrc="javascript:alert(1)" brandAlt="Khipu"/>')

        then:
        thrown(GrailsTagException)
    }

    void 'missing brandSrc or brandAlt throws GrailsTagException'() {
        when:
        applyTemplate('<kds:navbar brandAlt="Khipu"/>')

        then:
        thrown(GrailsTagException)

        when:
        applyTemplate('<kds:navbar brandSrc="/logo.svg"/>')

        then:
        thrown(GrailsTagException)
    }

    void 'variant="filled" throws GrailsTagException'() {
        when:
        applyTemplate('<kds:navbar variant="filled" brandSrc="/logo.svg" brandAlt="Khipu"/>')

        then:
        thrown(GrailsTagException)
    }

    void 'escapes script payloads in brandAlt and menuControls'() {
        given:
        def payload = '"><script>alert(1)</script>'

        expect:
        !applyTemplate(
            '<kds:navbar brandSrc="/logo.svg" brandAlt="${payload}" menuControls="${payload}"/>',
            [payload: payload]
        ).contains('<script>')
    }

    void 'the body (right-side actions) is not re-escaped'() {
        expect:
        applyTemplate('<kds:navbar brandSrc="/logo.svg" brandAlt="Khipu"><a class="chip" href="/admin">Admin</a></kds:navbar>')
            .contains('<a class="chip" href="/admin">Admin</a>')
    }
}
