# 리뷰 체크리스트 — 할 일 게시판 팀

PR 리뷰는 아래 항목을 하나씩 확인한다. 항목마다 근거를 `파일:줄` 로 남긴다.
AI 리뷰 결과는 참고용이고, 판정은 사람이 내린다(docs/conventions/git.md 「승인 조건」).

## 리뷰 항목

### R1. 요구사항 문서와 동작이 맞는가

- 바뀐 동작이 `docs/analysis/요구사항정의서.md` 의 해당 요구사항(REQ-…)과 맞는지 본다.
- `docs/analysis/요구사항추적표.md` 의 「코드 위치」가 바뀐 파일을 가리키는지 본다.
- CLAUDE.md 「항상 지킬 규칙」(마감일 `'YYYY-MM-DD'` · 로컬 시간대 판정 · 상태 `todo`/`doing`/`done` 3개)을 어기지 않는지 본다.
- 문서와 코드가 다르면 어느 쪽이 맞다고 정하지 말고 불일치로 적는다.

### R2. 바뀐 동작마다 테스트가 있는가

- 동작이 바뀐 메서드 · 엔드포인트마다 그 동작을 검증하는 테스트가 diff 안이나 `src/test/java/` 에 있는지 본다.
- 테스트가 docs/testing.md 규칙(`@BeforeEach` 에서 `TaskService.resetTasks()` · 메일은 `Mailer.clearOutbox()` · 고정 `LocalDateTime now` · `@SpringBootTest` + `MockMvc`)을 따르는지 본다. 모듈마다 있는 비우는 메서드(예: `CommentService.resetComments()`)를 부르는지도 본다.
- 정상 경로만 있고 오류 경로(400 등) 테스트가 없으면 적는다.

### R3. 오류 응답이 기존 API 와 같은 방식인가

- 입력 오류는 서비스가 `ValidationError`(`src/main/java/tomato/tasks/ValidationError.java`)를 던지고 컨트롤러의 `@ExceptionHandler` 가 400 `{ "error": ... }` 로 바꾸는지 본다(docs/architecture.md 「오류 처리」). 그 밖의 예외는 `server/ErrorHandler.java` 가 500 으로 처리한다.
- 새 상태 코드 · 새 응답 모양(`{ "message": ... }`, 문자열 본문, 본문 없는 오류 응답, 스프링 기본 오류 본문 등)을 만들지 않는지 본다.
- `catch (Exception e)` 처럼 예외를 종류와 상관없이 잡아 다른 응답으로 바꾸지 않는지 본다.
- 오류 메시지가 한국어인지 본다.

## 보안 항목

### S1. 요청한 사람에게 그 작업을 할 권한이 있는지 확인하는가

- 조회 · 수정 · 삭제 · 첨부 · 상태 변경 같은 작업에서 요청한 사람이 누구인지, 그 대상에 대해 작업할 권한이 있는지 확인하는 코드가 있는지 본다.
- 요청 본문 · 쿼리로 넘어온 사용자 id 나 담당자 값을 그대로 믿고 권한 판단에 쓰지 않는지 본다.
- 권한 확인이 없으면 「없음」으로 적고, 기존 코드에도 없던 것인지(기존 문제) 이 PR 이 새로 만든 것인지 구분한다.
