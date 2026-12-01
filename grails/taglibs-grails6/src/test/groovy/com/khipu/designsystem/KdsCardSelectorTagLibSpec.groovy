package com.khipu.designsystem

import grails.testing.web.taglib.TagLibUnitTest
import org.grails.taglib.GrailsTagException
import spock.lang.Specification

class KdsCardSelectorTagLibSpec extends Specification implements TagLibUnitTest<KdsCardSelectorTagLib> {

    void 'group renders role=radiogroup with aria-label'() {
        expect:
        applyTemplate('<kds:cardSelectorGroup label="Tipo de contribuyente">x</kds:cardSelectorGroup>') ==
            '<div class="kds-card-selector-group" role="radiogroup" aria-label="Tipo de contribuyente">x</div>'
    }

    void 'labelCode resolving a real bundle message with a quote does not break the attribute'() {
        given:
        messageSource.addMessage('taxpayer.type.label', Locale.ENGLISH, 'Choose "your" type')

        expect:
        applyTemplate('<kds:cardSelectorGroup labelCode="taxpayer.type.label">x</kds:cardSelectorGroup>')
            .contains('aria-label="Choose &quot;your&quot; type"')
    }

    void 'group requires a non-blank label: a blank string is treated as missing'() {
        when:
        applyTemplate('<kds:cardSelectorGroup label="   ">x</kds:cardSelectorGroup>')

        then:
        thrown(GrailsTagException)
    }

    void 'group layout=list adds the modifier class'() {
        expect:
        applyTemplate('<kds:cardSelectorGroup label="x" layout="list">y</kds:cardSelectorGroup>') ==
            '<div class="kds-card-selector-group kds-card-selector-group--list" role="radiogroup" aria-label="x">y</div>'
    }

    void 'group requires label or labelCode'() {
        when:
        applyTemplate('<kds:cardSelectorGroup>x</kds:cardSelectorGroup>')

        then:
        thrown(GrailsTagException)
    }

    void 'minimal selector: id, name, value, title, no icon/badge/description/body'() {
        expect:
        applyTemplate('<kds:cardSelector id="flow-legal" name="flowType" value="LEGAL_ENTITY" title="Legal entity"/>') ==
            '<div class="kds-card-selector kds-card-selector--radio">' +
            '<input type="radio" class="kds-card-selector-radio" id="flow-legal" name="flowType" value="LEGAL_ENTITY"/>' +
            '<label for="flow-legal" class="kds-card-selector-title">Legal entity</label>' +
            '</div>'
    }

    void 'full selector with icon, description and details body'() {
        expect:
        applyTemplate(
            '<kds:cardSelector id="flow-legal" name="flowType" value="LEGAL_ENTITY" icon="business" ' +
            'required="true" checked="true" title="Legal entity" description="Established companies.">' +
            '<span class="kds-card-selector-eyebrow">You will need</span><ul><li>x</li></ul>' +
            '</kds:cardSelector>'
        ) ==
            '<div class="kds-card-selector kds-card-selector--radio">' +
            '<input type="radio" class="kds-card-selector-radio" id="flow-legal" name="flowType" value="LEGAL_ENTITY" ' +
            'aria-describedby="flow-legal-description" required checked/>' +
            '<span class="kds-card-selector-icon" aria-hidden="true"><i class="material-symbols-outlined">business</i></span>' +
            '<label for="flow-legal" class="kds-card-selector-title">Legal entity</label>' +
            '<span class="kds-card-selector-description" id="flow-legal-description">Established companies.</span>' +
            '<div class="kds-card-selector-details"><span class="kds-card-selector-eyebrow">You will need</span><ul><li>x</li></ul></div>' +
            '</div>'
    }

    void 'badge and badgeColor render with the color modifier and both ids in aria-describedby, badge then description'() {
        expect:
        applyTemplate(
            '<kds:cardSelector id="prod-pi" name="producto" value="pi" title="Cobrar" ' +
            'description="desc" badge="Instant Payments" badgeColor="info"/>'
        ).contains('<span class="kds-card-selector-badge kds-card-selector-badge--info" id="prod-pi-badge">Instant Payments</span>') &&
        applyTemplate(
            '<kds:cardSelector id="prod-pi" name="producto" value="pi" title="Cobrar" ' +
            'description="desc" badge="Instant Payments" badgeColor="info"/>'
        ).contains('aria-describedby="prod-pi-badge prod-pi-description"')
    }

    void 'disabled renders the disabled attribute on the radio'() {
        expect:
        applyTemplate('<kds:cardSelector id="x" name="n" value="v" title="t" disabled="true"/>')
            .contains('<input type="radio" class="kds-card-selector-radio" id="x" name="n" value="v" disabled/>')
    }

    void 'layout row adds kds-card-selector--row, compact adds both modifiers'() {
        expect:
        applyTemplate('<kds:cardSelector id="x" name="n" value="v" title="t" layout="row"/>')
            .startsWith('<div class="kds-card-selector kds-card-selector--radio kds-card-selector--row">')
        applyTemplate('<kds:cardSelector id="x" name="n" value="v" title="t" layout="compact"/>')
            .startsWith('<div class="kds-card-selector kds-card-selector--radio kds-card-selector--row kds-card-selector--compact">')
    }

    void 'titleCode resolves an unregistered code with the escaped code as fallback text'() {
        given:
        def code = '<b>bold</b>'

        expect:
        applyTemplate('<kds:cardSelector id="x" name="n" value="v" titleCode="${code}"/>', [code: code])
            .contains('<label for="x" class="kds-card-selector-title">&lt;b&gt;bold&lt;/b&gt;</label>')
    }

    void 'empty description/badge do not emit their element nor the aria-describedby'() {
        expect:
        def html = applyTemplate('<kds:cardSelector id="x" name="n" value="v" title="t" description="" badge="   "/>')
        !html.contains('kds-card-selector-description')
        !html.contains('kds-card-selector-badge')
        !html.contains('aria-describedby')
    }

    void 'empty body does not emit the details div'() {
        expect:
        !applyTemplate('<kds:cardSelector id="x" name="n" value="v" title="t"></kds:cardSelector>').contains('kds-card-selector-details')
    }

    void 'escapes script payloads in every text attribute, value and id'() {
        given:
        def payload = '<script>alert(1)</script>'

        expect:
        def html = applyTemplate(
            '<kds:cardSelector id="${payload}" name="${payload}" value="${payload}" title="${payload}" ' +
            'description="${payload}" badge="${payload}" icon="${payload}"/>',
            [payload: payload]
        )
        !html.contains('<script>')
    }

    void 'missing a required attribute throws GrailsTagException naming it'() {
        when:
        applyTemplate('<kds:cardSelector name="n" value="v" title="t"/>')

        then:
        GrailsTagException ex = thrown(GrailsTagException)
        ex.message.contains('id')
    }

    void 'a blank id (empty or whitespace-only) is treated as missing, not as present'() {
        when:
        applyTemplate('<kds:cardSelector id="" name="n" value="v" title="t"/>')

        then:
        thrown(GrailsTagException)

        when:
        applyTemplate('<kds:cardSelector id="   " name="n" value="v" title="t"/>')

        then:
        thrown(GrailsTagException)
    }
}
