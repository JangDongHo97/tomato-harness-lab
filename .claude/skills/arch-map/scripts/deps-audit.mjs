// deps-audit.sh 본체 — 외부 의존성 · 설치 버전 · 라이선스 · 취약점 수를 찍는다.
//   서버(Java) — build.gradle 직접 의존. 설치 버전은 ./gradlew dependencies 출력, 라이선스는 Gradle 캐시의 .pom 에서 읽는다.
//   화면(web)  — package.json 직접 의존. 설치 버전 · 라이선스는 node_modules, 취약점은 npm audit --json.
import fs from 'node:fs';
import os from 'node:os';
import path from 'node:path';

const [root, runtimeFile, testFile, auditFile] = process.argv.slice(2);
const readOr = (f, d) => { try { return fs.readFileSync(f, 'utf8'); } catch { return d; } };
const out = [];

// ── 서버: build.gradle ───────────────────────────────────────────────
const gradle = readOr(path.join(root, 'build.gradle'), '');
const DECL = /^\s*(implementation|api|runtimeOnly|compileOnly|annotationProcessor|testImplementation|testRuntimeOnly|testCompileOnly)\s*\(?\s*['"]([^'":]+):([^'":]+)(?::([^'"]+))?['"]/;
const resolved = {};
for (const f of [runtimeFile, testFile]) {
  for (const line of readOr(f, '').split('\n')) {
    // 맨 윗줄(직접 의존)만 — "+--- g:a -> 4.2.0" · "\--- g:a:1.0 (*)"
    const m = line.match(/^[+\\]--- ([^:\s]+):([^:\s]+)(?::([^\s]+))?(?: -> ([^\s]+))?/);
    if (m) resolved[`${m[1]}:${m[2]}`] ??= m[4] ?? m[3];
  }
}
const SPDX = [
  [/apache/i, 'Apache-2.0'], [/eclipse public license.*2/i, 'EPL-2.0'], [/eclipse public license/i, 'EPL'],
  [/\bmit\b/i, 'MIT'], [/bsd/i, 'BSD'], [/lgpl|lesser general/i, 'LGPL'], [/gpl|general public/i, 'GPL'],
];
const gradleHome = process.env.GRADLE_USER_HOME ?? path.join(os.homedir(), '.gradle');
function pomLicense(group, name, version) {
  if (!version) return '(알 수 없음)';
  const dir = path.join(gradleHome, 'caches', 'modules-2', 'files-2.1', group, name, version);
  if (!fs.existsSync(dir)) return '(알 수 없음)';
  for (const h of fs.readdirSync(dir)) {
    const pom = path.join(dir, h, `${name}-${version}.pom`);
    if (!fs.existsSync(pom)) continue;
    const lic = readOr(pom, '').match(/<licenses>[\s\S]*?<name>([^<]+)<\/name>/);
    if (!lic) return '(알 수 없음)';
    const hit = SPDX.find(([re]) => re.test(lic[1]));
    return hit ? hit[1] : lic[1].trim();
  }
  return '(알 수 없음)';
}
const jrows = [];
for (const line of gradle.split('\n')) {
  const m = line.match(DECL);
  if (!m) continue;
  const [, conf, group, name, declared] = m;
  const key = `${group}:${name}`;
  const version = resolved[key] ?? '(설치 안 됨)';
  jrows.push([key, declared ?? '(BOM 관리)', version, pomLicense(group, name, resolved[key]), conf]);
}
jrows.sort((a, b) => (a[4] === b[4] ? a[0].localeCompare(b[0]) : a[4].localeCompare(b[4])));

out.push(`서버 외부 의존성 (build.gradle 직접 의존 ${jrows.length}개)`);
out.push('| 패키지 | 범위 | 설치 버전 | 라이선스 | 구분 |');
out.push('|---|---|---|---|---|');
jrows.forEach((r) => out.push(`| ${r.join(' | ')} |`));
out.push('취약점 (Gradle): 조회하지 않음 — Gradle 에는 npm audit 같은 기본 명령이 없다(OWASP dependency-check 같은 플러그인이 필요하다)');

// ── 화면: package.json ───────────────────────────────────────────────
const pkg = JSON.parse(readOr(path.join(root, 'package.json'), '{}'));
const rows = [];
for (const [kind, deps] of [['dependencies', pkg.dependencies ?? {}], ['devDependencies', pkg.devDependencies ?? {}]]) {
  for (const name of Object.keys(deps).sort()) {
    const file = path.join(root, 'node_modules', name, 'package.json');
    let version = '(설치 안 됨)';
    let license = '(알 수 없음)';
    if (fs.existsSync(file)) {
      const p = JSON.parse(fs.readFileSync(file, 'utf8'));
      version = p.version ?? version;
      license = typeof p.license === 'string' ? p.license : (p.license?.type ?? license);
    }
    rows.push([name, deps[name], version, license, kind]);
  }
}
out.push('');
out.push(`화면 · 도구 외부 의존성 (package.json 직접 의존 ${rows.length}개)`);
out.push('| 패키지 | 범위 | 설치 버전 | 라이선스 | 구분 |');
out.push('|---|---|---|---|---|');
rows.forEach((r) => out.push(`| ${r.join(' | ')} |`));

out.push('');
const licenses = {};
[...jrows, ...rows].forEach((r) => (licenses[r[3]] = (licenses[r[3]] ?? 0) + 1));
out.push(`라이선스 집계: ${Object.keys(licenses).sort().map((l) => `${l} ${licenses[l]}`).join(' · ')}`);

let audit = null;
try {
  audit = JSON.parse(fs.readFileSync(auditFile, 'utf8'));
} catch {
  audit = null;
}
const v = audit?.metadata?.vulnerabilities;
if (v) {
  out.push(`취약점 (npm audit — 화면 · 도구 패키지): 총 ${v.total} — critical ${v.critical} · high ${v.high} · moderate ${v.moderate} · low ${v.low} · info ${v.info}`);
  for (const [name, item] of Object.entries(audit.vulnerabilities ?? {}).sort()) {
    out.push(`- ${name} (${item.severity}) ${item.range ?? ''}`.trimEnd());
  }
} else {
  out.push('취약점 (npm audit — 화면 · 도구 패키지): 조회 실패 — 레지스트리에 접속하지 못했거나 npm install 을 하지 않았다');
}
console.log(out.join('\n'));
