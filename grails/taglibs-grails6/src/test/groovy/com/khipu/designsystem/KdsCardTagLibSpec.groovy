package com.khipu.designsystem

import grails.testing.web.taglib.TagLibUnitTest
import org.grails.taglib.GrailsTagException
import spock.lang.Specification
import spock.lang.Unroll

class KdsCardTagLibSpec extends Specification implements TagLibUnitTest<KdsCardTagLib> {

    void 'defaults to an elevated article'() {
        expect:
        applyTemplate('<kds:card>x</kds:card>') == '<article class="kds-card-elevated">x</article>'
    }

    @Unroll
    void 'tag picks the wrapping element (#tag)'() {
        expect:
        applyTemplate("<kds:card tag=\"${tag}\">x</kds:card>") == "<${tag} class=\"kds-card-elevated\">x</${tag}>"

        where:
        tag << ['article', 'section', 'div']
    }

    void 'variant=outlined renders kds-card-outlined'() {
        expect:
        applyTemplate('<kds:card variant="outlined">x</kds:card>') == '<article class="kds-card-outlined">x</article>'
    }

    void 'action and flushTop add their modifier classes, in order, before dimmed and cssClass'() {
        expect:
        applyTemplate('<kds:card action="true" flushTop="true" dimmed="true" cssClass="extra">x</kds:card>') ==
            '<article class="kds-card-elevated kds-card-elevated--action kds-card-elevated--flush-top kds-card-dimmed extra">x</article>'
    }

    void 'without action/flushTop requested, outlined does not carry those modifiers'() {
        expect:
        applyTemplate('<kds:card variant="outlined">x</kds:card>') == '<article class="kds-card-outlined">x</article>'
    }

    void 'id, role, aria-* and data-* pass through escaped, in the order received'() {
        expect:
        applyTemplate('<kds:card id="pago" role="region" aria-labelledby="pago-title" data-foo="bar">x</kds:card>') ==
            '<article class="kds-card-elevated" id="pago" role="region" aria-labelledby="pago-title" data-foo="bar">x</article>'
    }

    void 'onclick and style are discarded, never emitted'() {
        expect:
        !applyTemplate('<kds:card onclick="alert(1)" style="color:red">x</kds:card>').contains('onclick')
        !applyTemplate('<kds:card onclick="alert(1)" style="color:red">x</kds:card>').contains('style')
    }

    void 'tag="form" throws GrailsTagException'() {
        when:
        applyTemplate('<kds:card tag="form">x</kds:card>')

        then:
        thrown(GrailsTagException)
    }

    void 'variant="filled" throws GrailsTagException'() {
        when:
        applyTemplate('<kds:card variant="filled">x</kds:card>')

        then:
        thrown(GrailsTagException)
    }

    void 'cardHeader, cardBody and cardFooter render their own class'() {
        expect:
        applyTemplate('<kds:cardHeader>H</kds:cardHeader>') == '<div class="kds-card-header">H</div>'
        applyTemplate('<kds:cardBody>B</kds:cardBody>') == '<div class="kds-card-body">B</div>'
        applyTemplate('<kds:cardFooter>F</kds:cardFooter>') == '<div class="kds-card-footer">F</div>'
    }

    void 'sections also pass through id/role/aria-*/data-* and cssClass'() {
        expect:
        applyTemplate('<kds:cardHeader id="h" aria-hidden="true" cssClass="extra">H</kds:cardHeader>') ==
            '<div class="kds-card-header extra" id="h" aria-hidden="true">H</div>'
    }

    void 'the body is not escaped - nested markup passes through untouched'() {
        expect:
        applyTemplate('<kds:card><h3 class="kds-card-title">T</h3></kds:card>') ==
            '<article class="kds-card-elevated"><h3 class="kds-card-title">T</h3></article>'
    }

    void 'escapes cssClass, id, aria-* and data-* on kds:card and the section tags'() {
        given:
        def payload = '"><script>alert(1)</script>'

        expect:
        def html = applyTemplate(
            '<kds:card cssClass="${payload}" id="${payload}" aria-label="${payload}" data-x="${payload}">x</kds:card>',
            [payload: payload]
        )
        !html.contains('<script>')

        def sectionHtml = applyTemplate(
            '<kds:cardBody cssClass="${payload}" id="${payload}">x</kds:cardBody>',
            [payload: payload]
        )
        !sectionHtml.contains('<script>')
    }
}
