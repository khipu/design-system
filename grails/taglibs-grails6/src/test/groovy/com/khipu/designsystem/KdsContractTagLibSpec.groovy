package com.khipu.designsystem

import grails.testing.web.taglib.TagLibUnitTest
import org.grails.taglib.GrailsTagException
import spock.lang.Specification

class KdsContractTagLibSpec extends Specification implements TagLibUnitTest<KdsContractTagLib> {

    void 'full markup with hint'() {
        expect:
        applyTemplate(
            '<kds:contract id="contract" name="agree" contentLabel="Contract" acceptLabel="I accept it" hint="Scroll to the end.">' +
            '<p>Terms</p>' +
            '</kds:contract>'
        ) ==
            '<div class="kds-contract" data-kds-contract>' +
            '<div class="kds-contract-content" role="region" tabindex="0" aria-label="Contract"><p>Terms</p></div>' +
            '<label class="checkbox kds-contract-accept">' +
            '<input type="checkbox" id="contract-accept" name="agree" aria-describedby="contract-hint"/>' +
            '<span>I accept it</span></label>' +
            '<div class="kds-contract-hint" id="contract-hint">Scroll to the end.</div>' +
            '</div>'
    }

    void 'without hint there is no hint div nor aria-describedby on the checkbox'() {
        expect:
        applyTemplate(
            '<kds:contract id="contract" name="agree" contentLabel="Contract" acceptLabel="I accept it"><p>Terms</p></kds:contract>'
        ) ==
            '<div class="kds-contract" data-kds-contract>' +
            '<div class="kds-contract-content" role="region" tabindex="0" aria-label="Contract"><p>Terms</p></div>' +
            '<label class="checkbox kds-contract-accept">' +
            '<input type="checkbox" id="contract-accept" name="agree"/>' +
            '<span>I accept it</span></label>' +
            '</div>'
    }

    void 'the checkbox is never emitted disabled'() {
        expect:
        !applyTemplate(
            '<kds:contract id="contract" name="agree" contentLabel="Contract" acceptLabel="x"><p>Terms</p></kds:contract>'
        ).contains('disabled')
    }

    void 'the body is markup of the system and is not escaped'() {
        expect:
        applyTemplate(
            '<kds:contract id="contract" name="agree" contentLabel="Contract" acceptLabel="x">' +
            '<p><strong>MANDATE</strong></p>' +
            '</kds:contract>'
        ).contains('<div class="kds-contract-content" role="region" tabindex="0" aria-label="Contract"><p><strong>MANDATE</strong></p></div>')
    }

    void 'contentLabelCode and acceptLabelCode resolve messages, escaping an unregistered code default'() {
        given:
        def code = '<b>x</b>'

        expect:
        applyTemplate(
            '<kds:contract id="contract" name="agree" contentLabelCode="${code}" acceptLabelCode="${code}">y</kds:contract>',
            [code: code]
        ).with { html ->
            html.contains('aria-label="&lt;b&gt;x&lt;/b&gt;"') &&
            html.contains('<span>&lt;b&gt;x&lt;/b&gt;</span>')
        }
    }

    void 'contentLabelCode resolving a real bundle message with a quote does not break the attribute'() {
        given:
        messageSource.addMessage('contract.label', Locale.ENGLISH, 'Read "carefully"')

        expect:
        applyTemplate(
            '<kds:contract id="contract" name="agree" contentLabelCode="contract.label" acceptLabel="x">y</kds:contract>'
        ).contains('aria-label="Read &quot;carefully&quot;"')
    }

    void 'missing id, name, contentLabel or acceptLabel throws GrailsTagException'() {
        when:
        applyTemplate('<kds:contract id="contract" contentLabel="x" acceptLabel="y">z</kds:contract>')

        then:
        thrown(GrailsTagException)
    }

    void 'escapes script payloads in id, name, contentLabel, acceptLabel and hint'() {
        given:
        def payload = '<script>alert(1)</script>'

        expect:
        !applyTemplate(
            '<kds:contract id="${payload}" name="${payload}" contentLabel="${payload}" acceptLabel="${payload}" hint="${payload}">y</kds:contract>',
            [payload: payload]
        ).contains('<script>')
    }
}
