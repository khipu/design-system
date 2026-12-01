package com.khipu.designsystem

import grails.testing.web.taglib.TagLibUnitTest
import org.grails.taglib.GrailsTagException
import spock.lang.Specification

class KdsFooterTagLibSpec extends Specification implements TagLibUnitTest<KdsFooterTagLib> {

    void 'renders one column per entry, external links with target=_blank'() {
        expect:
        applyTemplate(
            '<kds:footer columns="${columns}">COPY</kds:footer>',
            [columns: [
                [title: 'Products', links: [
                    [label: 'Instant Payments', href: 'https://khipu.com/instant', external: true],
                    [label: 'Pricing', href: '/pricing'],
                ]],
            ]]
        ) ==
            '<footer class="primary"><div class="kds-container-center"><div class="kds-grid">' +
            '<div class="kds-col-sm-12 kds-col-md-6 kds-col-lg-2">' +
            '<h6 class="kds-text-center">Products</h6>' +
            '<nav class="kds-footer-nav" aria-label="Products">' +
            '<a href="https://khipu.com/instant" target="_blank" rel="noopener noreferrer">Instant Payments</a>' +
            '<a href="/pricing">Pricing</a>' +
            '</nav></div>' +
            '</div>COPY</div></footer>'
    }

    void 'a column with no (safe) links is not emitted at all'() {
        expect:
        !applyTemplate(
            '<kds:footer columns="${columns}"/>',
            [columns: [[title: 'Empty', links: []]]]
        ).contains('Empty')

        !applyTemplate(
            '<kds:footer columns="${columns}"/>',
            [columns: [[title: 'AllUnsafe', links: [[label: 'Evil', href: 'javascript:alert(1)']]]]]
        ).contains('AllUnsafe')
    }

    void 'missing columns throws GrailsTagException'() {
        when:
        applyTemplate('<kds:footer/>')

        then:
        thrown(GrailsTagException)
    }

    void 'the body (after the columns) is not re-escaped'() {
        expect:
        applyTemplate(
            '<kds:footer columns="${columns}"><p><strong>copy</strong></p></kds:footer>',
            [columns: []]
        ).contains('<p><strong>copy</strong></p>')
    }

    void 'escapes script payloads in title and label'() {
        given:
        def payload = '<script>alert(1)</script>'

        expect:
        !applyTemplate(
            '<kds:footer columns="${columns}"/>',
            [columns: [[title: payload, links: [[label: payload, href: '/x']]]]]
        ).contains('<script>')
    }
}
