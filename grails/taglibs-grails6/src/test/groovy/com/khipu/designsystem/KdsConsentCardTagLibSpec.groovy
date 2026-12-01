package com.khipu.designsystem

import grails.testing.web.taglib.TagLibUnitTest
import org.grails.taglib.GrailsTagException
import spock.lang.Specification

class KdsConsentCardTagLibSpec extends Specification implements TagLibUnitTest<KdsConsentCardTagLib> {

    private static final SECTIONS = [
        [title: 'Requested data', items: [[icon: 'check_circle', text: 'Account holder identity']]],
        [title: 'Validity', items: [[text: 'No icon here']]],
    ]

    void setup() {
        messageSource.addMessage('consent.requestsAccessTo', Locale.ENGLISH, 'requests access to')
        messageSource.addMessage('consent.accept', Locale.ENGLISH, 'Authorize')
        messageSource.addMessage('consent.reject', Locale.ENGLISH, 'Reject')
    }

    void 'full markup: header, one section per entry, accept/reject submits'() {
        expect:
        applyTemplate(
            '<kds:consentCard id="consent" requester="Khipu" resource="${bank}" sections="${sections}"/>',
            [bank: 'Banco Santander', sections: SECTIONS]
        ) ==
            '<section class="kds-card-elevated kds-consent-card" aria-labelledby="consent-title">' +
            '<div class="kds-consent-card-header">' +
            '<div class="kds-consent-card-title" role="heading" aria-level="2" id="consent-title">' +
            '<strong>Khipu</strong> requests access to <strong>Banco Santander</strong></div>' +
            '</div>' +
            '<div class="kds-consent-card-body">' +
            '<div class="kds-consent-card-section" role="group" aria-labelledby="consent-s0">' +
            '<div class="kds-consent-card-section-title" role="heading" aria-level="3" id="consent-s0">Requested data</div>' +
            '<ul class="kds-consent-card-items">' +
            '<li class="kds-consent-card-item"><i class="material-symbols-outlined" aria-hidden="true">check_circle</i>' +
            '<span>Account holder identity</span></li>' +
            '</ul></div>' +
            '<div class="kds-consent-card-section" role="group" aria-labelledby="consent-s1">' +
            '<div class="kds-consent-card-section-title" role="heading" aria-level="3" id="consent-s1">Validity</div>' +
            '<ul class="kds-consent-card-items">' +
            '<li class="kds-consent-card-item"><span>No icon here</span></li>' +
            '</ul></div>' +
            '<div class="kds-consent-card-actions">' +
            '<button type="submit" class="kds-btn kds-btn-primary kds-btn-block" name="decision" value="accept">' +
            '<span class="kds-btn-label">Authorize</span></button>' +
            '<button type="submit" class="kds-btn kds-btn-outlined kds-btn-block" name="decision" value="reject">' +
            '<span class="kds-btn-label">Reject</span></button>' +
            '</div>' +
            '</div></section>'
    }

    void 'the body renders the logo wrapper only when non-blank'() {
        expect:
        !applyTemplate(
            '<kds:consentCard id="consent" requester="Khipu" resource="X" sections="${sections}"/>',
            [sections: SECTIONS]
        ).contains('kds-consent-card-logo')

        applyTemplate(
            '<kds:consentCard id="consent" requester="Khipu" resource="X" sections="${sections}">LOGO</kds:consentCard>',
            [sections: SECTIONS]
        ).contains('<div class="kds-consent-card-logo">LOGO</div>')
    }

    void 'subtitle is omitted when absent and rendered when present'() {
        expect:
        !applyTemplate(
            '<kds:consentCard id="consent" requester="Khipu" resource="X" sections="${sections}"/>',
            [sections: SECTIONS]
        ).contains('kds-consent-card-subtitle')

        applyTemplate(
            '<kds:consentCard id="consent" requester="Khipu" resource="X" sections="${sections}" subtitle="Review it"/>',
            [sections: SECTIONS]
        ).contains('<div class="kds-consent-card-subtitle">Review it</div>')
    }

    void 'requestsAccessCode, acceptCode and rejectCode can be overridden'() {
        expect:
        applyTemplate(
            '<kds:consentCard id="consent" requester="Khipu" resource="X" sections="${sections}" ' +
            'requestsAccessCode="custom.requests" acceptCode="custom.accept" rejectCode="custom.reject"/>',
            [sections: SECTIONS]
        ).with { html ->
            html.contains('<strong>Khipu</strong> custom.requests <strong>X</strong>') &&
            html.contains('<span class="kds-btn-label">custom.accept</span>') &&
            html.contains('<span class="kds-btn-label">custom.reject</span>')
        }
    }

    void 'a section item without icon does not render an i tag'() {
        expect:
        !applyTemplate(
            '<kds:consentCard id="consent" requester="Khipu" resource="X" sections="${sections}"/>',
            [sections: [[title: 'S', items: [[text: 'no icon']]]]]
        ).contains('<i class="material-symbols-outlined"')
    }

    void 'missing id, requester, resource or sections throws GrailsTagException'() {
        when:
        applyTemplate('<kds:consentCard requester="Khipu" resource="X" sections="${sections}"/>', [sections: SECTIONS])

        then:
        thrown(GrailsTagException)
    }

    void 'a blank id (empty or whitespace-only) is treated as missing, not as present'() {
        when:
        applyTemplate(
            '<kds:consentCard id="" requester="Khipu" resource="X" sections="${sections}"/>',
            [sections: SECTIONS]
        )

        then:
        thrown(GrailsTagException)
    }

    void 'a section without title/titleCode throws instead of printing null'() {
        when:
        applyTemplate(
            '<kds:consentCard id="consent" requester="Khipu" resource="X" sections="${sections}"/>',
            [sections: [[items: [[text: 'x']]]]]
        )

        then:
        GrailsTagException ex = thrown(GrailsTagException)
        ex.message.contains('sección')
    }

    void 'an item without text/code throws instead of printing null'() {
        when:
        applyTemplate(
            '<kds:consentCard id="consent" requester="Khipu" resource="X" sections="${sections}"/>',
            [sections: [[title: 'S', items: [[icon: 'info']]]]]
        )

        then:
        GrailsTagException ex = thrown(GrailsTagException)
        ex.message.contains('ítem')
    }

    void 'escapes script payloads in id, requester, resource, subtitle, section title/text and icon'() {
        given:
        def payload = '<script>alert(1)</script>'
        def sections = [[title: payload, items: [[icon: payload, text: payload]]]]

        expect:
        !applyTemplate(
            '<kds:consentCard id="${payload}" requester="${payload}" resource="${payload}" ' +
            'subtitle="${payload}" sections="${sections}"/>',
            [payload: payload, sections: sections]
        ).contains('<script>')
    }

    void 'a *Code without a registered message falls back to its escaped code text'() {
        given:
        def code = '<b>x</b>'

        expect:
        applyTemplate(
            '<kds:consentCard id="consent" requester="Khipu" resource="X" sections="${sections}" subtitleCode="${code}"/>',
            [sections: SECTIONS, code: code]
        ).contains('<div class="kds-consent-card-subtitle">&lt;b&gt;x&lt;/b&gt;</div>')
    }
}
