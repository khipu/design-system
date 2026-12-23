import { describe, expect, it } from 'vitest';
import fs from 'node:fs';
import path from 'node:path';
import { extractMarkedBlocks, assertSelfContained, stripKnownImports } from './build-css-only.js';

describe('extractMarkedBlocks', () => {
    it('extracts a single marked block in order', () => {
        const css = `
.unrelated { color: red; }
/* css-only:start Foo */
.foo { color: blue; }
/* css-only:end Foo */
.unrelated-2 { color: green; }
`;
        expect(extractMarkedBlocks(css)).toEqual([
            { name: 'Foo', css: '.foo { color: blue; }' },
        ]);
    });

    it('preserves file order across different block names', () => {
        const css = `
/* css-only:start Second */
.second {}
/* css-only:end Second */
/* css-only:start First */
.first {}
/* css-only:end First */
`;
        expect(extractMarkedBlocks(css).map((b) => b.name)).toEqual(['Second', 'First']);
    });

    it('returns every non-contiguous pair sharing the same name, in order, without merging them', () => {
        const css = `
/* css-only:start Alert */
.alert-a {}
/* css-only:end Alert */
.alert-close-i-rule-out-of-scope {}
/* css-only:start Alert */
.alert-b {}
/* css-only:end Alert */
`;
        const blocks = extractMarkedBlocks(css);
        expect(blocks).toEqual([
            { name: 'Alert', css: '.alert-a {}' },
            { name: 'Alert', css: '.alert-b {}' },
        ]);
    });

    it('throws when no markers are present', () => {
        expect(() => extractMarkedBlocks('.foo { color: red; }')).toThrow(
            /No css-only:start\/end markers found/,
        );
    });

    it('throws when a start marker has no matching end marker (e.g. a typo in the name)', () => {
        const css = `
/* css-only:start Chip */
.chip {}
/* css-only:end Chp */
`;
        expect(() => extractMarkedBlocks(css)).toThrow(/Unbalanced css-only markers/);
    });

    it('throws when start and end counts differ even if every name looks fine individually', () => {
        const css = `
/* css-only:start Foo */
.foo {}
/* css-only:end Foo */
/* css-only:start Bar */
.bar {}
`;
        expect(() => extractMarkedBlocks(css)).toThrow(/Unbalanced css-only markers/);
    });

    it('excludes the Material Symbols ligature sizing rules from the real source file', () => {
        const componentsCSS = fs.readFileSync(
            path.join(__dirname, '../customizations/khipu-components.css'),
            'utf8',
        );
        const extracted = extractMarkedBlocks(componentsCSS)
            .map((b) => b.css)
            .join('\n');

        expect(extracted).not.toMatch(/\.kds-alert-close\s+i\s*\{/);
        expect(extracted).not.toMatch(/\.kds-status-block-icon\s+i\s*\{/);
    });

    it('never ships the word "banco" in any extracted block (khipu-more-core inlines this bundle verbatim into every bank-linking page, and some of its tests assert the bank-neutral khipu.com/API-key flow pages never contain that word)', () => {
        const componentsCSS = fs.readFileSync(
            path.join(__dirname, '../customizations/khipu-components.css'),
            'utf8',
        );
        const extracted = extractMarkedBlocks(componentsCSS)
            .map((b) => b.css)
            .join('\n');

        expect(extracted).not.toMatch(/banco/i);
    });

    it('never ships .kds-card-outlined without its own base rule (it has none marked, out of scope)', () => {
        const componentsCSS = fs.readFileSync(
            path.join(__dirname, '../customizations/khipu-components.css'),
            'utf8',
        );
        const extracted = extractMarkedBlocks(componentsCSS)
            .map((b) => b.css)
            .join('\n');

        expect(extracted).not.toMatch(/kds-card-outlined/);
    });

    it('ships only the Button variants khipu-more-core uses, not the full component', () => {
        const componentsCSS = fs.readFileSync(
            path.join(__dirname, '../customizations/khipu-components.css'),
            'utf8',
        );
        const extracted = extractMarkedBlocks(componentsCSS)
            .map((b) => b.css)
            .join('\n');

        expect(extracted).toMatch(/kds-btn-primary/);
        expect(extracted).toMatch(/(?:button|a)\.kds-btn-outlined\b(?!-)/);
        expect(extracted).toMatch(/kds-btn-text/);
        expect(extracted).toMatch(/kds-btn-block/);

        expect(extracted).not.toMatch(/kds-btn-secondary/);
        // outlined-white/outlined-success appear as :not() exclusions in a shared dark-mode
        // rule whose matched selector (.kds-btn-outlined) IS shipped - only their own base
        // rules (always "button."/"a." prefixed, see khipu-components.css) must be absent.
        expect(extracted).not.toMatch(/(?:button|a)\.kds-btn-outlined-white\b/);
        expect(extracted).not.toMatch(/(?:button|a)\.kds-btn-outlined-success\b/);
        expect(extracted).not.toMatch(/kds-btn-error-text/);
        expect(extracted).not.toMatch(/kds-btn-sm/);
        expect(extracted).not.toMatch(/kds-btn-md/);
        expect(extracted).not.toMatch(/kds-btn-label/);
        expect(extracted).not.toMatch(/kds-icon-start/);
        expect(extracted).not.toMatch(/kds-icon-end/);
        expect(extracted).not.toMatch(/\.kds-fab/);
    });
});

describe('stripKnownImports', () => {
    it('strips the external Google Fonts import', () => {
        const css = "@import url('https://fonts.googleapis.com/css2?family=Public+Sans');\n.foo {}";
        expect(stripKnownImports(css, 'test.css')).toBe('.foo {}');
    });

    it('strips a local self-reference to css-variables.css', () => {
        const css = "@import url('../../tokens/css-variables.css');\n.foo {}";
        expect(stripKnownImports(css, 'test.css')).toBe('.foo {}');
    });

    it('throws on an unexpected external import instead of silently dropping it', () => {
        const css = "@import url('https://cdn.example.com/other.css');\n.foo {}";
        expect(() => stripKnownImports(css, 'test.css')).toThrow(/Unexpected @import in test\.css/);
    });

    it('throws on an unexpected local import instead of silently dropping it', () => {
        const css = "@import url('./some-other-partial.css');\n.foo {}";
        expect(() => stripKnownImports(css, 'test.css')).toThrow(/Unexpected @import in test\.css/);
    });

    it('leaves CSS with no @import untouched', () => {
        expect(stripKnownImports('.foo { color: red; }', 'test.css')).toBe('.foo { color: red; }');
    });
});

describe('assertSelfContained', () => {
    it.each([
        ['@import', '@import url("https://fonts.googleapis.com/x.css");'],
        ['@IMPORT uppercase', '@IMPORT url("https://fonts.googleapis.com/x.css");'],
        ['@font-face', '@font-face { font-family: "X"; src: url(x.woff2); }'],
        ['@FONT-FACE uppercase', '@FONT-FACE { font-family: "X"; src: url(x.woff2); }'],
        ['url(https://...)', '.icon { background: url(https://cdn.example.com/x.png); }'],
        ['url(HTTPS://...) uppercase scheme', '.icon { background: url(HTTPS://cdn.example.com/x.png); }'],
        ['url(//...) protocol-relative', '.icon { background: url(//cdn.example.com/x.png); }'],
        ['URL( "http://...") mixed case and spacing', '.icon { background: URL( "http://cdn.example.com/x.png" ); }'],
    ])('rejects %s', (_label, css) => {
        expect(() => assertSelfContained(css)).toThrow();
    });

    it.each([
        ['url(data:...)', '.icon { background: url(data:image/png;base64,AAAA); }'],
        ['relative url()', '.icon { background: url(../images/x.svg); }'],
        ['bare relative url() with no path segment', '.icon { background: url(x.svg); }'],
        ['plain CSS with no @import/@font-face/url', '.foo { color: var(--kds-color-text-primary); }'],
    ])('accepts %s', (_label, css) => {
        expect(() => assertSelfContained(css)).not.toThrow();
    });
});
