# 설계 대조 — 불일치 목록

> 2026-12-03 에 `docs/design/아키텍처설계서.md` · `docs/design/기능정의서.md` · `docs/conventions/structure.md` 를 `docs/architecture/`(graph.sh 출력 근거)와 코드에 대조한 결과다.
> 코드와 설계 문서는 고치지 않았다. 「기준」 칸은 어느 쪽이 맞는지 정하는 사람이 채운다 — 채우기 전에는 「조치」를 실행하지 않는다.
> 코드 경로의 `J/` 는 `src/main/java/tomato/` 를 줄인 것이다.

## 1. 불일치

유형은 「문서에만 있음 · 코드에만 있음 · 내용이 다름」 3가지다. 구조 규칙(`docs/conventions/structure.md`)을 어긴 코드는 「내용이 다름」으로 적는다. 문서 근거의 줄 번호는 `파일:줄` 이다.

| 유형 | 문서 근거 | 코드 근거(파일:줄) | 기준 | 조치 |
|---|---|---|---|---|
| 문서에만 있음 | `docs/design/아키텍처설계서.md:30` · `:32` · `:34` — 3절 역할 칸에 담당자 선택 · 거르기, 댓글 화면 · 컨트롤러 · 삭제 표시, 데이터베이스 저장이 (신규) 표시 없이 적혀 있다. | `web/src/App.tsx:4-12` · `J/tasks/Task.java:10-14` — `Task` 에 담당자가 없다. `J/tasks/TaskService.java:12` · `J/comments/CommentService.java:9` — 저장은 static 메모리 목록이다. `J/comments/CommentService.java:15-31` — 삭제 메서드 · 컨트롤러가 없다. | 미구현 | 2차 계획이면 현행과 구분되게 표시를 붙인다. 표시를 붙이면 「미구현」 표의 FN-005 ~ FN-011 · 데이터베이스 접근(신규) 행과 같은 내용이다. |
| 문서에만 있음 | `docs/design/아키텍처설계서.md:42` · `:44` · `:45` · `:46` · `:47` — 4절 기술 결정(SQLite 저장, 요청 헤더의 사용자 이름, 댓글 삭제 표시, 사원 목록에서 담당자 선택, 서버에서 담당자 조건 거르기)에 표시가 없다. | `build.gradle:20-24` — SQLite 의존성이 없다. `J/comments/CommentService.java:15` — 쓴 사람은 메서드 인자이고 요청 헤더를 읽는 코드가 없다. `J/comments/Comment.java:7` — 삭제 표시 항목이 없다. `J/tasks/TasksController.java:21-25` — 목록 요청에 조건이 없다. | 미구현 | 2차 계획으로 확정하면 4절에도 표시를 붙여 현행과 구분한다. |
| 코드에만 있음 | `docs/design/아키텍처설계서.md:28-36` — 3절 모듈 표에 `files` 행이 없다. 1절(`:16`)에만 나온다. | `J/files/FilesController.java:15-20` · `J/files/UploadService.java:29`. 구조 문서에는 `docs/architecture/modules/files.md` 가 있다. | 코드 | 설계서 3절에 `files` 행을 더할지 정한다. 첨부 파일 개선은 3차 개발(요청서 4)이라 「이번에 바꾸지 않는다」 행이 될 수 있다. |
| 코드에만 있음 | `docs/design/기능정의서.md:24-37` — 기능 목록에 첨부 저장 · 조회가 없다. `docs/analysis/요구사항추적표.md:53`(T-05)이 미결(Q-22)로 올려 두었다. | `J/files/FilesController.java:20`(POST `/{id}/files`) · `J/files/FilesController.java:32`(GET `/{id}/files`) | 담당자 확인 | 미결(Q-22)을 풀어 기능 목록에 올릴지 정한다. 올리려면 근거가 될 요구사항이 먼저 필요하다. |
| 코드에만 있음 | `docs/design/기능정의서.md:35-37` — 알림 메일 기능(FN-012 ~ FN-014)에 미리 보기가 없다. T-05 · 미결(Q-22)에 올라 있다. | `J/notify/NotifyController.java:21-30`(GET `/preview`) | 담당자 확인 | 위와 같다 — 미결(Q-22). |
| 내용이 다름 | `docs/design/아키텍처설계서.md:16` · `:31` — `server` 를 모듈로 센다(1절 「패키지가 곧 모듈」, 3절 표의 행). `docs/architecture/overview.md:34` · `docs/architecture/graph.txt:2-5` — 모듈은 comments · files · notify · tasks 4개뿐이다. | `J/server/TomatoApplication.java:10` — 패키지와 코드는 있다. graph.sh 가 `server` 를 조립 패키지로 보고 모듈에서 뺀다. | 담당자 확인 | 모듈의 기준(`tomato` 아래 모든 패키지 · `server` 를 뺀 패키지)을 하나로 정한다. 구조 문서 쪽을 바꾸려면 graph.sh 의 추출 기준을 고치고 `/arch-map` 을 다시 실행한다. |
| 내용이 다름 | `docs/design/아키텍처설계서.md:32-33` — `tasks` 의 의존에 `notify`, `notify` 의 의존에 `tasks` 를 따로 적고 순환이라고 밝히지 않는다. `notify` 는 「이번에 바꾸지 않는다」. `docs/architecture/overview.md:48` — `순환 1: notify → tasks → notify`. | `J/tasks/TaskService.java:5` · `J/notify/NotifyService.java:6-8` · `J/notify/NotifyController.java:12-14` | 코드 | 목표 구조가 이 순환을 그대로 두는지 정한다. 두면 설계서에 순환임을 적고, 끊으면 끊는 방향을 설계서에 먼저 정한다. |
| 내용이 다름 | `docs/design/기능정의서.md:35` — FN-012 의 보내는 날을 「코드(마감 당일)와 주석(하루 전)이 달라 미결(Q-11)」로 적었다. | `J/notify/NotifyService.java:12` — 주석은 「마감 하루 전에 보낸다」. `J/notify/NotifyService.java:13` · `J/notify/NotifyService.java:28` — `left < REMIND_BEFORE_DAYS && left >= 0` 이라 남은 날이 0(마감 당일)일 때만 보낸다. | 담당자 확인 | 미결(Q-11)을 풀어 어느 쪽을 「그대로」 둘지 정한다. 정한 쪽에 맞춰 코드나 주석 · 기능 정의서를 고친다. |
| 내용이 다름(규칙 위반) | `docs/conventions/structure.md:7` — 날짜 문자열(`YYYY-MM-DD`) 변환은 `tomato.tasks.Due` 한 곳에서만 하고, 다른 패키지(`server` 포함)는 `Due.toDateString` 을 쓴다. | `J/server/Dates.java:13` — `String.format("%04d-%02d-%02d", …)` 로 형식을 직접 만든다. `Due` 를 import 하지 않는다. `server` 는 graph.sh 모듈이 아니라 구조 그림에는 드러나지 않는다. | 문서 | `Dates.addDaysString` 이 `Due.toDateString` 을 쓰게 고친다(동작은 같다 — 시드 데이터의 마감일 문자열). |

## 2. 미구현 — (안) · (신규) 표시가 붙은 2차 계획

설계 문서가 2차 계획이라고 표시한 항목이다. 불일치가 아니라 아직 만들지 않은 것이라 따로 모았다.

- (신규) 표시는 아래 9건이다.
- (안) 표시는 `docs/design/` · `docs/analysis/` · `docs/diagrams/*.mmd` 어디에도 없다.

「설계가 정한 모듈」은 아키텍처 설계서 3절에서 그 기능의 관련 요구사항을 맡은 모듈이다.

| 항목 | 문서 근거 | 코드 근거(파일:줄) | 설계가 정한 모듈 |
|---|---|---|---|
| 사원 목록(신규) 모듈 | `docs/design/아키텍처설계서.md:35`, 의존으로 `:32` | 없음 — `src/main/java/tomato/` 아래 패키지는 comments · files · notify · server · tasks 뿐이다 | 사원 목록(신규) — 패키지 위치는 미결(Q-19) |
| 데이터베이스 접근(신규) 모듈 · 데이터베이스(신규) | `docs/design/아키텍처설계서.md:36`, 의존으로 `:32` · `:34` · `:35`, `docs/diagrams/아키텍처구조도.mmd` | 없음 — `build.gradle:20-24` 에 SQLite 의존성이 없고 저장은 static 메모리 목록이다(`J/tasks/TaskService.java:12` · `J/comments/CommentService.java:9`) | 데이터베이스 접근(신규) — 패키지 위치는 미결(Q-19), 접근 방법은 미결(Q-18) |
| FN-005 담당자 지정(신규) | `docs/design/기능정의서.md:28` | 없음 — `J/tasks/Task.java:10-14` 의 `Task` 에 담당자가 없다 | `tasks` · 사원 목록(신규) · `server` · `web/` |
| FN-006 담당자별 목록 거르기(신규) | `docs/design/기능정의서.md:29` | 없음 — `J/tasks/TasksController.java:21-25` · `J/tasks/TaskService.java:50-52` 는 조건 없이 전체를 준다 | `tasks` · `web/` |
| FN-007 사원 목록 조회(신규) | `docs/design/기능정의서.md:30` | 없음 | 사원 목록(신규) · `server` · `web/` |
| FN-008 사원 목록 등록(신규) | `docs/design/기능정의서.md:31` | 없음 | 사원 목록(신규) |
| FN-009 댓글 작성(신규) | `docs/design/기능정의서.md:32` | 일부 있음 — 메서드는 `J/comments/CommentService.java:15`. 컨트롤러 · 화면 · 요청 헤더 처리는 없다 | `comments` · `server` · `web/` |
| FN-010 댓글 조회(신규) | `docs/design/기능정의서.md:33` | 일부 있음 — 메서드는 `J/comments/CommentService.java:24`. 컨트롤러 · 화면은 없다 | `comments` · `web/` |
| FN-011 댓글 삭제(신규) | `docs/design/기능정의서.md:34` | 없음 — `J/comments/Comment.java:7` 에 삭제 표시 항목이 없다 | `comments` · `web/` |

상위 기능 「담당자 · 사원 목록(신규)」(`docs/design/기능정의서.md:28-31`, `docs/diagrams/기능차트.mmd`)은 FN-005 ~ FN-008 로 이미 세었다.

## 3. 대조해서 같았던 것

- 모듈 의존: 설계서 3절의 `tasks → notify` · `notify → tasks` · `comments → tasks` 는 `docs/architecture/graph.txt:2-5` 와 같다. `server` 의 의존(`:31` — `tasks`, `notify`)은 `J/server/Seed.java:4-5` · `J/server/TomatoApplication.java:7` 과 같다.
- 현행 구조(설계서 1절): static 메모리 목록 저장, 첨부 본문만 `data/uploads/`, 화면의 `/api` 프록시, 목록 응답(`TaskView`)이 남은 날 수 · 「기한 지남」을 계산해 주는 것은 코드와 같다(`J/files/UploadService.java:13`, `web/vite.config.ts`, `J/tasks/TaskView.java:17-18`).
- 기능 FN-001 ~ FN-004 · FN-013 · FN-014 의 처리 규칙은 코드와 같다(`J/tasks/TaskService.java:20-22` · `:29-42` · `:50-52`, `J/tasks/Due.java:45-47`, `J/tasks/TaskView.java:18`, `web/src/App.tsx:73`, `J/notify/NotifyService.java:44-55` · `:69-76`).
