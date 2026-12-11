#!/usr/bin/env node
/**
 * Khipu CSS-only Bundle Builder
 *
 * Builds a framework-free CSS bundle for consumers that cannot load the full
 * BeerCSS bundle (no Material Symbols webfont, no external @import): the raw
 * design tokens plus only the component rules explicitly marked as CSS-only
 * in khipu-components.css (wrapped in `/* css-only:start <Name> *\/` ...
 * `/* css-only:end <Name> *\/`). Unmarked rules (anything that still depends
 * on BeerCSS or the Material Symbols font) are left out on purpose.
 *
 * First consumer: khipu-more-core's public bank-linking pages, which are
 * capability URLs and must stay fully self-contained (no external resource
 * can see the token in the page's own URL via the Referer header).
 *
 * Usage:
 *   node src/beercss/scripts/build-css-only.js
 *   npm run css-only:build
 */

const fs = require('fs');
const path = require('path');
const postcss = require('postcss');
const cssnano = require('cssnano');

const ROOT_DIR = path.join(__dirname, '../../..');
const CUSTOMIZATIONS_DIR = path.join(__dirname, '../customizations');
const OUTPUT_DIR = path.join(ROOT_DIR, 'dist/css-only');

const TOKENS_CSS_PATH = path.join(ROOT_DIR, 'src/tokens/css-variables.css');
const KHIPU_TOKENS_PATH = path.join(CUSTOMIZATIONS_DIR, 'khipu-tokens.css');
const KHIPU_COMPONENTS_PATH = path.join(CUSTOMIZATIONS_DIR, 'khipu-components.css');

const MARKER_PATTERN = /\/\*\s*css-only:start\s+([\w-]+)\s*\*\/([\s\S]*?)\/\*\s*css-only:end\s+\1\s*\*\//g;
const START_MARKER_PATTERN = /\/\*\s*css-only:start\s+[\w-]+\s*\*\//g;
const END_MARKER_PATTERN = /\/\*\s*css-only:end\s+[\w-]+\s*\*\//g;

function ensureDir(dir) {
    if (!fs.existsSync(dir)) {
        fs.mkdirSync(dir, { recursive: true });
    }
}

function readFile(filePath) {
    try {
        return fs.readFileSync(filePath, 'utf8');
    } catch (error) {
        console.error(`❌ Error reading ${filePath}:`, error.message);
        process.exit(1);
    }
}

function writeFile(filePath, content) {
    try {
        fs.writeFileSync(filePath, content, 'utf8');
        console.log(`✅ Written: ${path.basename(filePath)}`);
    } catch (error) {
        console.error(`❌ Error writing ${filePath}:`, error.message);
        process.exit(1);
    }
}

/**
 * Pull every `css-only:start NAME ... css-only:end NAME` block out of
 * khipu-components.css, in the order they appear in the file. A start/end
 * pair with mismatched names (a typo) drops its block silently from
 * MARKER_PATTERN's match count alone, so the raw start/end counts are
 * compared against it too.
 */
function extractMarkedBlocks(componentsCSS) {
    const blocks = [];
    for (const match of componentsCSS.matchAll(MARKER_PATTERN)) {
        blocks.push({ name: match[1], css: match[2].trim() });
    }

    const startCount = [...componentsCSS.matchAll(START_MARKER_PATTERN)].length;
    const endCount = [...componentsCSS.matchAll(END_MARKER_PATTERN)].length;
    if (startCount !== endCount || startCount !== blocks.length) {
        throw new Error(
            `Unbalanced css-only markers: ${startCount} start, ${endCount} end, ${blocks.length} matched pair(s)`,
        );
    }

    if (blocks.length === 0) {
        throw new Error('No css-only:start/end markers found in khipu-components.css');
    }
    return blocks;
}

/**
 * Strip only the two @import forms this bundle knows how to handle safely: the external
 * Google Fonts import in css-variables.css (css-only never loads a font - its rules read
 * the variables directly) and khipu-tokens.css's local self-reference to css-variables.css
 * (redundant here, since build() concatenates both files directly). Anything else throws
 * instead of silently vanishing before assertSelfContained ever sees it.
 */
function stripKnownImports(css, label) {
    return css.replace(/@import\s+url\(\s*['"]?([^'")]+)['"]?\s*\)\s*;?\s*/gi, (full, target) => {
        const isExternal = /^(https?:)?\/\//i.test(target);
        const isGoogleFonts = /fonts\.googleapis\.com/i.test(target);
        const isLocalSelfReference = !isExternal && /css-variables\.css$/i.test(target);
        if ((isExternal && isGoogleFonts) || isLocalSelfReference) {
            return '';
        }
        throw new Error(`Unexpected @import in ${label}: ${full.trim()}`);
    });
}

/**
 * Fail loudly if the result still drags in something external: that defeats
 * the entire point of this bundle (self-contained, no Referer leak).
 */
function assertSelfContained(css) {
    const offenders = [];
    if (/@import/i.test(css)) offenders.push('@import');
    if (/@font-face/i.test(css)) offenders.push('@font-face');
    for (const match of css.matchAll(/url\(\s*['"]?([^'")]+)['"]?\s*\)/gi)) {
        if (/^(https?:)?\/\//i.test(match[1])) offenders.push(`url(${match[1]})`);
    }
    if (offenders.length > 0) {
        throw new Error(`css-only bundle is not self-contained: ${offenders.join(', ')}`);
    }
}

async function build() {
    console.log('🎨 Khipu CSS-only Bundle Builder\n');
    console.log('==================================');

    ensureDir(OUTPUT_DIR);

    if (!fs.existsSync(TOKENS_CSS_PATH)) {
        console.error(`❌ ${path.relative(ROOT_DIR, TOKENS_CSS_PATH)} not found. Run: npm run tokens:web`);
        process.exit(1);
    }

    let tokensCSS, khipuTokens;
    try {
        tokensCSS = stripKnownImports(readFile(TOKENS_CSS_PATH), 'css-variables.css');
        khipuTokens = stripKnownImports(readFile(KHIPU_TOKENS_PATH), 'khipu-tokens.css');
    } catch (error) {
        console.error(`❌ ${error.message}`);
        process.exit(1);
    }
    const khipuComponents = readFile(KHIPU_COMPONENTS_PATH);

    let blocks;
    try {
        blocks = extractMarkedBlocks(khipuComponents);
    } catch (error) {
        console.error(`❌ ${error.message}`);
        process.exit(1);
    }
    console.log(`\n📦 Extracted ${blocks.length} CSS-only block(s): ${blocks.map((b) => b.name).join(', ')}`);

    const combinedCSS = `/* Khipu CSS-only Bundle - no BeerCSS, no external font, fully self-contained */\n\n` +
        `/* Design tokens (auto-generated from src/tokens/index.ts) */\n${tokensCSS}\n\n` +
        `/* Khipu token aliases */\n${khipuTokens}\n\n` +
        blocks.map((b) => `/* ${b.name} */\n${b.css}\n`).join('\n');

    try {
        assertSelfContained(combinedCSS);
    } catch (error) {
        console.error(`❌ ${error.message}`);
        process.exit(1);
    }

    const cssPath = path.join(OUTPUT_DIR, 'khipu-css-only.css');
    writeFile(cssPath, combinedCSS);

    console.log('\n🔧 Minifying CSS...');
    const minifiedResult = await postcss([cssnano({
        preset: ['default', { discardComments: { removeAll: true } }],
    })]).process(combinedCSS, { from: undefined });

    try {
        assertSelfContained(minifiedResult.css);
    } catch (error) {
        console.error(`❌ ${error.message}`);
        process.exit(1);
    }
    const minCSSPath = path.join(OUTPUT_DIR, 'khipu-css-only.min.css');
    writeFile(minCSSPath, minifiedResult.css);

    console.log(`   Original size: ${(combinedCSS.length / 1024).toFixed(2)} KB`);
    console.log(`   Minified size: ${(minifiedResult.css.length / 1024).toFixed(2)} KB`);

    const packageJson = JSON.parse(fs.readFileSync(path.join(ROOT_DIR, 'package.json'), 'utf8'));
    writeFile(path.join(OUTPUT_DIR, 'metadata.json'), JSON.stringify({
        name: '@khipu/design-system/css-only',
        version: packageJson.version,
        description: 'Khipu tokens + CSS-only component patterns, no BeerCSS, no external font',
        buildDate: new Date().toISOString(),
        blocks: blocks.map((b) => b.name),
        files: { css: 'khipu-css-only.css', cssMin: 'khipu-css-only.min.css' },
    }, null, 2));

    console.log('\n✅ Build complete!\n');
    console.log('📦 Output directory:', OUTPUT_DIR);
}

if (require.main === module) {
    build();
}

module.exports = { build, extractMarkedBlocks, assertSelfContained, stripKnownImports };
