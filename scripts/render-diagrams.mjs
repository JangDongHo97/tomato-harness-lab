#!/usr/bin/env node
// Mermaid 원본 → 그림 — docs/diagrams/*.mmd 를 docs/diagrams/out/<같은 이름>.svg · .png 로 그린다.
//   사용: node scripts/render-diagrams.mjs              (docs/diagrams/ 의 .mmd 중 원본이 그림보다 새것만)
//         node scripts/render-diagrams.mjs --all        (전부 다시)
//         node scripts/render-diagrams.mjs a.mmd b.mmd  (지정한 파일만 — 늘 다시)
//   결과: 파일마다 「✓ 이름 → out/이름.svg · .png」 또는 「✗ 이름 — 오류 첫 줄」. 하나라도 실패하면 exit 1.
//
// 변환은 mermaid-cli(@mermaid-js/mermaid-cli · devDependency)가 하고, 브라우저는 PC 에 설치된 Chrome 을 쓴다
// (설치할 때 PUPPETEER_SKIP_DOWNLOAD=1 로 Chromium 내려받기를 건너뛰었다).
// Chrome 찾는 순서: 환경변수 CHROME_PATH → macOS · Windows · Linux 기본 위치(Chrome → Edge).
// 같은 원본이면 같은 모양의 그림이 나온다 — AI 가 그림을 그리지 않는다. 다시 그리면 파일 바이트(SVG 내부 id 등)는
// 달라질 수 있어, 원본이 바뀌지 않은 그림은 건너뛴다(Git 변경을 줄인다).
import fs from 'node:fs';
import path from 'node:path';
import { createRequire } from 'node:module';
import { pathToFileURL } from 'node:url';

const ROOT = process.cwd();
const SRC = path.join(ROOT, 'docs', 'diagrams');
const OUT = path.join(SRC, 'out');

// 1) 브라우저 — 설치된 Chrome(없으면 Edge)
const env = process.env;
const candidates = [
  env.CHROME_PATH,
  // macOS
  '/Applications/Google Chrome.app/Contents/MacOS/Google Chrome',
  '/Applications/Microsoft Edge.app/Contents/MacOS/Microsoft Edge',
  // Windows
  env.PROGRAMFILES && path.join(env.PROGRAMFILES, 'Google', 'Chrome', 'Application', 'chrome.exe'),
  env['PROGRAMFILES(X86)'] && path.join(env['PROGRAMFILES(X86)'], 'Google', 'Chrome', 'Application', 'chrome.exe'),
  env.LOCALAPPDATA && path.join(env.LOCALAPPDATA, 'Google', 'Chrome', 'Application', 'chrome.exe'),
  env['PROGRAMFILES(X86)'] && path.join(env['PROGRAMFILES(X86)'], 'Microsoft', 'Edge', 'Application', 'msedge.exe'),
  env.PROGRAMFILES && path.join(env.PROGRAMFILES, 'Microsoft', 'Edge', 'Application', 'msedge.exe'),
  // Linux
  '/usr/bin/google-chrome', '/usr/bin/chromium', '/usr/bin/chromium-browser',
].filter(Boolean);
if (env.CHROME_PATH && !fs.existsSync(env.CHROME_PATH)) {
  console.error(`✗ CHROME_PATH 에 파일이 없다: ${env.CHROME_PATH}`);
  process.exit(1);
}
const chrome = candidates.find((p) => fs.existsSync(p));
if (!chrome) {
  console.error('✗ Chrome 을 찾지 못했다. 설치하거나 경로를 알려 준다 — 예: CHROME_PATH="C:\\…\\chrome.exe" node scripts/render-diagrams.mjs');
  process.exit(1);
}

// 2) mermaid-cli — 저장소 devDependency
const require = createRequire(path.join(ROOT, 'package.json'));
let mmdc, puppeteer;
try {
  const entry = require.resolve('@mermaid-js/mermaid-cli');   // …/mermaid-cli/src/index.js
  mmdc = await import(pathToFileURL(entry).href);
  puppeteer = (await import(pathToFileURL(createRequire(entry).resolve('puppeteer')).href)).default;
} catch {
  console.error('✗ mermaid-cli 가 없다 — npm install 을 한 번 실행한다(키트가 package.json 에 넣어 둠)');
  process.exit(1);
}

// 3) 그릴 파일
const ALL = process.argv.includes('--all');
const args = process.argv.slice(2).filter((a) => a.endsWith('.mmd'));
const found = args.length
  ? args.map((a) => path.resolve(a))
  : (fs.existsSync(SRC) ? fs.readdirSync(SRC).filter((f) => f.endsWith('.mmd')).sort().map((f) => path.join(SRC, f)) : []);
if (!found.length) {
  console.log('그릴 .mmd 가 없다 — docs/diagrams/ 에 원본을 넣는다(양식: docs/templates/diagrams/)');
  process.exit(0);
}
fs.mkdirSync(OUT, { recursive: true });
const mtime = (f) => (fs.existsSync(f) ? fs.statSync(f).mtimeMs : 0);
const fresh = (file) => {
  const name = path.basename(file, '.mmd');
  const outs = ['svg', 'png'].map((e) => mtime(path.join(OUT, `${name}.${e}`)));
  return Math.min(...outs) >= mtime(file);
};
const files = found.filter((f) => ALL || args.length || !fresh(f));
const skipped = found.length - files.length;
if (!files.length) {
  console.log(`바뀐 원본이 없다 — ${found.length}개 모두 그림이 최신(다시 그리려면 --all)`);
  process.exit(0);
}

const mermaidConfig = {
  theme: 'default',
  fontFamily: "'Malgun Gothic', 'Apple SD Gothic Neo', 'Noto Sans KR', sans-serif",
  flowchart: { htmlLabels: true },
  sequence: { mirrorActors: false },   // 생명선 이름을 위에만 — 그림 높이를 줄인다
};
let browser;
try {
  browser = await puppeteer.launch({ executablePath: chrome, headless: true, timeout: 90_000, args: ['--no-sandbox'] });
} catch (e) {
  console.error(`✗ Chrome 을 띄우지 못했다 (${chrome})\n  ${String(e?.message ?? e).split('\n')[0]}`);
  console.error('  → 다른 Chrome 경로로 다시: CHROME_PATH="…" node scripts/render-diagrams.mjs');
  process.exit(1);
}
let failed = 0;
try {
  for (const file of files) {
    const name = path.basename(file, '.mmd');
    try {
      for (const ext of ['svg', 'png']) {
        await mmdc.run(file, path.join(OUT, `${name}.${ext}`), {
          browser,
          quiet: true,
          parseMMDOptions: {
            backgroundColor: 'white',
            mermaidConfig,
            viewport: { width: 1200, height: 800, deviceScaleFactor: 2 },
          },
        });
      }
      console.log(`✓ ${name}.mmd → out/${name}.svg · out/${name}.png`);
    } catch (e) {
      failed++;
      const lines = String(e?.message ?? e).split('\n').filter((l) => l.trim()).slice(0, 4);
      console.log(`✗ ${name}.mmd — ${lines.join('\n    ')}`);
    }
  }
} finally {
  await browser.close();
}
const sk = skipped ? ` · 바뀌지 않아 건너뜀 ${skipped}개` : '';
console.log(failed ? `끝 — ${files.length}개 중 ${failed}개 실패${sk}` : `끝 — ${files.length}개 그림${sk} · 문서에는 docs/diagrams/out/<이름>.png 링크`);
process.exit(failed ? 1 : 0);
