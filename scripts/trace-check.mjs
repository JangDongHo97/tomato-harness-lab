#!/usr/bin/env node
// 산출물 ID 추적 검사 — 요구사항 → 기능 → 시퀀스 · 인터페이스 · UI → 테이블 · 테스트 계획
//   사용: node scripts/trace-check.mjs          (문제가 있으면 목록을 찍고 exit 1)
//         node scripts/trace-check.mjs --hook   (Stop 훅용 — docs/analysis · docs/design 이 바뀌었을 때만 검사,
//                                               문제가 있으면 stderr 에 찍고 exit 2 → Claude 가 이어서 고친다)
// 있는 문서만 검사한다. 설계 문서가 아직 없으면 분석 단계 규칙만 본다.
import fs from 'node:fs';
import path from 'node:path';
import { execSync } from 'node:child_process';

const HOOK = process.argv.includes('--hook');
const ROOT = process.cwd();
const DOCS = {
  req: 'docs/analysis/요구사항정의서.md',
  plan: 'docs/analysis/총괄테스트계획서.md',
  fn: 'docs/design/기능정의서.md',
  sq: 'docs/design/시퀀스설계서.md',
  if: 'docs/design/인터페이스정의서.md',
  ui: 'docs/design/UI설계서.md',
  tbl: 'docs/design/테이블목록.md',
  tbd: 'docs/design/테이블정의서.md',
};
const ID = /\b(REQ-[FN]-\d{3}|FN-\d{3}|SQ-\d{3}|IF-\d{3}|UI-\d{3}|TB-\d{3})\b/g;

if (HOOK) {
  // 이번 응답이 이미 이 훅 때문에 이어진 것이면 다시 막지 않는다(무한 반복 방지)
  try {
    const input = JSON.parse(fs.readFileSync(0, 'utf8') || '{}');
    if (input.stop_hook_active) process.exit(0);
  } catch { /* 입력이 없으면 그대로 검사 */ }
  let changed = '';
  try { changed = execSync('git status --porcelain -- docs/analysis docs/design', { encoding: 'utf8' }); } catch { process.exit(0); }
  if (!changed.trim()) process.exit(0);
}

const read = (k) => {
  const f = path.join(ROOT, DOCS[k]);
  return fs.existsSync(f) ? fs.readFileSync(f, 'utf8').replace(/<!--[\s\S]*?-->/g, '') : null;
};
const text = Object.fromEntries(Object.keys(DOCS).map((k) => [k, read(k)]));

/** 표 첫 칸 · 절 제목 맨 앞에 나온 ID = 그 문서가 정의한 ID */
function defined(src) {
  const ids = new Set();
  if (!src) return ids;
  for (const line of src.split('\n')) {
    const cell = line.match(/^\s*\|\s*([A-Z]+(?:-[FN])?-\d{3})\s*\|/);
    const head = line.match(/^#{2,3}\s+([A-Z]+(?:-[FN])?-\d{3})\b/);
    const id = cell?.[1] ?? head?.[1];
    if (id) ids.add(id);
  }
  return ids;
}
const refs = (src) => new Set(src ? src.match(ID) ?? [] : []);

const def = {
  REQ: defined(text.req), FN: defined(text.fn), SQ: defined(text.sq),
  IF: defined(text.if), UI: defined(text.ui), TB: defined(text.tbl),
};
const all = new Set(Object.values(def).flatMap((s) => [...s]));
const problems = [];

// 1) 없는 ID 를 가리키는 곳
for (const [k, src] of Object.entries(text)) {
  if (!src) continue;
  for (const id of refs(src)) {
    const kind = id.startsWith('REQ') ? 'REQ' : id.slice(0, 2);
    const owner = { REQ: 'req', FN: 'fn', SQ: 'sq', IF: 'if', UI: 'ui', TB: 'tbl' }[kind];
    if (text[owner] && !all.has(id)) problems.push(`${DOCS[k]}: ${id} 를 가리키지만 ${DOCS[owner]} 에 없다`);
  }
}
// 2) 요구사항마다 테스트 계획
if (text.req && text.plan) {
  const r = refs(text.plan);
  for (const id of def.REQ) if (!r.has(id)) problems.push(`${id}: 총괄테스트계획서에 없다`);
}
// 3) 기능 요구사항마다 기능
if (text.req && text.fn) {
  const r = refs(text.fn);
  for (const id of def.REQ) if (id.startsWith('REQ-F') && !r.has(id)) problems.push(`${id}: 기능정의서의 어느 기능도 이 요구사항을 가리키지 않는다`);
}
// 4) 기능마다 시퀀스 · 인터페이스 · UI 중 하나
if (text.fn && (text.sq || text.if || text.ui)) {
  const r = new Set([...refs(text.sq), ...refs(text.if), ...refs(text.ui)]);
  for (const id of def.FN) if (!r.has(id)) problems.push(`${id}: 시퀀스 · 인터페이스 · UI 설계서 어디에도 없다`);
}
// 5) 테이블 목록 ↔ 테이블 정의서
if (text.tbl && text.tbd) {
  const d = defined(text.tbd);
  for (const id of def.TB) if (!d.has(id)) problems.push(`${id}: 테이블목록에는 있고 테이블정의서에 절이 없다`);
  for (const id of d) if (!def.TB.has(id)) problems.push(`${id}: 테이블정의서에는 있고 테이블목록에 없다`);
}

const summary = Object.entries(def).map(([k, s]) => `${k} ${s.size}`).join(' · ');
if (!problems.length) {
  if (!HOOK) console.log(`추적 검사 통과 — ${summary}`);
  process.exit(0);
}
const msg = `추적 검사: 끊긴 곳 ${problems.length}건 (${summary})\n` + problems.map((p) => `- ${p}`).join('\n');
if (HOOK) { console.error(msg + '\n→ 산출물을 고쳐 ID 를 잇는다. 정할 수 없는 것은 요구사항정의서 「미결 사항」에 적는다.'); process.exit(2); }
console.log(msg);
process.exit(1);
