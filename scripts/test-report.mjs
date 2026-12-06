// 시험 결과를 파일로 남긴다 — npm run test:report
//
//   1) ./gradlew cleanTest test 를 돌린다(Windows 는 gradlew.bat). cleanTest 로 지난 결과를 지워
//      「이미 최신(UP-TO-DATE)」이라 테스트를 건너뛰거나 옛 XML 이 섞이는 일을 막는다.
//   2) Gradle 이 남긴 JUnit XML(build/test-results/test/TEST-*.xml)을 읽어
//      docs/tests/test-result.json 으로 바꾼다. 테스트가 실패해도 파일은 쓴다.
//   3) 종료 코드는 Gradle 의 종료 코드 그대로다(실패가 있으면 0 이 아니다).
//
//   --no-run  테스트를 돌리지 않고 지금 있는 XML 만 바꾼다
//
// 결과 파일 형식(vitest JSON 과 같은 키):
//   { success, numTotalTests, numPassedTests, numFailedTests, numPendingTests, startTime,
//     testResults: [ { name: "src/test/java/tomato/DueTest.java", status,
//       assertionResults: [ { ancestorTitles: ["기한 지남", …], title: "<@DisplayName>",
//                             fullName: "기한 지남 › … › <title>", status: "passed|failed|skipped",
//                             duration(ms), failureMessages: [ … ] } ] } ] }
// 테스트 이름은 @DisplayName 이다(Gradle 이 XML 의 testcase name 에 표시 이름을 쓴다).
// @Nested 클래스(DueTest$DueTodayBoundary)는 바깥 클래스의 파일 1개로 합친다.
import fs from 'node:fs';
import path from 'node:path';
import { spawnSync } from 'node:child_process';

const ROOT = process.cwd();
const XML_DIR = path.join(ROOT, 'build', 'test-results', 'test');
const OUT = path.join(ROOT, 'docs', 'tests', 'test-result.json');

let code = 0;
if (!process.argv.includes('--no-run')) {
  const win = process.platform === 'win32';
  const r = spawnSync(win ? 'gradlew.bat' : './gradlew', ['cleanTest', 'test'], {
    cwd: ROOT,
    stdio: 'inherit',
    shell: win, // Node 22 는 .bat 을 shell 없이 실행하지 않는다
  });
  code = r.status ?? 1;
}

const unescape = (s) =>
  s
    .replace(/&lt;/g, '<')
    .replace(/&gt;/g, '>')
    .replace(/&quot;/g, '"')
    .replace(/&apos;/g, "'")
    .replace(/&#(\d+);/g, (_, n) => String.fromCodePoint(Number(n)))
    .replace(/&#x([0-9a-fA-F]+);/g, (_, n) => String.fromCodePoint(parseInt(n, 16)))
    .replace(/&amp;/g, '&');
const attr = (tag, name) => {
  const m = tag.match(new RegExp(`\\s${name}="([^"]*)"`));
  return m ? unescape(m[1]) : '';
};

const files = fs.existsSync(XML_DIR) ? fs.readdirSync(XML_DIR).filter((f) => /^TEST-.*\.xml$/.test(f)).sort() : [];
if (files.length === 0) {
  console.error(`JUnit XML 이 없다: ${path.relative(ROOT, XML_DIR)} — 컴파일 오류로 테스트가 돌지 않았을 수 있다`);
  process.exit(code || 1);
}

// 클래스 이름(tomato.DueTest$Inner) → 표시 이름(testsuite name)
const suiteTitle = new Map();
const cases = [];
for (const f of files) {
  const xml = fs.readFileSync(path.join(XML_DIR, f), 'utf8');
  const suite = xml.match(/<testsuite\b[^>]*>/);
  const re = /<testcase\b([^>]*?)(\/>|>([\s\S]*?)<\/testcase>)/g;
  let m;
  let suiteClass = '';
  while ((m = re.exec(xml))) {
    const tag = `<testcase${m[1]}>`;
    const body = m[3] ?? '';
    const classname = attr(tag, 'classname');
    suiteClass ||= classname;
    const fail = body.match(/<(failure|error)\b([^>]*)>([\s\S]*?)<\/\1>|<(failure|error)\b([^>]*)\/>/);
    let status = 'passed';
    const failureMessages = [];
    if (fail) {
      status = 'failed';
      failureMessages.push(unescape(fail[3] ?? attr(fail[0], 'message')).trim());
    } else if (/<skipped\b/.test(body)) {
      status = 'skipped';
    }
    cases.push({ classname, title: attr(tag, 'name'), duration: Math.round(Number(attr(tag, 'time') || 0) * 1000), status, failureMessages });
  }
  if (suite && suiteClass) suiteTitle.set(suiteClass, attr(suite[0], 'name'));
}

// tomato.DueTest$DueTodayBoundary → ['tomato.DueTest', 'tomato.DueTest$DueTodayBoundary']
const chain = (cls) => {
  const parts = cls.split('$');
  return parts.map((_, i) => parts.slice(0, i + 1).join('$'));
};
const fileOf = (cls) => `src/test/java/${cls.split('$')[0].replace(/\./g, '/')}.java`;

const byFile = new Map();
for (const c of cases) {
  const ancestorTitles = chain(c.classname).map((k) => suiteTitle.get(k) || k.split(/[.$]/).pop());
  const name = fileOf(c.classname);
  if (!byFile.has(name)) byFile.set(name, []);
  byFile.get(name).push({
    ancestorTitles,
    title: c.title,
    fullName: [...ancestorTitles, c.title].join(' › '),
    status: c.status,
    duration: c.duration,
    failureMessages: c.failureMessages,
  });
}

const testResults = [...byFile.entries()].map(([name, assertionResults]) => ({
  name,
  status: assertionResults.some((a) => a.status === 'failed') ? 'failed' : 'passed',
  assertionResults,
}));
const count = (s) => cases.filter((c) => c.status === s).length;
const result = {
  success: count('failed') === 0,
  numTotalTests: cases.length,
  numPassedTests: count('passed'),
  numFailedTests: count('failed'),
  numPendingTests: count('skipped'),
  startTime: Date.now(),
  testResults,
};

fs.mkdirSync(path.dirname(OUT), { recursive: true });
fs.writeFileSync(OUT, JSON.stringify(result, null, 2) + '\n');
console.log(
  `시험 결과 → ${path.relative(ROOT, OUT)} — 전체 ${result.numTotalTests} · 통과 ${result.numPassedTests} · 실패 ${result.numFailedTests}` +
    (result.numPendingTests ? ` · 건너뜀 ${result.numPendingTests}` : ''),
);
process.exit(code);
