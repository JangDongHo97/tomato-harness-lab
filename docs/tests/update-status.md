---
대상: updateStatus — 상태 변경
코드: src/main/java/tomato/tasks/TaskService.java updateStatus
테스트: src/test/java/tomato/unit/UpdateStatusTest.java
작성일: 2026-12-03
상태: 확인됨
---

# 테스트 케이스 — updateStatus (상태 변경)

## 1. 입력 조건

| 입력 조건 | 유효 클래스 | 무효 클래스 | 경계 |
|---|---|---|---|
| 상태 값 | `todo` · `doing` · `done` (값마다 클래스 1개) | 목록에 없는 값 | 없음 — 순서 없는 값 |
| 할 일 id | 저장된 할 일의 id | 규칙에 없음 — 없는 id | 없음 — id 는 있고 없음만 가른다 |
| 이전 상태와의 관계 | 규칙에 없음 — 다른 상태로 · 같은 상태로 · 완료에서 되돌리기 | 없음 | 없음 — 순서 없는 값 |

## 2. 케이스 표

행마다 `TaskService.createTask("장보기", "2026-12-10")` 로 할 일 1개(id 1, 상태 todo)를 저장한 뒤 시작한다. 메일을 보는 행은 outbox 를 비운 뒤 시작하고 `NOTIFY_ENABLED` 는 설정하지 않는다(시스템 속성을 지운다).

| ID | 기법 | 입력 | 기대값 | 근거 |
|---|---|---|---|---|
| UT-016 | 동등 분할 | `updateStatus(1, "todo")` | 반환값의 status 가 `'todo'` | 「상태는 todo(할 일) · doing(진행 중) · done(완료) 3개다.」 |
| UT-017 | 동등 분할 | `updateStatus(1, "doing")` | 반환값의 status 가 `'doing'` | 「상태는 todo(할 일) · doing(진행 중) · done(완료) 3개다.」 |
| UT-018 | 동등 분할 | `updateStatus(1, "done")` | 반환값의 status 가 `'done'` | 「상태는 todo(할 일) · doing(진행 중) · done(완료) 3개다.」 |
| UT-019 | 동등 분할 | `updateStatus(1, "hold")` | `ValidationError` · `getTask(1)` 의 status 가 `'todo'` 그대로 | 특성화 — TaskService.java:30 |
| UT-020 | 동등 분할 | `updateStatus(999, "doing")` (없는 id) | `ValidationError` | 특성화 — TaskService.java:34 |
| UT-021 | 동등 분할 | todo 인 할 일에 `updateStatus(1, "doing")` | `Mailer.sentMails()` 1통 | 특성화 — TaskService.java:39 |
| UT-022 | 동등 분할 | todo 인 할 일에 `updateStatus(1, "todo")` | `Mailer.sentMails()` 0통 | 특성화 — TaskService.java:39 |
| UT-023 | 동등 분할 | `updateStatus(1, "done")` 뒤에 `updateStatus(1, "todo")` | 반환값의 status 가 `'todo'` | 특성화 — TaskService.java:38 |

행 수: 동등 분할 8 · 경곗값 0 (그 가운데 특성화 5)

경곗값 행은 없다 — 입력 조건 3개 모두 순서가 없는 값이다.

## 3. 확인할 것

- UT-019 — 규칙은 상태가 3개라고만 하고, 목록에 없는 값을 거절한다는 것 · 그 오류가 `ValidationError` 라는 것은 말하지 않는다. 처음에는 규칙을 인용했으나 test-reviewer 평가에서 「특성화여야 함」 판정을 받아 특성화로 바꿨다. 기대값은 그대로다.
- UT-020 — 없는 id 는 `ValidationError`(API 에서는 400)다. 규칙에 없다.
- UT-021 · UT-022 — 「상태가 실제로 바뀐 때만 보낸다」는 `docs/notify.md` 에는 있지만 README 「할 일 규칙」에는 없어 특성화로 적었다.
- UT-023 — 완료한 할 일을 다시 todo 로 되돌릴 수 있다. 상태 전이를 막는 규칙이 없다.
