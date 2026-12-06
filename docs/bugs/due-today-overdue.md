---
문서명: 버그 분석 기록
문서ID: BUG-due-today-overdue
단계: 구축
방법론: 객체지향(CBD)
버전: 0.1
작성일: 2026-12-03
작성자: 강사
근거 문서: docs/analysis/요구사항추적표.md, docs/architecture/, docs/templates/버그분석기록.md
---

# 버그 분석 기록 — 오늘 마감인 할 일이 목록에서 「기한 지남」에 뜬다

## 1. 증상

| 항목 | 내용 |
|---|---|
| 보고 내용 | 「오늘 마감인 할 일이 목록에서 「기한 지남」에 떠.」 |
| 처음 확인한 곳 | `src/main/java/tomato/tasks/Due.java` 의 `isOverdue("2026-12-07", now)` 를 고정 시각으로 불러 봄(`src/test/java/tomato/DueTest.java` 재현 테스트) — `now` 가 2026-12-07 00:00 이면 `false`, 09:00 이면 `true`. 화면에서는 `web/src/App.tsx:73` 의 「기한 지남」 배지(값은 `GET /api/tasks` 응답의 `overdue`) |
| 기대 동작 | 마감일 당일에는 하루 종일 「기한 지남」이 아니다. 마감일 다음 날 0시부터 「기한 지남」이다(`Due.java:44` 주석 「마감일 다음 날부터 「기한 지남」」) |

## 2. 영향 범위

| 요구사항ID | 기능ID | 코드 위치 | 영향 | 근거 |
|---|---|---|---|---|
| REQ-F-011 | FN-002 · FN-004 | `src/main/java/tomato/tasks/Due.java:46` `isOverdue` (판정 본체) | 마감일 당일 00:00:00 정각에만 `false`, 그 뒤로는 하루 종일 `true` 를 돌려준다 | 추적표 REQ-F-011 행, `docs/architecture/modules/tasks.md` 「맡는 일」, `Due.java:45-47` |
| REQ-F-011 | FN-004 | `src/main/java/tomato/tasks/TaskView.java:18` `overdue` 계산 → `GET /api/tasks` 응답 (`now` 는 `TasksController.java:25` 의 `LocalDateTime.now()`) → `web/src/App.tsx:73` 배지 | 오늘 마감인 미완료 할 일의 `overdue` 가 `true` 가 되어 목록에 「기한 지남」 배지가 뜬다. 같은 줄에 `D-day` 가 함께 표시된다(`App.tsx:71`, `daysLeft` = 0) — 보고된 증상 | 추적표 REQ-F-011 행, `docs/architecture/modules/tasks.md` 규칙, `TaskView.java:9` 주석(「마감 알림 메일(notify)과 같은 마감일 판정(Due)으로 계산한다」), `web/src/App.tsx:9` 주석. 화면은 판정을 하지 않고 서버 값만 그린다 |
| REQ-F-012 | FN-013 | `src/main/java/tomato/notify/NotifyService.java:44` `buildOverdueNotices` (호출은 `:49`) | 오늘 마감인 미완료 할 일에 `[기한 지남] …` 메일이 만들어진다 | 추적표 REQ-F-012 행, `docs/architecture/modules/notify.md` 규칙, `docs/architecture/graph.txt` 의 notify → tasks 의존(`NotifyService.java:6` `import tomato.tasks.Due`) |
| REQ-F-012 | FN-012 · FN-013 | `NotifyService.java:58` `runDailyNotify` (`:62` 에서 위 함수 호출) | 마감 당일에 돌리면 같은 할 일에 `[마감 알림]` 과 `[기한 지남]` 2통이 outbox 에 쌓인다 | 추적표 REQ-F-012 행, `NotifyService.java:61-62` |
| REQ-F-012 | FN-013 | `src/main/java/tomato/notify/NotifyController.java:33` `POST /api/notify/run` (`now` 는 `:35` 의 `LocalDateTime.now()`, 요청으로 넣을 수 없음) | 마감 당일 0시 이후에 부르면 `[기한 지남]` 메일이 실제로 나간다(outbox) | 추적표 REQ-F-012 행, `docs/notify.md`, `NotifyController.java:35` |
| 추적표 2절에 행 없음 (3절 T-05 가 REQ-F-012 로 연결) | 없음 (T-05 · Q-22 미결) | `NotifyController.java:21` `GET /api/notify/preview` (`now` 는 항상 그날 09:00, `:24`) | `date` 가 마감일과 같으면 그 할 일이 항상 `overdue` 에 들어간다 | 추적표 T-05 행, `docs/architecture/mismatch.md` 의 preview 행, `NotifyController.java:23-24` · `:28` |
| REQ-F-011 · REQ-F-012 | FN-004 · FN-012 | `TaskView.java:17` `daysLeft`, `NotifyService.java:24` `shouldRemind` · `:32` `buildDueReminders` | 영향 없음 — 같은 클래스의 `daysUntilDue` 를 쓰고 `isOverdue` 는 쓰지 않는다. `daysUntilDue` 는 `now` 를 로컬 날짜 0시로 내린 뒤 날 수를 센다 | `Due.java:30-33`, 커밋 「refactor(tasks): 기한 지남 판정을 Date 비교로 단순화」 diff 는 `isOverdue` 1줄만 바꿨다 |
| 없음 | 없음 | `src/main/java/tomato/server/Seed.java:18` 시드 | 판정은 하지 않지만 오늘 마감 할 일 1건(「배포 체크리스트 점검」)을 만들어, `npm run dev` 로 띄우면 그 할 일이 늘 증상 대상이 된다 | 미확인 — debugger 보고만 옮겼고 직접 띄워 보지 않았다 |

- `Due.isOverdue` 를 부르는 곳은 `TaskView.java:18` 과 `NotifyService.java:49` 2곳뿐이다(`src/` · `web/src/` 전체 grep 으로 확인). 나머지 행은 그 2곳에 닿는 진입점이다. 화면(`web/`)은 Java 코드를 부르지 않고 `GET /api/tasks` 의 `overdue` 값만 쓴다.
- 스케줄러는 없다(`docs/notify.md`). 일일 알림의 진입점은 `run` 과 `preview` 2개다.
- 문서와 코드가 다른 곳(한쪽에 맞추지 않았다 — 어느 쪽이 맞는지 확인 필요):
  - `docs/architecture/mismatch.md` 의 FN-004 · FN-013 처리 규칙 행은 「코드와 같다」고 적었는데, 지금 코드는 마감 당일을 기한 지남으로 본다. `mismatch.md` 를 쓴 3교시 실습은 마감 판정 커밋보다 앞선 코드를 보고 쓴 것이다.
  - `NotifyService.java:12` 주석은 마감 알림을 「하루 전」에 보낸다고 하고, 코드(`:28` `left < REMIND_BEFORE_DAYS && left >= 0`)는 당일에 보낸다(Q-11, `mismatch.md` 에 이미 올라 있음). 이 미결에 따라 위 「당일 2통」의 `[마감 알림]` 쪽이 달라진다. 이 버그의 재현 테스트는 `[기한 지남]` 쪽만 본다.
  - 추적표는 `GET /api/notify/preview` 를 2절에 올리지 않았다(T-05).

## 3. 재현

| 재현 테스트 | 입력 | 기대 | 수정 전 결과 |
|---|---|---|---|
| `src/test/java/tomato/DueTest.java` 「기한 지남 — 마감일 당일 경계」 5건 (`Due.isOverdue`) | 마감일 `2026-12-07`, `now` = 전날 23:59 · 당일 00:00 · 당일 09:00 · 당일 23:59 · 다음 날 00:00 | 앞의 4개 `false`, 다음 날 00:00 만 `true` | 2건 실패 — 당일 09:00 · 당일 23:59: `AssertionFailedError: expected: <false> but was: <true>`. 나머지 3건 통과 |
| `src/test/java/tomato/TaskListTest.java` 「목록 화면 「기한 지남」 표시(overdue) — 마감일 당일 경계」 4건 (`TaskView.of`) | 마감일 `2026-12-07` 미완료 할 일 1건, 목록을 여는 시각 = 전날 23:59 · 당일 09:00 · 당일 23:59 · 다음 날 00:00 | `overdue` = `false` · `false` · `false` · `true` | 2건 실패 — 당일 09:00 · 당일 23:59: `AssertionFailedError: expected: <false> but was: <true>` (목록 응답의 `overdue` 가 `true` → 배지가 뜸 — 보고된 증상). 나머지 2건 통과 |
| `src/test/java/tomato/NotifyTest.java` 「기한 지남 메일 — 마감일 당일 경계」 3건 (`buildOverdueNotices`) | 마감일 `2026-12-07`, `now` = 전날 · 당일 · 다음 날 09:00 | 메일 제목 `[]` · `[]` · `[[기한 지남] 배포 점검]` | 1건 실패 — 당일: `AssertionFailedError: expected: <[]> but was: <[[기한 지남] 배포 점검]>`. 나머지 2건 통과 |
| `src/test/java/tomato/NotifyTest.java` 「일일 알림 실행 — 마감일 당일 경계」 3건 (`runDailyNotify` → outbox) | 위와 같음 | outbox 의 `[기한 지남]` 메일 `[]` · `[]` · 1통 | 1건 실패 — 당일: `AssertionFailedError: expected: <[]> but was: <[[기한 지남] 배포 점검]>`. 나머지 2건 통과 |
| `src/test/java/tomato/NotifyApiTest.java` 「GET /api/notify/preview — 마감일 당일 경계」 3건 (MockMvc) | 마감일 `2026-12-07`, `?date=` 2026-12-06 · 12-07 · 12-08 | 응답 `overdue` 0건 · 0건 · 1건 | 1건 실패 — `date=2026-12-07`: `AssertionFailedError: expected: <[]> but was: <["[기한 지남] 배포 점검"]>`. 나머지 2건 통과 |

- 실행: `./gradlew test --tests 'tomato.DueTest' --tests 'tomato.TaskListTest' --tests 'tomato.NotifyTest' --tests 'tomato.NotifyApiTest'` → 21건 중 7건 실패 · 14건 통과. 실패 7건은 모두 「마감일 당일인데 기한 지남」이고 컴파일 오류로 난 실패는 없다. 바로 전(전날) · 바로 다음(다음 날) 경곗값은 모두 통과한다.
- 수정 전 전체: `./gradlew test` → 26건 중 7건 실패 · 19건 통과(`BUILD FAILED`).
- 이 단계에서 `src/test/java/` 밖의 코드는 바꾸지 않았다.
- `GET /api/tasks` 와 `POST /api/notify/run` 은 지금 시각을 `LocalDateTime.now()` 로 정해 테스트에서 고정할 수 없다. 운영 코드에 시계를 넣는 것은 이 버그와 다른 변경이라 하지 않았고, 두 진입점이 그대로 부르는 `TaskView.of(할 일, now)` 와 `runDailyNotify(now)` 를 고정 시각으로 불러 재현했다. 컨트롤러가 `now` 를 받아 넘기기만 하는 것은 `TasksController.java:25-26` · `NotifyController.java:35` 를 읽어 확인했다. 브라우저 화면으로 본 것은 아니다.

## 4. 원인 후보

| 후보 | 확인 방법 | 결과 | 판정 |
|---|---|---|---|
| A. 커밋 「refactor(tasks): 기한 지남 판정을 Date 비교로 단순화」가 `isOverdue` 를 날짜 문자열 비교(`due.compareTo(toDateString(now)) < 0`)에서 시각 비교(`parseDate(due).isBefore(now)`)로 바꿨다 — 마감일 0시와 현재 시각을 비교하게 됐다 | `Due.java:46` 1곳만 날짜 문자열 비교로 바꾸고 재현 테스트를 돌린다 | 재현 테스트 7건이 모두 통과로 바뀌었다(4개 클래스 21건 통과 · 실패 0). 그 커밋 직전 판(`git show <커밋>^:src/main/java/tomato/tasks/Due.java`)의 식과 같다 | 채택 |
| B. 호출부가 `now` 를 잘못 넘긴다(다른 날짜 · UTC 보정값) | 호출부를 읽고, `now` 를 직접 넘기는 재현 테스트의 결과를 본다 | `TasksController.java:25` 는 `LocalDateTime.now()`(로컬 시각), `NotifyService.java:49` 는 받은 `now` 를 그대로 넘긴다. 호출부를 거치지 않고 `isOverdue` 를 직접 부르는 `DueTest` 2건도 같은 실패다 | 기각 |
| C. `parseDate` 가 마감일을 UTC 로 읽어 시간대(+9시간)만큼 밀린다 | 입력 1개(`now`)만 바꾼다 — 당일 00:00 · 00:00:01 · 08:59 | 00:00 `false`, 00:00:01 `true`, 08:59 `true`. UTC 로 읽었다면 경계가 09:00 이어야 하는데 00:00 이다. `Due.java:26` 은 `LocalDate…atStartOfDay()`(시간대 없는 로컬 0시) | 기각 |
| D. 목록 화면 배지 조건이 `isOverdue` 가 아닌 다른 식이다(예: 남은 날 ≤ 0) | `web/src/App.tsx:73` 과 `TaskView.java:18` 을 읽는다 | 화면은 `t.overdue` 만 보고, `overdue` 는 `hasDue && !done && Due.isOverdue(…)` 뿐이다. 화면을 거치지 않는 메일 · API 재현 테스트도 같은 실패다 | 기각 |

## 5. 기각한 후보

- B. 호출부가 `now` 를 잘못 넘김 — `isOverdue` 를 직접 부르는 `DueTest` 「마감일 당일 09:00 은 기한 지남이 아니다」가 `expected: <false> but was: <true>` 로 실패한다. 호출부 없이도 재현된다. (`TasksController.java:25`, `NotifyService.java:49`)
- C. `parseDate` 의 UTC 해석 — 마감 `2026-12-07` 에 `now` 08:59 가 이미 `true`, 00:00 정각만 `false`. 경계가 09:00 이 아니라 00:00 이다. (`Due.java:26`)
- D. 화면 배지 조건이 다른 식 — `web/src/App.tsx:73` 은 서버의 `overdue` 만 쓰고, 그 값은 `TaskView.java:18` 에서 `Due.isOverdue` 로만 정해진다. 화면과 무관한 `NotifyTest` · `NotifyApiTest` 도 같은 날짜에서 실패한다.

## 6. 원인

- 커밋 「refactor(tasks): 기한 지남 판정을 Date 비교로 단순화」가 `Due.java:46` 의 `isOverdue` 를 `due.compareTo(toDateString(now)) < 0` 에서 `parseDate(due).isBefore(now)` 로 바꿨다. `parseDate` 는 마감일 0시(로컬)를 돌려주므로, 날짜끼리가 아니라 「마감일 0시」와 「현재 시각」을 비교하게 돼 마감일 당일 00:00 정각을 지나면 하루 종일 `true` 가 됐다.
- 목록 응답의 `overdue`(`TaskView.java:18` → 화면 배지)와 기한 지남 메일(`NotifyService.java:49`)이 같은 함수를 쓰므로 양쪽에서 함께 나타났다.
- 기존 테스트는 어제 · 내일만 보고 당일 경계를 보지 않아 이 변경을 잡지 못했다(`DueTest` 의 기존 2건).

## 7. 수정

| 항목 | 내용 |
|---|---|
| 수정한 코드 | `src/main/java/tomato/tasks/Due.java:46-47` `isOverdue` 1곳 — 시각 비교를 로컬 날짜 문자열 비교 `due.compareTo(toDateString(now)) < 0` 로 바꿨다(커밋 「refactor(tasks): 기한 지남 판정을 Date 비교로 단순화」 이전 식). 호출부 · 재현 테스트 · 다른 판정(`daysUntilDue`)은 건드리지 않았다 |
| 재현 테스트 결과(수정 후) | `./gradlew test --tests 'tomato.DueTest' --tests 'tomato.TaskListTest' --tests 'tomato.NotifyTest' --tests 'tomato.NotifyApiTest'` → 21건 통과 · 실패 0 (수정 전: 7건 실패 · 14건 통과) |
| 전체 테스트 결과 | `./gradlew test` → 26건 통과 · 실패 0(`BUILD SUCCESSFUL`). 2절 영향 범위의 테스트(판정 본체 · 목록 응답 · 메일 · 일일 알림 · preview)는 모두 통과한다 |
| 커밋 | 재현 테스트 커밋 「test: 마감일 당일 「기한 지남」 재현 테스트와 버그 분석 기록 추가」 · 수정 커밋: 이 기록의 6 · 7절과 `Due.java` 를 함께 담은 `fix:` 커밋(`git log --grep '^fix' -- src/main/java/tomato/tasks/Due.java`) |
