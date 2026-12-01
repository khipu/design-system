package com.khipu.designsystem

import grails.testing.web.taglib.TagLibUnitTest
import org.grails.taglib.GrailsTagException
import spock.lang.Specification

class KdsFeedbackCardTagLibSpec extends Specification implements TagLibUnitTest<KdsFeedbackCardTagLib> {

    void 'not submitted: default icon, body and submit button, no tabindex'() {
        expect:
        applyTemplate(
            '<kds:feedbackCard id="feedback" title="How did you hear about us?" description="Helps us improve." ' +
            'submitLabel="Send"><select>x</select></kds:feedbackCard>'
        ) ==
            '<section class="kds-feedback-card" aria-labelledby="feedback-title" aria-live="polite">' +
            '<span class="kds-feedback-card-icon" aria-hidden="true"><i class="material-symbols-outlined">auto_awesome</i></span>' +
            '<div class="kds-feedback-card-body">' +
            '<div class="kds-feedback-card-text">' +
            '<div class="kds-feedback-card-title" id="feedback-title">How did you hear about us?</div>' +
            '<div class="kds-feedback-card-description">Helps us improve.</div>' +
            '</div><select>x</select>' +
            '<button type="submit" class="kds-btn kds-btn-outlined"><span class="kds-btn-label">Send</span></button>' +
            '</div></section>'
    }

    void 'submitted: --submitted class, forced check icon, tabindex=-1, no body nor button'() {
        expect:
        applyTemplate(
            '<kds:feedbackCard id="feedback" submitted="true" icon="auto_awesome" ' +
            'thanksTitle="Thanks for telling us!" thanksDescription="Your answer helps."><select>x</select></kds:feedbackCard>'
        ) ==
            '<section class="kds-feedback-card kds-feedback-card--submitted" aria-labelledby="feedback-title" aria-live="polite">' +
            '<span class="kds-feedback-card-icon" aria-hidden="true"><i class="material-symbols-outlined">check</i></span>' +
            '<div class="kds-feedback-card-body">' +
            '<div class="kds-feedback-card-text">' +
            '<div class="kds-feedback-card-title" id="feedback-title" tabindex="-1">Thanks for telling us!</div>' +
            '<div class="kds-feedback-card-description">Your answer helps.</div>' +
            '</div></div></section>'
    }

    void 'not submitted: the submit button never carries disabled'() {
        expect:
        !applyTemplate('<kds:feedbackCard id="feedback" title="t"></kds:feedbackCard>').contains('disabled')
    }

    void 'submitLabelCode defaults to default.button.send.label when not overridden'() {
        given:
        messageSource.addMessage('default.button.send.label', Locale.ENGLISH, 'Submit')

        expect:
        applyTemplate('<kds:feedbackCard id="feedback" title="t"></kds:feedbackCard>')
            .contains('<span class="kds-btn-label">Submit</span>')
    }

    void 'description/thanksDescription are omitted when blank'() {
        expect:
        !applyTemplate('<kds:feedbackCard id="feedback" title="t" description=""></kds:feedbackCard>')
            .contains('kds-feedback-card-description')
        !applyTemplate('<kds:feedbackCard id="feedback" submitted="true" thanksTitle="t" thanksDescription="  "></kds:feedbackCard>')
            .contains('kds-feedback-card-description')
    }

    void 'missing title when not submitted, or thanksTitle when submitted, throws GrailsTagException'() {
        when:
        applyTemplate('<kds:feedbackCard id="feedback"></kds:feedbackCard>')

        then:
        thrown(GrailsTagException)

        when:
        applyTemplate('<kds:feedbackCard id="feedback" submitted="true"></kds:feedbackCard>')

        then:
        thrown(GrailsTagException)
    }

    void 'escapes script payloads in id, title, description, icon and submitLabel'() {
        given:
        def payload = '<script>alert(1)</script>'

        expect:
        !applyTemplate(
            '<kds:feedbackCard id="${payload}" title="${payload}" description="${payload}" icon="${payload}" ' +
            'submitLabel="${payload}"></kds:feedbackCard>',
            [payload: payload]
        ).contains('<script>')
    }
}
