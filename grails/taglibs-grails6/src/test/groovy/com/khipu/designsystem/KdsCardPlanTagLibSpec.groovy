package com.khipu.designsystem

import grails.testing.web.taglib.TagLibUnitTest
import org.grails.taglib.GrailsTagException
import spock.lang.Specification

class KdsCardPlanTagLibSpec extends Specification implements TagLibUnitTest<KdsCardPlanTagLib> {

    void 'group renders role=radiogroup with aria-label'() {
        expect:
        applyTemplate('<kds:cardPlanGroup label="Billing plan">x</kds:cardPlanGroup>') ==
            '<div class="kds-card-plan-group" role="radiogroup" aria-label="Billing plan">x</div>'
    }

    void 'group requires label or labelCode'() {
        when:
        applyTemplate('<kds:cardPlanGroup>x</kds:cardPlanGroup>')

        then:
        thrown(GrailsTagException)
    }

    void 'labelCode resolving a real bundle message with a quote does not break the attribute'() {
        given:
        messageSource.addMessage('plan.select.label', Locale.ENGLISH, 'Choose "your" plan')

        expect:
        applyTemplate('<kds:cardPlanGroup labelCode="plan.select.label">x</kds:cardPlanGroup>')
            .contains('aria-label="Choose &quot;your&quot; plan"')
    }

    void 'non-selectable plan: plain h3 title, no input, no ids, no --selectable class'() {
        expect:
        applyTemplate('<kds:cardPlan title="Pro" price="29.990 CLP"/>') ==
            '<div class="kds-card-plan">' +
            '<div class="kds-card-plan-header"><h3>Pro</h3></div>' +
            '<div class="kds-card-plan-price"><span class="kds-price">29.990 CLP</span></div>' +
            '</div>'
    }

    void 'selectable plan requires id: throws without it'() {
        when:
        applyTemplate('<kds:cardPlan name="plan" value="full" title="Full" price="x"/>')

        then:
        GrailsTagException ex = thrown(GrailsTagException)
        ex.message.contains('id')
    }

    void 'selectable plan without id but not selectable is valid'() {
        expect:
        applyTemplate('<kds:cardPlan title="Pro" price="x"/>').contains('<h3>Pro</h3>')
    }

    void 'selectable plan: radio, label-wrapped title, priced id, badge id, required/checked'() {
        expect:
        applyTemplate(
            '<kds:cardPlan id="plan-full" name="plan" value="full" title="Full" price="2,9%" ' +
            'period="month" description="Volume discounts." recommended="true" badge="Recommended" ' +
            'required="true" checked="true"/>'
        ) ==
            '<div class="kds-card-plan kds-card-plan--selectable recommended">' +
            '<input type="radio" class="kds-card-plan-radio" id="plan-full" name="plan" value="full" ' +
            'aria-describedby="plan-full-price plan-full-badge" required checked/>' +
            '<div class="kds-card-plan-header"><h3><label for="plan-full">Full</label></h3></div>' +
            '<div class="kds-card-plan-price" id="plan-full-price"><span class="kds-price">2,9%</span>' +
            '<span class="kds-price-period">/month</span></div>' +
            '<div class="kds-card-plan-description">Volume discounts.</div>' +
            '<span class="kds-card-plan-badge" id="plan-full-badge">Recommended</span>' +
            '</div>'
    }

    void 'without badge, aria-describedby only references the price id'() {
        expect:
        applyTemplate('<kds:cardPlan id="x" name="n" value="v" title="t" price="p"/>')
            .contains('aria-describedby="x-price"')
    }

    void 'null and empty period/description do not emit their element'() {
        expect:
        def html1 = applyTemplate('<kds:cardPlan title="t" price="p" period="${missing}" description="${missing}"/>', [missing: null])
        !html1.contains('kds-price-period')
        !html1.contains('kds-card-plan-description')

        def html2 = applyTemplate('<kds:cardPlan title="t" price="p" period="" description="  "/>')
        !html2.contains('kds-price-period')
        !html2.contains('kds-card-plan-description')
    }

    void 'empty features list does not emit a ul'() {
        expect:
        !applyTemplate('<kds:cardPlan title="t" price="p" features="${features}"/>', [features: []]).contains('<ul')
    }

    void 'features render escaped, with a check icon per item only when checkFeatures is set'() {
        expect:
        def withCheck = applyTemplate(
            '<kds:cardPlan title="t" price="p" checkFeatures="true" features="${features}"/>',
            [features: ['A', 'B']]
        )
        withCheck.contains('<ul class="kds-card-plan-features kds-card-plan-features--check">')
        withCheck.contains('<li><i class="material-symbols-outlined" aria-hidden="true">check</i>A</li>')

        def withoutCheck = applyTemplate(
            '<kds:cardPlan title="t" price="p" features="${features}"/>',
            [features: ['A']]
        )
        withoutCheck.contains('<ul class="kds-card-plan-features">')
        withoutCheck.contains('<li>A</li>')
    }

    void 'badgeCode resolves an unregistered code to its escaped text'() {
        given:
        def code = '<b>rec</b>'

        expect:
        applyTemplate('<kds:cardPlan title="t" price="p" badgeCode="${code}"/>', [code: code])
            .contains('<span class="kds-card-plan-badge">&lt;b&gt;rec&lt;/b&gt;</span>')
    }

    void 'escapes script payloads in title, price, period, description, features, badge, name, value and id'() {
        given:
        def payload = '<script>alert(1)</script>'

        expect:
        def html = applyTemplate(
            '<kds:cardPlan id="${payload}" name="${payload}" value="${payload}" title="${payload}" price="${payload}" ' +
            'period="${payload}" description="${payload}" badge="${payload}" features="${features}"/>',
            [payload: payload, features: [payload]]
        )
        !html.contains('<script>')
    }
}
