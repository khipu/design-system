#!/usr/bin/env node
/**
 * Khipu Icons-only Bundle Builder
 *
 * Builds the canonical, self-contained stroke icon set for consumers that
 * cannot load the Material Symbols webfont (no external @import, no network
 * request): a hand-drawn SVG per icon, sourced from khipu-icons.json, the
 * single source of truth for this set (KTUF-559).
 *
 * First consumer: khipu-more-core's public bank-linking pages (capability
 * URLs, CSP default-src 'none') - today it hand-maintains its own copy in
 * the Icon enum of LinkPages.java. That copy must match this file exactly;
 * any drift between them is a bug (see MCPK-217 for 3 such bugs found and
 * fixed before this export existed).
 *
 * Usage:
 *   node src/icons-only/build-icons-only.js
 *   npm run icons-only:build
 */

const fs = require('fs');
const path = require('path');

const ROOT_DIR = path.join(__dirname, '../..');
const SOURCE_JSON_PATH = path.join(__dirname, 'khipu-icons.json');
const OUTPUT_DIR = path.join(ROOT_DIR, 'dist/icons-only');
const SVG_OUTPUT_DIR = path.join(OUTPUT_DIR, 'svg');

const META_KEYS = new Set(['_comment']);

function ensureDir(dir) {
    if (!fs.existsSync(dir)) {
        fs.mkdirSync(dir, { recursive: true });
    }
}

function writeFile(filePath, content) {
    fs.writeFileSync(filePath, content, 'utf8');
    console.log(`✅ Written: ${path.relative(ROOT_DIR, filePath)}`);
}

/**
 * Read khipu-icons.json and split it into the actual icon entries (name ->
 * inner SVG markup) vs. metadata keys (currently just _comment).
 */
function loadIcons(jsonPath) {
    const raw = JSON.parse(fs.readFileSync(jsonPath, 'utf8'));
    const icons = {};
    for (const [name, value] of Object.entries(raw)) {
        if (META_KEYS.has(name)) continue;
        if (typeof value !== 'string' || value.trim() === '') {
            throw new Error(`Icon "${name}" must be a non-empty string of SVG markup`);
        }
        icons[name] = value;
    }
    if (Object.keys(icons).length === 0) {
        throw new Error(`No icons found in ${jsonPath}`);
    }
    return icons;
}

/**
 * Each icon must be only <path>/<circle> primitives - the shapes a stroke-only
 * icon needs - with no way to pull in anything external or execute anything.
 * Everything here styles via the consumer's own CSS (fill:none,
 * stroke:currentColor): no fill/stroke/style attribute, no embedded color.
 */
function assertSelfContainedIcon(name, markup) {
    const offenders = [];
    if (/<(?!\/?(path|circle)\b)[a-z]/i.test(markup)) offenders.push('a tag other than <path>/<circle>');
    if (/\b(fill|stroke|style)\s*=/i.test(markup)) offenders.push('an embedded fill/stroke/style attribute');
    if (/url\(|xlink:href|<image|<script|@import/i.test(markup)) offenders.push('an external or executable reference');
    if (/\bon\w+\s*=/i.test(markup)) offenders.push('an inline event-handler attribute');
    if (offenders.length > 0) {
        throw new Error(`Icon "${name}" is not self-contained: ${offenders.join(', ')}`);
    }
}

function wrapAsSvg(markup) {
    return `<svg class="kds-icon" viewBox="0 0 24 24" aria-hidden="true" focusable="false">${markup}</svg>`;
}

function build() {
    console.log('🖊️  Khipu Icons-only Bundle Builder\n');
    console.log('====================================');

    // Clear stale output first: an icon renamed or removed from khipu-icons.json must not
    // leave its old .svg behind - package.json ships the whole dist/ tree verbatim.
    fs.rmSync(OUTPUT_DIR, { recursive: true, force: true });
    ensureDir(OUTPUT_DIR);
    ensureDir(SVG_OUTPUT_DIR);

    let icons;
    try {
        icons = loadIcons(SOURCE_JSON_PATH);
        for (const [name, markup] of Object.entries(icons)) {
            assertSelfContainedIcon(name, markup);
        }
    } catch (error) {
        console.error(`❌ ${error.message}`);
        process.exit(1);
    }

    const names = Object.keys(icons);
    console.log(`\n📦 Validated ${names.length} icon(s): ${names.join(', ')}`);

    writeFile(path.join(OUTPUT_DIR, 'khipu-icons.json'), JSON.stringify(icons, null, 2) + '\n');

    for (const [name, markup] of Object.entries(icons)) {
        const fileName = `${name.toLowerCase().replace(/_/g, '-')}.svg`;
        writeFile(path.join(SVG_OUTPUT_DIR, fileName), wrapAsSvg(markup) + '\n');
    }

    const packageJson = JSON.parse(fs.readFileSync(path.join(ROOT_DIR, 'package.json'), 'utf8'));
    writeFile(path.join(OUTPUT_DIR, 'metadata.json'), JSON.stringify({
        name: '@khipu/design-system/icons-only',
        version: packageJson.version,
        description: 'Khipu self-contained stroke icon set, no Material Symbols webfont',
        buildDate: new Date().toISOString(),
        icons: names,
        files: {
            json: 'khipu-icons.json',
            svgDir: 'svg/',
        },
    }, null, 2));

    console.log('\n✅ Build complete!\n');
    console.log('📦 Output directory:', OUTPUT_DIR);
}

if (require.main === module) {
    build();
}

module.exports = { build, loadIcons, assertSelfContainedIcon, wrapAsSvg };
