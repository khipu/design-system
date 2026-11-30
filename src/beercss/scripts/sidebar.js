/**
 * Khipu Sidebar Navigation - Internal Interactions
 *
 * Vanilla mirror of KdsNavbar + KdsSidebar for server-rendered pages (payment GSP):
 * - Header dropdown (context switcher)
 * - Active nav item
 * - Mobile drawer opened by the navbar hamburger
 *
 * Markup (same as KdsSidebar / kds:sidebar): the header dropdown is driven by a
 * `button.kds-sidebar-header-toggle` (aria-expanded, aria-controls). The legacy markup
 * without that button (a clickable `.kds-sidebar-header` div, payment's
 * `mat:sidebarHeader`) keeps working as before.
 */

(function(global) {
    'use strict';

    var MOBILE_QUERY = '(max-width: 768px)';

    function setArrow(header, open) {
        var arrow = header.querySelector('.kds-sidebar-dropdown-icon');
        if (arrow) arrow.style.transform = open ? 'rotate(180deg)' : '';
    }

    /**
     * Header dropdown. With `button.kds-sidebar-header-toggle`: keyboard operable, keeps
     * aria-expanded in sync, Escape closes it and returns focus to the toggle. Without it
     * (legacy markup): the whole header toggles on click.
     * @param {HTMLElement} sidebar
     */
    function initHeaderDropdown(sidebar) {
        var header = sidebar.querySelector('.kds-sidebar-header');
        var dropdown = sidebar.querySelector('.kds-sidebar-header-dropdown');
        if (!header || !dropdown) return;

        var toggle = header.querySelector('.kds-sidebar-header-toggle');

        function setOpen(open) {
            dropdown.classList.toggle('kds-dropdown-open', open);
            if (toggle) {
                toggle.setAttribute('aria-expanded', open ? 'true' : 'false');
            } else {
                setArrow(header, open);
            }
        }

        function isOpen() {
            return dropdown.classList.contains('kds-dropdown-open');
        }

        (toggle || header).addEventListener('click', function(e) {
            // Legacy markup: a click on a dropdown link is handled below, not as a toggle.
            if (!toggle && dropdown.contains(e.target)) return;
            e.stopPropagation();
            setOpen(!isOpen());
        });

        document.addEventListener('click', function(e) {
            if (isOpen() && !header.contains(e.target)) setOpen(false);
        });

        header.addEventListener('keydown', function(e) {
            if (e.key === 'Escape' && isOpen()) {
                // Close only the menu, not the mobile drawer.
                e.stopPropagation();
                setOpen(false);
                if (toggle) toggle.focus();
            }
        });

        dropdown.querySelectorAll('a').forEach(function(option) {
            option.addEventListener('click', function() {
                setOpen(false);
            });
        });
    }

    /**
     * Active nav item: the server marks the current page (`.active` +
     * `aria-current="page"`). On click the highlight moves right away (before the page
     * loads) and `aria-current` moves with it.
     * @param {HTMLElement} sidebar
     */
    function initNavItems(sidebar) {
        // Dropdown links share the class but are not navigation items.
        var navItems = Array.prototype.filter.call(
            sidebar.querySelectorAll('.kds-sidebar-nav-item'),
            function(item) { return !item.closest('.kds-sidebar-header-dropdown'); }
        );

        navItems.forEach(function(item) {
            item.addEventListener('click', function(e) {
                if (this.getAttribute('href') === '#') e.preventDefault();
                // Opening in a new tab leaves the current page as it is.
                if (this.getAttribute('target') === '_blank') return;

                navItems.forEach(function(navItem) {
                    navItem.classList.remove('active');
                    navItem.removeAttribute('aria-current');
                });
                this.classList.add('active');
                this.setAttribute('aria-current', 'page');

                sidebar.dispatchEvent(new CustomEvent('kds-sidebar-nav-change', {
                    detail: {
                        item: this,
                        text: (this.querySelector('span') || {}).textContent || ''
                    },
                    bubbles: true
                }));
            });
        });
    }

    /**
     * Mobile drawer: the hamburger opens it (aria-expanded in sync), focus moves to the
     * close button, Escape or the close button close it and focus returns to the
     * hamburger. While closed on mobile the drawer is `inert` (its links are off-screen:
     * neither tabbable nor read). On desktop it is never inert.
     * @param {HTMLElement} sidebar
     */
    function initMobileMenu(sidebar) {
        var hamburger = document.querySelector('.kds-hamburger-btn');
        var closeBtn = sidebar.querySelector('.kds-sidebar-close-btn');
        var mobile = typeof global.matchMedia === 'function' ? global.matchMedia(MOBILE_QUERY) : null;

        function isOpen() {
            return sidebar.classList.contains('kds-sidebar-open');
        }

        function syncInert() {
            if (mobile && mobile.matches && !isOpen()) sidebar.setAttribute('inert', '');
            else sidebar.removeAttribute('inert');
        }

        function setOpen(open, returnFocus) {
            sidebar.classList.toggle('kds-sidebar-open', open);
            if (hamburger) hamburger.setAttribute('aria-expanded', open ? 'true' : 'false');
            syncInert();
            if (open && closeBtn) closeBtn.focus();
            if (!open && returnFocus && hamburger) hamburger.focus();
        }

        syncInert();
        if (mobile) {
            if (typeof mobile.addEventListener === 'function') mobile.addEventListener('change', syncInert);
            else if (typeof mobile.addListener === 'function') mobile.addListener(syncInert);
        }

        if (hamburger) {
            if (!hamburger.hasAttribute('aria-expanded')) hamburger.setAttribute('aria-expanded', 'false');
            hamburger.addEventListener('click', function() {
                setOpen(!isOpen(), false);
            });
        }

        if (closeBtn) {
            closeBtn.addEventListener('click', function() {
                setOpen(false, true);
            });
        }

        document.addEventListener('keydown', function(e) {
            if (e.key === 'Escape' && isOpen()) setOpen(false, true);
        });
    }

    /**
     * Initialize sidebar internal interactions. Pages without a sidebar (e.g. the
     * onboarding flow) are a no-op. Safe to call more than once.
     * @param {Object} options - Configuration options
     * @param {string} options.sidebarSelector - CSS selector for sidebar element
     */
    function init(options) {
        options = options || {};
        var sidebar = document.querySelector(options.sidebarSelector || '.kds-sidebar');
        if (!sidebar || sidebar.hasAttribute('data-kds-sidebar-ready')) return;
        sidebar.setAttribute('data-kds-sidebar-ready', '');

        initHeaderDropdown(sidebar);
        initNavItems(sidebar);
        initMobileMenu(sidebar);
    }

    var KhipuSidebar = {
        init: init
    };

    // AMD support
    if (typeof define === 'function' && define.amd) {
        define(function() {
            return KhipuSidebar;
        });
    }
    // CommonJS support
    else if (typeof module === 'object' && module.exports) {
        module.exports = KhipuSidebar;
    }
    // Browser global
    else {
        global.KhipuSidebar = KhipuSidebar;
    }

})(typeof window !== 'undefined' ? window : this);
