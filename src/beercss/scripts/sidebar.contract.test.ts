import { afterEach, beforeAll, describe, expect, it, vi } from 'vitest';
import sidebarScript from './sidebar.js?raw';

/**
 * sidebar.js is a plain IIFE served in khipu-beercss.js to server-rendered pages
 * (payment's panel, kds:navbar + kds:sidebar). It is run here as-is in jsdom.
 */
type SidebarApi = { init: (options?: { sidebarSelector?: string }) => void };

let api: SidebarApi;
let mobileMatches = false;

const NAVBAR = `
  <nav class="primary no-margin"><div class="kds-container-center">
    <button type="button" class="kds-hamburger-btn" aria-label="Menú"
            aria-expanded="false" aria-controls="material-sidebar">menu</button>
  </div></nav>`;

const ITEMS = `
  <nav class="kds-sidebar-nav" aria-label="Menú de la cuenta">
    <a href="#" class="kds-sidebar-nav-item active" aria-current="page"><span>Perfil</span></a>
    <a href="#" class="kds-sidebar-nav-item"><span>Cuentas</span></a>
    <a href="https://example.com" target="_blank" rel="noopener noreferrer" class="kds-sidebar-nav-item"><span>Ayuda</span></a>
  </nav>`;

function mount({ legacyHeader = false } = {}) {
  const header = legacyHeader
    ? `<div class="kds-sidebar-header">
         <div class="kds-sidebar-title">Configurar</div>
         <i class="kds-sidebar-dropdown-icon">expand_more</i>
         <div class="kds-sidebar-header-dropdown"><a href="#" class="kds-sidebar-nav-item">Salir</a></div>
       </div>`
    : `<div class="kds-sidebar-header">
         <button type="button" class="kds-sidebar-header-toggle" aria-haspopup="true"
                 aria-expanded="false" aria-controls="material-sidebar-menu">Configurar</button>
         <div id="material-sidebar-menu" class="kds-sidebar-header-dropdown">
           <a href="#" class="kds-sidebar-nav-item">Salir</a>
         </div>
       </div>`;
  document.body.innerHTML = `${NAVBAR}
    <aside class="kds-sidebar" id="material-sidebar">
      <div class="kds-sidebar-mobile-header">
        <span>Menú</span>
        <button type="button" class="kds-sidebar-close-btn" aria-label="Cerrar menú">close</button>
      </div>
      ${header}
      ${ITEMS}
    </aside>`;
  api.init();
  const q = <T extends Element>(s: string) => document.querySelector<T>(s)!;
  return {
    sidebar: q<HTMLElement>('.kds-sidebar'),
    hamburger: q<HTMLButtonElement>('.kds-hamburger-btn'),
    close: q<HTMLButtonElement>('.kds-sidebar-close-btn'),
    header: q<HTMLElement>('.kds-sidebar-header'),
    toggle: document.querySelector<HTMLButtonElement>('.kds-sidebar-header-toggle'),
    dropdown: q<HTMLElement>('.kds-sidebar-header-dropdown'),
    items: Array.from(document.querySelectorAll<HTMLAnchorElement>('.kds-sidebar-nav .kds-sidebar-nav-item')),
  };
}

const press = (el: Element, key: string) =>
  el.dispatchEvent(new KeyboardEvent('keydown', { key, bubbles: true }));

describe('sidebar.js KhipuSidebar (panel frame)', () => {
  beforeAll(() => {
    window.matchMedia = vi.fn().mockImplementation((query: string) => ({
      get matches() {
        return mobileMatches;
      },
      media: query,
      addEventListener: () => undefined,
      removeEventListener: () => undefined,
    })) as unknown as typeof window.matchMedia;
    // Run as a browser global, not as a CommonJS module.
    new Function('module', 'define', sidebarScript)(undefined, undefined);
    api = (window as unknown as { KhipuSidebar: SidebarApi }).KhipuSidebar;
  });

  afterEach(() => {
    mobileMatches = false;
    document.body.innerHTML = '';
  });

  it('is a silent no-op on pages without a sidebar', () => {
    const warn = vi.spyOn(console, 'warn');
    const log = vi.spyOn(console, 'log');
    document.body.innerHTML = '<main></main>';
    expect(() => api.init()).not.toThrow();
    expect(warn).not.toHaveBeenCalled();
    expect(log).not.toHaveBeenCalled();
    warn.mockRestore();
    log.mockRestore();
  });

  it('header toggle: opens and closes the dropdown keeping aria-expanded in sync', () => {
    const { toggle, dropdown } = mount();
    toggle!.click();
    expect(dropdown).toHaveClass('kds-dropdown-open');
    expect(toggle).toHaveAttribute('aria-expanded', 'true');
    toggle!.click();
    expect(dropdown).not.toHaveClass('kds-dropdown-open');
    expect(toggle).toHaveAttribute('aria-expanded', 'false');
  });

  it('header toggle: Escape closes only the menu and returns focus to the toggle', () => {
    const { toggle, dropdown, sidebar } = mount();
    sidebar.classList.add('kds-sidebar-open');
    toggle!.click();
    press(dropdown.querySelector('a')!, 'Escape');
    expect(dropdown).not.toHaveClass('kds-dropdown-open');
    expect(document.activeElement).toBe(toggle);
    expect(sidebar).toHaveClass('kds-sidebar-open');
  });

  it('header toggle: a click outside the header closes the menu', () => {
    const { toggle, dropdown } = mount();
    toggle!.click();
    document.body.click();
    expect(dropdown).not.toHaveClass('kds-dropdown-open');
    expect(toggle).toHaveAttribute('aria-expanded', 'false');
  });

  it('legacy header (no toggle button) still opens on click and closes from a link', () => {
    const { header, dropdown } = mount({ legacyHeader: true });
    header.click();
    expect(dropdown).toHaveClass('kds-dropdown-open');
    dropdown.querySelector('a')!.click();
    expect(dropdown).not.toHaveClass('kds-dropdown-open');
  });

  it('moves .active and aria-current together; external links and dropdown links do not', () => {
    const { items, dropdown } = mount();
    items[1].click();
    expect(items[1]).toHaveClass('active');
    expect(items[1]).toHaveAttribute('aria-current', 'page');
    expect(items[0]).not.toHaveClass('active');
    expect(items[0]).not.toHaveAttribute('aria-current');
    items[2].click();
    expect(items[1]).toHaveAttribute('aria-current', 'page');
    dropdown.querySelector('a')!.click();
    expect(items[1]).toHaveAttribute('aria-current', 'page');
  });

  it('mobile drawer: hamburger opens it, focus to close; close returns focus; aria-expanded in sync', () => {
    mobileMatches = true;
    const { sidebar, hamburger, close } = mount();
    expect(sidebar).toHaveAttribute('inert');
    hamburger.click();
    expect(sidebar).toHaveClass('kds-sidebar-open');
    expect(sidebar).not.toHaveAttribute('inert');
    expect(hamburger).toHaveAttribute('aria-expanded', 'true');
    expect(document.activeElement).toBe(close);
    close.click();
    expect(sidebar).not.toHaveClass('kds-sidebar-open');
    expect(sidebar).toHaveAttribute('inert');
    expect(hamburger).toHaveAttribute('aria-expanded', 'false');
    expect(document.activeElement).toBe(hamburger);
  });

  it('mobile drawer: Escape closes it and returns focus to the hamburger', () => {
    mobileMatches = true;
    const { sidebar, hamburger } = mount();
    hamburger.click();
    press(document.body, 'Escape');
    expect(sidebar).not.toHaveClass('kds-sidebar-open');
    expect(document.activeElement).toBe(hamburger);
  });

  it('desktop: the sidebar is never inert', () => {
    const { sidebar } = mount();
    expect(sidebar).not.toHaveAttribute('inert');
  });

  it('init twice does not double-bind (one click = one toggle)', () => {
    const { toggle, dropdown } = mount();
    api.init();
    toggle!.click();
    expect(dropdown).toHaveClass('kds-dropdown-open');
  });
});
