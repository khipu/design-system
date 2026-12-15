import { describe, expect, it } from 'vitest';
import { build, loadIcons, assertSelfContainedIcon, wrapAsSvg } from './build-icons-only.js';
import fs from 'node:fs';
import os from 'node:os';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const __dirname = path.dirname(fileURLToPath(import.meta.url));
const SOURCE_JSON_PATH = path.join(__dirname, 'khipu-icons.json');
// Same relative path build-icons-only.js itself derives OUTPUT_DIR from (not exported, since
// it's a fixed location, not a parameter of build()).
const OUTPUT_DIR = path.join(__dirname, '../../dist/icons-only');

function writeTmpJson(content) {
    const tmpPath = path.join(fs.mkdtempSync(path.join(os.tmpdir(), 'icons-only-test-')), 'icons.json');
    fs.writeFileSync(tmpPath, JSON.stringify(content), 'utf8');
    return tmpPath;
}

// Copied verbatim from khipu-more-core's Icon enum
// (src/main/java/com/khipu/more/core/connections/adapter/in/web/LinkPages.java) at the time
// this export was built. If khipu-more-core's enum ever changes, this is the test that must
// catch the drift: either khipu-more-core copied the fix back here, or someone edited one side
// without the other - both are bugs this export exists to prevent (KTUF-559, see also MCPK-217
// for the 3 drift bugs found before this export existed).
const EXPECTED_FROM_KHIPU_MORE_CORE = {
    BANK: '<path d="M3 10l9-6 9 6M5 10v8M9.5 10v8M14.5 10v8M19 10v8M3 20h18"/>',
    CHECK: '<path d="M5 13l4 4L19 7"/>',
    CLOSE: '<path d="M6 6l12 12M18 6L6 18"/>',
    ALERT: '<path d="M12 6v8M12 18v.01"/>',
    INFO: '<path d="M12 11v6M12 7v.01"/>',
    INFO_CIRCLE: '<circle cx="12" cy="12" r="9"/><path d="M12 12v4M12 8v.01"/>',
    ALERT_CIRCLE: '<circle cx="12" cy="12" r="9"/><path d="M12 8v4M12 16v.01"/>',
    WARNING: '<path d="M12 4l9 16H3z"/><path d="M12 10v4M12 17v.01"/>',
    CLOCK: '<circle cx="12" cy="12" r="9"/><path d="M12 7v5l3 2"/>',
    LINK_OFF: '<path d="M10 14a4 4 0 005.7 0l2.5-2.5a4 4 0 00-5.7-5.7L11 7M14 10a4 4 0 00-5.7 0l-2.5 2.5a4 4 0 005.7 5.7L13 17M4 4l16 16"/>',
    PAUSE: '<path d="M9 6v12M15 6v12"/>',
    USER_OFF: '<circle cx="12" cy="8" r="3.5"/><path d="M5 20c0-3.5 3-6 7-6s7 2.5 7 6M8.5 5.5L15.5 10.5"/>',
    SHIELD: '<path d="M12 3l7 3v5c0 5-3 8-7 10-4-2-7-5-7-10V6z"/>',
    VERIFIED: '<path d="M12 2.5L14.02 4.47L16.75 3.77L17.52 6.48L20.23 7.25L19.53 9.98L21.5 12L19.53 14.02L20.23 16.75L17.52 17.52L16.75 20.23L14.02 19.53L12 21.5L9.98 19.53L7.25 20.23L6.48 17.52L3.77 16.75L4.47 14.02L2.5 12L4.47 9.98L3.77 7.25L6.48 6.48L7.25 3.77L9.98 4.47Z"/><path d="M8.2 12.6l2.2 2.2 5.5-5.5"/>',
    ACCOUNT: '<circle cx="12" cy="8" r="3.5"/><path d="M5 20c0-3.5 3-6 7-6s7 2.5 7 6"/>',
};

describe('loadIcons', () => {
    it('loads every icon from the real khipu-icons.json, skipping metadata keys', () => {
        const icons = loadIcons(SOURCE_JSON_PATH);
        expect(Object.keys(icons).sort()).toEqual(Object.keys(EXPECTED_FROM_KHIPU_MORE_CORE).sort());
        expect(icons).not.toHaveProperty('_comment');
    });

    it('matches khipu-more-core\'s Icon enum byte-for-byte, for every icon', () => {
        const icons = loadIcons(SOURCE_JSON_PATH);
        for (const [name, expectedMarkup] of Object.entries(EXPECTED_FROM_KHIPU_MORE_CORE)) {
            expect(icons[name]).toBe(expectedMarkup);
        }
    });

    it('rejects a non-string icon value', () => {
        const tmpPath = writeTmpJson({ GOOD: '<path d="M1 1"/>', BAD: 123 });
        expect(() => loadIcons(tmpPath)).toThrow(/must be a non-empty string/);
    });

    it('rejects an empty-string icon value', () => {
        const tmpPath = writeTmpJson({ GOOD: '<path d="M1 1"/>', EMPTY: '   ' });
        expect(() => loadIcons(tmpPath)).toThrow(/must be a non-empty string/);
    });

    it('throws when the file has no icon entries at all', () => {
        const tmpPath = writeTmpJson({ _comment: 'only metadata, no icons' });
        expect(() => loadIcons(tmpPath)).toThrow(/No icons found/);
    });
});

describe('assertSelfContainedIcon', () => {
    it('accepts a plain path/circle icon', () => {
        expect(() => assertSelfContainedIcon('OK', '<path d="M1 1L2 2"/>')).not.toThrow();
        expect(() => assertSelfContainedIcon('OK', '<circle cx="1" cy="1" r="1"/><path d="M1 1L2 2"/>')).not.toThrow();
    });

    it('rejects any tag other than path/circle', () => {
        expect(() => assertSelfContainedIcon('BAD', '<image href="x.png"/>')).toThrow(/not self-contained/);
        expect(() => assertSelfContainedIcon('BAD', '<script>alert(1)</script>')).toThrow(/not self-contained/);
        expect(() => assertSelfContainedIcon('BAD', '<rect width="1" height="1"/>')).toThrow(/not self-contained/);
    });

    it('rejects an embedded fill/stroke/style attribute', () => {
        expect(() => assertSelfContainedIcon('BAD', '<path d="M1 1" fill="red"/>')).toThrow(/not self-contained/);
        expect(() => assertSelfContainedIcon('BAD', '<path d="M1 1" style="color:red"/>')).toThrow(/not self-contained/);
    });

    it('rejects an external or executable reference', () => {
        expect(() => assertSelfContainedIcon('BAD', '<path d="url(https://evil.test/x)"/>')).toThrow(/not self-contained/);
        expect(() => assertSelfContainedIcon('BAD', '<path xlink:href="#other"/>')).toThrow(/not self-contained/);
    });

    it('rejects an inline event-handler attribute', () => {
        expect(() => assertSelfContainedIcon('BAD', '<path d="M1 1" onload="alert(1)"/>')).toThrow(/not self-contained/);
        expect(() => assertSelfContainedIcon('BAD', '<circle onclick="alert(1)" cx="1" cy="1" r="1"/>')).toThrow(/not self-contained/);
    });
});

describe('build', () => {
    it('removes a stale icon file left over from a previous build (dist/ cleanup fix)', () => {
        const staleFile = path.join(OUTPUT_DIR, 'svg', 'some-removed-icon.svg');
        fs.mkdirSync(path.dirname(staleFile), { recursive: true });
        fs.writeFileSync(staleFile, '<svg></svg>', 'utf8');
        expect(fs.existsSync(staleFile)).toBe(true);

        build();

        expect(fs.existsSync(staleFile)).toBe(false);
        // And a real, current icon is still there - the cleanup didn't just empty the dir.
        expect(fs.existsSync(path.join(OUTPUT_DIR, 'svg', 'check.svg'))).toBe(true);
    });
});

describe('wrapAsSvg', () => {
    it('wraps markup in the exact <svg> shell khipu-more-core\'s Icon.svg() produces', () => {
        const markup = '<path d="M1 1L2 2"/>';
        expect(wrapAsSvg(markup)).toBe(
            '<svg class="kds-icon" viewBox="0 0 24 24" aria-hidden="true" focusable="false">' +
            markup + '</svg>',
        );
    });
});
