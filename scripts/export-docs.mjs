#!/usr/bin/env node
// md 산출물을 회사 양식(xlsx · docx)으로 내보낸다.
//   사용: node scripts/export-docs.mjs                     대응표의 문서를 모두 내보낸다
//         node scripts/export-docs.mjs --src <폴더>        <폴더>에 같은 파일 이름이 있으면 그 파일을 대신 쓴다
//                                                         (예: --src docs/templates/양식/샘플 — 내보내기 시험용)
//   대응표: docs/templates/양식/export-map.json + export-map-*.json(다른 교시 키트가 더한 것) — 모두 합친다
//   xlsx — 양식 파일을 열어 5행 머리글과 이름이 같은 열에 md 표 값을 채운다(exceljs)
//   docx — pandoc 이 md 를 변환하고, 글꼴 · 머리말은 양식 docx(--reference-doc)를 따른다.
//          md 의 이미지 링크는 md 파일이 있는 폴더 · 저장소 루트 기준으로 찾아 docx 에 넣는다
//   대응표 항목에 "선택": true 가 있으면 원본 md 가 없을 때 실패가 아니라 「건너뜀」으로 센다
import fs from 'node:fs';
import path from 'node:path';
import { spawnSync } from 'node:child_process';
import ExcelJS from 'exceljs';

const ROOT = process.cwd();
const FORM_DIR = path.join(ROOT, 'docs/templates/양식');
const TPL_DIR = path.join(ROOT, 'docs/templates');
const argi = process.argv.indexOf('--src');
const SRC = argi > 0 && process.argv[argi + 1] ? path.resolve(ROOT, process.argv[argi + 1]) : null;

// ── 대응표 합치기 — export-map.json 먼저, 그다음 export-map-*.json 이름순 ──
const mapFiles = fs.readdirSync(FORM_DIR).filter((f) => /^export-map(-.+)?\.json$/.test(f))
  .sort((a, b) => (a === 'export-map.json' ? -1 : b === 'export-map.json' ? 1 : a.localeCompare(b)));
const map = { '출력 폴더': 'docs/export', xlsx: [], docx: [] };
for (const f of mapFiles) {
  const m = JSON.parse(fs.readFileSync(path.join(FORM_DIR, f), 'utf8'));
  if (f === 'export-map.json' && m['출력 폴더']) map['출력 폴더'] = m['출력 폴더'];
  for (const x of m.xlsx ?? []) map.xlsx.push(x);
  const form = m.docx?.['서식'] ?? null;
  for (const d of m.docx?.['문서'] ?? []) {
    const e = typeof d === 'string' ? { '문서': d } : { ...d };
    map.docx.push({ ...e, '서식': e['서식'] ?? form });
  }
}
const BASE_FORM = map.docx.find((d) => d['서식'])?.['서식'] ?? '설계서-서식.docx';
const OUT = path.join(ROOT, map['출력 폴더']);
fs.mkdirSync(OUT, { recursive: true });
console.log(`대응표: ${mapFiles.join(' · ')}` + (SRC ? ` · 원본 대신: ${path.relative(ROOT, SRC)}` : ''));

let problems = 0;
let skipped = 0;
let made = 0;

/** 대응표의 「문서」 경로 → 실제로 읽을 파일(--src 에 같은 이름이 있으면 그것) */
function source(rel) {
  if (SRC) {
    const alt = path.join(SRC, path.basename(rel));
    if (fs.existsSync(alt)) return alt;
  }
  return path.join(ROOT, rel);
}

/** 원본이 없을 때 — 「선택」이면 건너뜀, 아니면 문제 */
const seen = new Set();
function missing(rel, optional) {
  if (seen.has(rel)) return;   // 시트 여러 개가 같은 md 를 가리켜도 한 번만 센다
  seen.add(rel);
  if (optional) { console.log(`  - 건너뜀(아직 없음): ${rel}`); skipped++; }
  else { console.log(`  ! 없음: ${rel}`); problems++; }
}

/** 앞머리(--- … ---) 읽기 */
function frontMatter(text) {
  const m = text.match(/^---\r?\n([\s\S]*?)\r?\n---/);
  const meta = {};
  if (!m) return meta;
  for (const line of m[1].split(/\r?\n/)) {
    const i = line.indexOf(':');
    if (i < 0) continue;
    meta[line.slice(0, i).trim()] = line.slice(i + 1).replace(/\s+#.*$/, '').trim();
  }
  return meta;
}

const clean = (s) =>
  s.replace(/<br\s*\/?>/gi, '\n').replace(/`([^`]*)`/g, '$1').replace(/\*\*([^*]*)\*\*/g, '$1').trim();

/** 절(## · ###)마다 표를 나눈다 — [{ heading, tables: [{ header, rows }] }] */
function sections(text) {
  const body = text.replace(/^---\r?\n[\s\S]*?\r?\n---\r?\n/, '').replace(/<!--[\s\S]*?-->/g, '');
  const out = [{ heading: '', tables: [] }];
  let table = null;
  let inFence = false;
  for (const line of body.split(/\r?\n/)) {
    if (line.startsWith('```')) inFence = !inFence;
    if (inFence) continue;
    const h = line.match(/^#{2,3}\s+(.*)$/);
    if (h) { out.push({ heading: h[1].trim(), tables: [] }); table = null; continue; }
    if (/^\s*\|/.test(line)) {
      const cells = line.trim().replace(/^\||\|$/g, '').split('|').map(clean);
      if (cells.every((c) => /^:?-{3,}:?$/.test(c))) continue;
      if (!table) { table = { header: cells, rows: [] }; out[out.length - 1].tables.push(table); }
      else table.rows.push(cells);
    } else if (line.trim() !== '') table = null;
  }
  return out;
}

/** 양식 예시 줄 — docs/templates/<같은 이름>.md 의 표 행과 똑같은 행은 옮기지 않는다 */
const exampleCache = new Map();
function exampleRows(rel) {
  const tpl = path.join(TPL_DIR, path.basename(rel));
  if (exampleCache.has(tpl)) return exampleCache.get(tpl);
  let set = null;
  if (fs.existsSync(tpl)) {
    set = new Set();
    for (const s of sections(fs.readFileSync(tpl, 'utf8'))) for (const t of s.tables) for (const r of t.rows) set.add(r.join('|'));
  }
  exampleCache.set(tpl, set);
  return set;
}
function isExample(rel, r) {
  const set = exampleRows(rel);
  if (set) return r.every((c) => c === '') || set.has(r.join('|'));
  // 양식 md 가 없으면 예전 규칙 — 빈 칸 · XX-001 · 「·」 선택지만 있는 줄
  return r.every((c) => c === '' || /^[A-Z]+(-[A-Z])?-0*1$/.test(c) || c.includes('·'));
}

/** 대응표 한 줄 → 옮길 행 [{열이름: 값}] · 원본이 없으면 null */
function rowsFor(spec) {
  const file = source(spec['문서']);
  if (!fs.existsSync(file)) { missing(spec['문서'], spec['선택']); return null; }
  const text = fs.readFileSync(file, 'utf8');
  const secs = sections(text);
  const pick = spec['절'] === '*' ? secs.filter((s) => !s.heading.includes('미결'))
    : spec['절'].endsWith('-') ? secs.filter((s) => s.heading.startsWith(spec['절']))
    : secs.filter((s) => s.heading.replace(/^\d+\.\s*/, '') === spec['절']);
  const rows = [];
  for (const s of pick) {
    const tables = spec['절ID열'] ? s.tables.slice(0, 1) : s.tables;
    for (const t of tables) {
      for (const r of t.rows) {
        if (isExample(spec['문서'], r)) continue;
        const obj = Object.fromEntries(t.header.map((h, i) => [h, r[i] ?? '']));
        if (spec['절ID열']) obj[spec['절ID열']] = s.heading.split(/\s+/)[0];
        rows.push(obj);
      }
    }
  }
  return { meta: frontMatter(text), rows, from: path.relative(ROOT, file) };
}

async function exportXlsx(item) {
  const wb = new ExcelJS.Workbook();
  await wb.xlsx.readFile(path.join(FORM_DIR, item['양식']));
  let filled = 0;
  for (const spec of item['시트']) {
    const optional = spec['선택'] ?? item['선택'];
    const ws = wb.getWorksheet(spec['시트']);
    if (!ws) { console.log(`  ! 양식에 시트 없음: ${spec['시트']}`); problems++; continue; }
    const got = rowsFor({ ...spec, '선택': optional });
    if (!got) continue;
    const { meta, rows, from } = got;
    filled++;
    // 2 ~ 3행 문서 정보 {문서ID} 등 바꾸기
    for (const r of [2, 3]) ws.getRow(r).eachCell((c) => {
      if (typeof c.value === 'string') c.value = c.value.replace(/\{([^}]+)\}/g, (_, k) => meta[k] ?? '');
    });
    const head = {};
    ws.getRow(5).eachCell((c, col) => { head[String(c.value).trim()] = col; });
    const styleRow = ws.getRow(6);
    rows.forEach((obj, i) => {
      const row = ws.getRow(6 + i);
      for (const [name, col] of Object.entries(head)) {
        const cell = row.getCell(col);
        cell.style = { ...styleRow.getCell(col).style };
        cell.value = obj[name] ?? '';
      }
      row.commit();
    });
    const miss = rows.length ? Object.keys(head).filter((h) => !(h in rows[0])) : [];
    const note = SRC && !from.startsWith(spec['문서']) ? ` ← ${from}` : '';
    console.log(`  ${item['양식']} › ${spec['시트']}: ${rows.length}행${note}` + (miss.length ? ` (md 에 없는 열: ${miss.join(', ')})` : ''));
    if (!rows.length) {
      if (optional) console.log('    (빈 시트 — md 표에 내용 행이 없다)');
      else problems++;
    }
  }
  if (!filled) return;   // 시트를 하나도 채우지 못했으면 파일을 만들지 않는다
  const out = path.join(OUT, item['양식']);
  await wb.xlsx.writeFile(out);
  made++;
  console.log(`  → ${path.relative(ROOT, out)}`);
}

function exportDocx(entry) {
  const rel = entry['문서'];
  const src = source(rel);
  if (!fs.existsSync(src)) { missing(rel, entry['선택']); return; }
  const meta = frontMatter(fs.readFileSync(src, 'utf8'));
  const out = path.join(OUT, path.basename(rel, '.md') + '.docx');
  const r = spawnSync('pandoc', [
    src, '-f', 'markdown', '-o', out,
    '--reference-doc', path.join(FORM_DIR, entry['서식'] ?? BASE_FORM),
    // 이미지 링크: md 파일 폴더 기준(../diagrams/out/x.png) → 저장소 루트 기준(docs/diagrams/out/x.png) 순서로 찾는다
    '--resource-path', [path.dirname(src), ROOT].join(path.delimiter),
    '-M', `title=${meta['문서명'] ?? path.basename(rel, '.md')}`,
    '-M', `subtitle=${[meta['문서ID'], meta['방법론'], `v${meta['버전'] ?? ''}`].filter(Boolean).join(' · ')}`,
    '-M', `date=${meta['작성일'] ?? ''}`,
  ], { encoding: 'utf8' });
  if (r.error) { console.log('  ! pandoc 이 없다 — https://pandoc.org/installing.html (Windows: winget install JohnMacFarlane.Pandoc)'); problems++; return; }
  if (r.status !== 0) { console.log(`  ! ${rel}: ${r.stderr.trim()}`); problems++; return; }
  if (r.stderr.trim()) console.log(`    pandoc: ${r.stderr.trim().split('\n')[0]}`);   // 이미지를 못 찾으면 여기 보인다
  made++;
  const note = SRC && path.dirname(src) === SRC ? ` ← ${path.relative(ROOT, src)}` : '';
  console.log(`  → ${path.relative(ROOT, out)}${note}`);
}

console.log('xlsx (양식 채우기 · exceljs)');
for (const item of map.xlsx) await exportXlsx(item);
console.log('docx (pandoc · 서식 양식)');
for (const d of map.docx) exportDocx(d);
const sum = `만든 파일 ${made}개 · 건너뜀 ${skipped}개`;
console.log(problems ? `${sum} · 확인할 것 ${problems}건` : `${sum} — 문제 없음`);
process.exit(problems ? 1 : 0);
