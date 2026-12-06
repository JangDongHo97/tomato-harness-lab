# comments 모듈 명세서

> graph.sh 출력 근거로 만든 문서. 직접 고치지 말고 `/arch-map` 을 다시 실행한다.

## 맡는 일

할 일에 댓글을 달고(`addComment`) 할 일별 댓글을 조회한다(`listComments`). 댓글은 클래스의 static 메모리 목록에 쌓는다. 컨트롤러가 없어 HTTP 로는 노출되지 않는다 — `src/main/java/tomato/comments/CommentService.java`

## 의존

```
comments → tasks
```

## 의존받음

(없음 — graph.sh 출력에 `… → comments` 줄이 없다)

## 규칙

- 할 일이 있는지는 `tasks` 의 `TaskService.getTask` 로 확인한다. 없는 할 일에는 댓글을 달지 않고 `IllegalArgumentException` 을 던진다 — `CommentService.java:16-18`
- `tasks` 는 `import tomato.tasks.<클래스>;` 줄로만 가져온다 — `CommentService.java:5`. `tasks` 가 `comments` 를 import 하게 만들면 순환이 하나 더 생긴다.
- 오류 메시지는 한국어로 쓴다 — `CLAUDE.md`
