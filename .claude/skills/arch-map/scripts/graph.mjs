// graph.sh 본체 — Java 의 package · import 문에서 모듈(패키지) 사이 의존을 뽑는다. 외부 패키지 없이 정규식만 쓴다.
// 모듈 = src/main/java/tomato/ 바로 아래 폴더 중 .java 파일이 있는 폴더. server(조립 — main · 시드 · 로그)는 모듈로 보지 않는다.
// 인자 --mermaid 를 주면 같은 그래프를 Mermaid flowchart 로 찍는다(기본 출력은 그대로).
import fs from 'node:fs';
import path from 'node:path';

const root = process.argv[2] ?? process.cwd();
const BASE = 'tomato';
const SRC = path.join(root, 'src', 'main', 'java', BASE);
const SKIP = new Set(['server']);

function walk(dir) {
  return fs.readdirSync(dir, { withFileTypes: true }).flatMap((e) => {
    const p = path.join(dir, e.name);
    if (e.isDirectory()) return walk(p);
    return e.name.endsWith('.java') ? [p] : [];
  });
}

const modules = (fs.existsSync(SRC) ? fs.readdirSync(SRC, { withFileTypes: true }) : [])
  .filter((d) => d.isDirectory() && !d.name.startsWith('.') && !SKIP.has(d.name))
  .filter((d) => walk(path.join(SRC, d.name)).length > 0)
  .map((d) => d.name)
  .sort();

// import tomato.tasks.TaskService;  ·  import static tomato.tasks.Due.isOverdue;  ·  import tomato.tasks.*;
const IMPORT = new RegExp(`^\\s*import\\s+(?:static\\s+)?${BASE}\\.([A-Za-z_][A-Za-z0-9_]*)\\.`);
const edges = new Map(); // "a → b" -> Map(file -> [line])
for (const mod of modules) {
  for (const file of walk(path.join(SRC, mod)).sort()) {
    const lines = fs.readFileSync(file, 'utf8').split('\n');
    lines.forEach((line, i) => {
      const m = line.match(IMPORT);
      if (!m) return;
      const target = m[1];
      if (target === mod || !modules.includes(target)) return;
      const key = `${mod} → ${target}`;
      if (!edges.has(key)) edges.set(key, new Map());
      const rel = path.relative(root, file).split(path.sep).join('/');
      const byFile = edges.get(key);
      if (!byFile.has(rel)) byFile.set(rel, []);
      byFile.get(rel).push(i + 1);
    });
  }
}

const out = [];
out.push('의존 (모듈 → 의존하는 모듈)');
for (const mod of modules) {
  const mine = [...edges.keys()].filter((k) => k.startsWith(`${mod} → `)).sort();
  if (mine.length === 0) out.push(`${mod} → (없음)`);
  else out.push(...mine);
}

// 순환 찾기 — 단순 순환을 모두 찾고, 이름이 가장 앞서는 모듈에서 시작하게 맞춰 중복을 없앤다.
const adj = Object.fromEntries(modules.map((m) => [m, []]));
for (const k of edges.keys()) {
  const [a, b] = k.split(' → ');
  adj[a].push(b);
}
const cycles = new Set();
function dfs(start, node, stack) {
  for (const next of [...adj[node]].sort()) {
    if (next === start) {
      const min = stack.reduce((a, b) => (a < b ? a : b));
      const i = stack.indexOf(min);
      const rot = [...stack.slice(i), ...stack.slice(0, i)];
      cycles.add([...rot, rot[0]].join(' → '));
    } else if (!stack.includes(next)) {
      dfs(start, next, [...stack, next]);
    }
  }
}
modules.forEach((m) => dfs(m, m, [m]));

const sortedCycles = [...cycles].sort();

// --mermaid — 현행 모듈 구조를 Mermaid flowchart 로 찍는다(설계 그림 옆에 놓을 현행 그림). 순환에 든 화살표는 빨간 선.
if (process.argv.includes('--mermaid')) {
  const inCycle = new Set();
  for (const c of sortedCycles) {
    const ns = c.split(' → ');
    for (let i = 0; i + 1 < ns.length; i++) inCycle.add(`${ns[i]} → ${ns[i + 1]}`);
  }
  const sortedEdges = [...edges.keys()].sort();
  const mm = ['%% graph.sh --mermaid 출력 — 현행 모듈 의존. 같은 코드면 같은 그림, 빨간 선 = 순환 의존', 'flowchart LR'];
  for (const m of modules) mm.push(`  ${m}[${m}]`);
  for (const k of sortedEdges) {
    const [a, b] = k.split(' → ');
    mm.push(`  ${a} --> ${b}`);
  }
  const red = sortedEdges.map((k, i) => (inCycle.has(k) ? i : -1)).filter((i) => i >= 0);
  if (red.length) mm.push(`  linkStyle ${red.join(',')} stroke:#d33,stroke-width:3px`);
  console.log(mm.join('\n'));
  process.exit(0);
}

out.push('');
if (sortedCycles.length === 0) out.push('순환 없음');
sortedCycles.forEach((c, i) => out.push(`순환 ${i + 1}: ${c}`));

out.push('');
out.push('근거 (import 문 위치 — 파일:줄)');
for (const k of [...edges.keys()].sort()) {
  const where = [...edges.get(k).entries()].flatMap(([f, ls]) => ls.map((l) => `${f}:${l}`));
  out.push(`${k}  ${where.join(', ')}`);
}

console.log(out.join('\n'));
