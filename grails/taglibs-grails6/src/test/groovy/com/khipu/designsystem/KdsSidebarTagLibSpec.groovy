package com.khipu.designsystem

import grails.testing.web.taglib.TagLibUnitTest
import org.grails.taglib.GrailsTagException
import spock.lang.Specification

class KdsSidebarTagLibSpec extends Specification implements TagLibUnitTest<KdsSidebarTagLib> {

    void setup() {
        messageSource.addMessage('menu.label', Locale.ENGLISH, 'Account menu')
        messageSource.addMessage('menuEntry.menu.label', Locale.ENGLISH, 'Menu')
        messageSource.addMessage('default.button.close.label', Locale.ENGLISH, 'Close menu')
    }

    void 'without body: header is not a button, icon wins over avatar, items render with icon'() {
        expect:
        applyTemplate(
            '<kds:sidebar id="material-sidebar" title="Configure" subtitle="ana@x.cl" icon="settings" avatar="A" ' +
            'items="${items}"/>',
            [items: [[label: 'Profile', href: '/profile', icon: 'account_circle']]]
        ) ==
            '<aside class="kds-sidebar" id="material-sidebar">' +
            '<div class="kds-sidebar-mobile-header"><span>Menu</span>' +
            '<button type="button" class="kds-sidebar-close-btn" aria-label="Close menu">' +
            '<i class="material-symbols-outlined" aria-hidden="true">close</i></button></div>' +
            '<div class="kds-sidebar-header">' +
            '<i class="material-symbols-outlined kds-sidebar-icon" aria-hidden="true">settings</i>' +
            '<div class="kds-sidebar-header-text"><div class="kds-sidebar-title">Configure</div>' +
            '<div class="kds-sidebar-subtitle">ana@x.cl</div></div>' +
            '</div>' +
            '<nav class="kds-sidebar-nav" aria-label="Account menu">' +
            '<a href="/profile" class="kds-sidebar-nav-item">' +
            '<i class="material-symbols-outlined" aria-hidden="true">account_circle</i><span>Profile</span></a>' +
            '</nav></aside>'
    }

    void 'with body: header becomes a toggle button wrapping the dropdown'() {
        expect:
        applyTemplate(
            '<kds:sidebar title="Configure" items="${items}"><a class="kds-sidebar-nav-item" href="/logout">Logout</a></kds:sidebar>',
            [items: []]
        ).contains(
            '<button type="button" class="kds-sidebar-header-toggle" aria-haspopup="true" ' +
            'aria-expanded="false" aria-controls="material-sidebar-menu">' +
            '<div class="kds-sidebar-header-text"><div class="kds-sidebar-title">Configure</div></div>' +
            '<i class="material-symbols-outlined kds-sidebar-dropdown-icon" aria-hidden="true">expand_more</i></button>' +
            '<div id="material-sidebar-menu" class="kds-sidebar-header-dropdown surface elevate border small-round">' +
            '<a class="kds-sidebar-nav-item" href="/logout">Logout</a></div>'
        )
    }

    void 'the dropdown body is not re-escaped'() {
        expect:
        applyTemplate(
            '<kds:sidebar title="t" items="${items}"><b>raw</b></kds:sidebar>',
            [items: []]
        ).contains('<div id="material-sidebar-menu" class="kds-sidebar-header-dropdown surface elevate border small-round"><b>raw</b></div>')
    }

    void 'avatar renders when icon is absent'() {
        expect:
        applyTemplate(
            '<kds:sidebar title="t" avatar="A" items="${items}"/>',
            [items: []]
        ).contains('<div class="kds-sidebar-avatar" aria-hidden="true">A</div>')
    }

    void 'an active item gets .active and aria-current=page; an external item gets target=_blank'() {
        expect:
        def html = applyTemplate(
            '<kds:sidebar title="t" items="${items}"/>',
            [items: [
                [label: 'Accounts', href: '/accounts', active: true],
                [label: 'Docs', href: 'https://docs.khipu.com', external: true],
            ]]
        )
        html.contains('<a href="/accounts" class="kds-sidebar-nav-item active" aria-current="page"><span>Accounts</span></a>')
        html.contains('<a href="https://docs.khipu.com" class="kds-sidebar-nav-item" target="_blank" rel="noopener noreferrer"><span>Docs</span></a>')
    }

    void 'with two active items, only the first keeps .active and aria-current'() {
        expect:
        def html = applyTemplate(
            '<kds:sidebar title="t" items="${items}"/>',
            [items: [
                [label: 'First', href: '/first', active: true],
                [label: 'Second', href: '/second', active: true],
            ]]
        )
        html.contains('<a href="/first" class="kds-sidebar-nav-item active" aria-current="page">')
        html.contains('<a href="/second" class="kds-sidebar-nav-item"><span>Second</span></a>')
        !html.contains('/second" class="kds-sidebar-nav-item active"')
    }

    void 'an item with an unsafe href is skipped, not printed as null'() {
        expect:
        !applyTemplate(
            '<kds:sidebar title="t" items="${items}"/>',
            [items: [[label: 'Evil', href: 'javascript:alert(1)']]]
        ).contains('Evil')
    }

    void 'subtitle is omitted when absent'() {
        expect:
        !applyTemplate('<kds:sidebar title="t" items="${items}"/>', [items: []]).contains('kds-sidebar-subtitle')
    }

    void 'missing items or title throws GrailsTagException'() {
        when:
        applyTemplate('<kds:sidebar title="t"/>')

        then:
        thrown(GrailsTagException)

        when:
        applyTemplate('<kds:sidebar items="${items}"/>', [items: []])

        then:
        thrown(GrailsTagException)
    }

    void 'escapes script payloads in title, subtitle, item label and icon'() {
        given:
        def payload = '<script>alert(1)</script>'

        expect:
        !applyTemplate(
            '<kds:sidebar title="${payload}" subtitle="${payload}" items="${items}"/>',
            [payload: payload, items: [[label: payload, href: '/x', icon: payload]]]
        ).contains('<script>')
    }
}
