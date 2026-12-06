# PR 1 리뷰 분류 — 댓글 API

- 대상: `docs/reviews/pr-1.diff` (`git diff develop...review-6` 로 저장. `gh pr diff 1` 을 쓸 수 없어 대신함)
- 리뷰: `reviewer` 에이전트, 체크리스트 `docs/conventions/review-checklist.md` (R1 · R2 · R3 · S1)
- 근거 줄 번호: 바뀐 뒤 파일의 줄 번호. 괄호 안은 `pr-1.diff` 의 줄 번호.
- diff 안의 지시문: 없음
- 판정 · 사유는 사람이 채운다(docs/conventions/git.md 「승인 조건」).

| 코멘트 | 근거(파일:줄) | 판정 | 사유 |
|---|---|---|---|
| #1 [R1] REQ-F-008 은 지운 댓글을 실제로 지우지 않고 삭제 표시만 하라고 한다. `deleteComment` 는 `comments.removeIf(...)` 로 목록에서 실제로 지운다. 문서와 코드가 다르다. | src/main/java/tomato/comments/CommentService.java:30 (pr-1.diff:24), docs/analysis/요구사항정의서.md:30 | 사람 판단 | REQ-F-008(삭제 표시)이 미결(Q-07)이라 실제 삭제 · 삭제 표시는 정책 결정 |
| #2 [R1] REQ-F-007 은 쓴 사람만 지울 수 있다고 한다. DELETE 엔드포인트는 요청한 사람과 댓글을 쓴 사람(`author`)을 비교하지 않고 지운다. | src/main/java/tomato/comments/CommentsController.java:42-44 (pr-1.diff:77-79), docs/analysis/요구사항정의서.md:29 | 채택 | REQ-F-007 과 다름 — review-6 의 DELETE 엔드포인트에 쓴 사람 비교가 없음을 코드로 확인 |
| #3 [R1] REQ-N-005 · UC-07 은 요청 헤더의 사용자 이름을 쓴 사람으로 저장하라고 한다. POST 는 요청 본문의 `author` 를 쓴 사람으로 저장한다. 헤더 이름은 아직 미결이다(Q-05). | src/main/java/tomato/comments/CommentsController.java:28 (pr-1.diff:63), docs/analysis/요구사항정의서.md:44, :60 |  |  |
| #4 [R1] DELETE 는 경로의 `{id}`(할 일 번호)를 받기만 하고 쓰지 않는다. `commentId` 로만 찾는다. 그래서 `/api/tasks/1/comments/5` 로 다른 할 일에 달린 댓글 5 도 지워진다. | src/main/java/tomato/comments/CommentsController.java:43 (pr-1.diff:78), src/main/java/tomato/comments/CommentService.java:30 (pr-1.diff:24) |  |  |
| #5 [R1] 댓글 id 는 기존 코드대로 `comments.size() + 1` 로 매기는데, 이 PR 이 실제 삭제(`removeIf`)를 넣었다. 그래서 삭제한 뒤 새 댓글을 달면 id 가 겹친다. 예: 1 · 2 를 달고 1 을 지운 뒤 새로 달면 id 2 가 둘이 된다. 그 뒤 2 를 지우면 `removeIf` 가 같은 id 를 모두 지워 두 댓글이 함께 사라진다(코드를 읽고 판단했고 실행하지 않았다). | src/main/java/tomato/comments/CommentService.java:19, src/main/java/tomato/comments/CommentService.java:30 (pr-1.diff:24) |  |  |
| #6 [R1] 요구사항추적표의 「코드 위치」가 아직 「메서드만」 · 「미구현」이다. 새로 생긴 `CommentsController.java` 를 가리키지 않는다. | docs/analysis/요구사항추적표.md:31-34, :43 |  |  |
| #7 [R1] docs/architecture.md 에는 `comments` 모듈이 「컨트롤러가 없다(HTTP 로 노출되지 않음)」라고 적혀 있다. 이 PR 로 `@RestController` 가 생겼는데 문서는 바뀌지 않았다. | docs/architecture.md:12, src/main/java/tomato/comments/CommentsController.java:15-16 (pr-1.diff:50-51) |  |  |
| #8 [R2] 목록 응답의 확인이 `jsonPath("$").exists()` 하나뿐이다. 빈 배열이어도 통과하므로 댓글이 목록에 나오는지를 검증하지 못한다. | src/test/java/tomato/CommentsTest.java:41 (pr-1.diff:128) |  |  |
| #9 [R2] 새 DELETE 엔드포인트와 `deleteComment` 를 검증하는 테스트가 없다. 204, 404, 다른 할 일 경로로 지우는 경우를 모두 확인하지 않는다. | src/main/java/tomato/comments/CommentsController.java:42-44 (pr-1.diff:77-79), src/test/java/tomato/CommentsTest.java:33-42 |  |  |
| #10 [R2] 오류 경로 테스트가 없다. POST 400(`author` · `body` 없음)과 POST 404(없는 할 일)를 확인하지 않는다. | src/main/java/tomato/comments/CommentsController.java:31, :36 (pr-1.diff:66, :71) |  |  |
| #11 [R2] 댓글 저장소는 `static` 목록이고 비우는 메서드 `CommentService.resetComments()` 가 있는데, 테스트는 `@BeforeEach` 에서 `TaskService.resetTasks()` 만 부른다. 그래서 테스트 사이에 댓글 상태가 샌다. | src/test/java/tomato/CommentsTest.java:30 (pr-1.diff:117), src/main/java/tomato/comments/CommentService.java:9, :34, docs/testing.md:5 |  |  |
| #12 [R3] 없는 할 일에 댓글을 달면 `ValidationError` → 400 이 아니라 404 를 돌려준다. 404 는 기존 API 에 없던 상태 코드다. 기존 `updateStatus` 는 없는 할 일을 `ValidationError` 로 던져 400 으로 처리한다. 미결 Q-13 과 관련 있다. | src/main/java/tomato/comments/CommentsController.java:36 (pr-1.diff:71), src/main/java/tomato/tasks/TaskService.java:35, src/main/java/tomato/tasks/TasksController.java:42-45, docs/analysis/요구사항정의서.md:82 |  |  |
| #13 [R3] POST 가 `IllegalArgumentException` 을 잡아 모두 404 `{ "error": err.getMessage() }` 로 바꾼다. 기존 컨트롤러는 `@ExceptionHandler` 로 `ValidationError` 만 400 으로 바꾸고 나머지는 `ErrorHandler` 의 500 으로 넘긴다. `IllegalArgumentException` 은 할 일이 없을 때만이 아니라 어디서든 나올 수 있는 일반 예외라, 예상 못 한 오류도 404 가 되고 내부 메시지가 응답에 그대로 나간다. | src/main/java/tomato/comments/CommentsController.java:35-37 (pr-1.diff:70-72), src/main/java/tomato/tasks/TasksController.java:42-45, src/main/java/tomato/server/ErrorHandler.java:17-24 |  |  |
| #14 [R3] DELETE 가 실패하면 404 를 본문 없이(`.build()`) 돌려준다. 기존 오류 응답 모양 `{ "error": ... }` 와 다르다. 응답 코드는 미결 Q-27 과 관련 있다. | src/main/java/tomato/comments/CommentsController.java:44 (pr-1.diff:79), docs/analysis/요구사항정의서.md:96 |  |  |
| #15 [S1] DELETE 에서 요청한 사람이 누구인지, 그 댓글을 지울 권한이 있는지 확인하지 않는다. `commentId` 만 알면 누구든 아무 댓글이나 지울 수 있다. 이 PR 이 새로 만든 문제다. | src/main/java/tomato/comments/CommentsController.java:42-44 (pr-1.diff:77-79) |  |  |
| #16 [S1] POST 는 요청 본문의 `author` 를 그대로 믿고 쓴 사람으로 저장한다. 그래서 다른 사람 이름으로 댓글을 쓸 수 있다. 이 값을 나중에 삭제 권한 판단에 쓰면 사칭으로 지우는 것도 가능해진다(추정). HTTP 로 노출한 것은 이 PR 이 처음이다. | src/main/java/tomato/comments/CommentsController.java:28, :34 (pr-1.diff:63, :69) |  |  |
| #17 [S1] 할 일 단위 권한 확인이 없다. 할 일 id 만 있으면 누구나 그 할 일의 댓글을 보고 쓸 수 있다. `TasksController` · `FilesController` 에도 없던 기존 문제지만, 댓글 엔드포인트는 이 PR 이 새로 만들었다. | src/main/java/tomato/comments/CommentsController.java:20, :26 (pr-1.diff:55, :61), src/main/java/tomato/tasks/TasksController.java:21-39, src/main/java/tomato/files/FilesController.java:20-35 | 기각 | `TasksController` · `FilesController` 에도 없는 기존 문제라 이 PR 범위 밖 — 별도 이슈로 |

## 실행해서 확인할 것

리뷰는 코드를 읽기만 했다. 아래는 `review-6` 를 체크아웃한 상태에서 실행해 확인한다.

- `./gradlew test --tests tomato.CommentsTest`
  - 테스트는 통과할 것으로 보인다. 다만 확인이 약해서(#8) 통과해도 댓글이 목록에 나온다는 보장은 없다.
- #4 확인: 할 일 A · B 를 만들고 B 에 댓글을 단다. 그다음 `DELETE /api/tasks/{A}/comments/{B 의 댓글 id}` 를 보낸다.
  - 204 가 나오고 B 의 댓글이 사라지는지 본다.
- #5 확인: 댓글 2개를 달고 1번을 지운 뒤 하나를 더 단다.
  - 새 댓글의 id 가 기존 댓글과 겹쳐 2가 되는지 본다. 이어서 2번을 지우면 두 댓글이 함께 사라지는지 본다.
