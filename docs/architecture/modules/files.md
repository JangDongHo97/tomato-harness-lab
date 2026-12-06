# files 모듈 명세서

> graph.sh 출력 근거로 만든 문서. 직접 고치지 말고 `/arch-map` 을 다시 실행한다.

## 맡는 일

할 일 첨부파일을 저장하고 목록을 돌려준다. 본문을 base64 문자열로 받아 `data/uploads/` 에 쓰고, 첨부 목록은 static 메모리 목록에 둔다 — `src/main/java/tomato/files/UploadService.java`
`POST · GET /api/tasks/{id}/files` 컨트롤러(`FilesController`)를 둔다 — `src/main/java/tomato/files/FilesController.java`

## 의존

```
files → (없음)
```

## 의존받음

(없음 — graph.sh 출력에 `… → files` 줄이 없다)

## 규칙

- 다른 모듈을 import 하지 않는다. 지금처럼 독립으로 둔다 — `UploadService.java`, `FilesController.java`
- 저장 폴더는 클래스가 처음 쓰일 때 static 블록이 만든다(`Files.createDirectories`) — `UploadService.java:15-21`. 이 블록을 빼면 폴더가 없는 서버에서 저장이 실패한다.
- 저장 파일 이름은 `<할 일 id>-<파일 이름>` 이다. 경로 구분자를 떼어 내는 `basename` 을 빼지 않는다 — `UploadService.java:31`, `UploadService.java:48-51`
- 입력 오류는 400 `{ "error": … }` 로 답하고, 메시지는 한국어로 쓴다 — `FilesController.java:26`
