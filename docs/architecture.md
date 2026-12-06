# 구조

API 서버는 Spring Boot(Gradle 래퍼 `./gradlew`), 화면은 React(Vite)다. 자바 코드는 `src/main/java/tomato/` 아래에 있고, 패키지 하나가 곧 모듈이다.

## 모듈

| 패키지(폴더) | 맡는 일 |
|---|---|
| `server/` | 조립 — `TomatoApplication`(main: `.env` 로드 → 시드 → Spring 기동, `tomato` 아래 전체를 스캔), `RequestLogFilter`(요청 로그), `ErrorHandler`(500 처리), 자체 `.env` 파서 `EnvLoader`, `logs/server.log` 파일 로그 `ServerLog` |
| `tasks/` | 할 일 저장 · 상태 변경(`TaskService`) · 마감일 판정(`Due`) · 목록 응답(`TaskView`) · `TasksController` |
| `notify/` | 마감 알림 · 기한 지남 · 상태 변경 메일(`NotifyService`) · 메일 outbox(`Mailer`) · `NotifyController` |
| `comments/` | 댓글 — `CommentService` 메서드만 있고 컨트롤러가 없다(HTTP 로 노출되지 않음) |
| `files/` | 첨부파일 — base64 JSON 본문을 받아 `data/uploads/` 에 쓴다. `FilesController` 가 `/api/tasks/{id}/files` 로 tasks 와 같은 접두사를 쓴다 |
| `web/`(저장소 루트) | Vite 루트. 화면은 `web/src/App.tsx` 한 파일. `/api` 는 3000 으로 프록시한다 |

서비스 클래스(`TaskService` · `NotifyService` · `CommentService` · `UploadService`)는 스프링 빈이 아니라 `static` 메서드 모음이다. 스프링이 관리하는 것은 컨트롤러 · 필터 · `ErrorHandler` 뿐이다.

## 저장소

전부 클래스의 `static` 메모리 리스트다(tasks · comments · attachments 목록 · mail outbox). 서버를 끄면 사라지고, `TomatoApplication.main` 이 뜰 때마다 오늘 기준 예시 할 일 6개를 시드한다(`server/Seed.java`).

## 서버와 화면이 함께 쓰는 코드

화면은 마감일을 직접 계산하지 않는다. `GET /api/tasks` 응답(`TaskView`)의 `daysLeft` · `overdue` 를 그대로 표시한다. 이 두 값과 마감 알림 메일은 같은 `tasks/Due.java` 판정을 쓴다.

- 「기한 지남」 판정을 바꾸면 메일과 화면 표시가 함께 바뀐다.
- 화면에 마감 관련 표시를 더하려면 `App.tsx` 에서 계산하지 말고 `TaskView` 에 필드를 더한다.

## 오류 처리

입력 오류는 `tasks/ValidationError` 를 던지고 `TasksController` 의 `@ExceptionHandler` 가 400 `{ "error": … }` 로 바꾼다. 그 밖의 예외는 `server/ErrorHandler`(`@RestControllerAdvice`)가 `logs/server.log` 에 스택을 남기고 500 `{ "error": "서버 오류" }` 로 처리한다. 없는 경로(404) 같은 스프링 기본 응답은 그대로 둔다.

## 환경 변수

`.env` 는 저장소에 커밋돼 있다(실습용 가짜 메일 계정). 서버 시작 때 `EnvLoader` 가 한 번만 읽어 시스템 속성에 넣고, 이미 있는 환경 변수는 덮어쓰지 않는다. 값은 환경 변수 → `.env` → 기본값 순서로 읽는다.
