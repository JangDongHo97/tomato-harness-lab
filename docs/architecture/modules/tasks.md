# tasks 모듈 명세서

> graph.sh 출력 근거로 만든 문서. 직접 고치지 말고 `/arch-map` 을 다시 실행한다.

## 맡는 일

할 일을 static 메모리 목록에 저장하고 상태를 바꾼다 — `src/main/java/tomato/tasks/TaskService.java`
마감일 판정(남은 날 수 · 기한 지남)과 날짜 문자열 변환을 맡는다 — `src/main/java/tomato/tasks/Due.java`
목록 조회 · 등록 · 상태 변경 컨트롤러(`TasksController`)와 목록 응답(`TaskView` — `daysLeft` · `overdue`)을 둔다 — `src/main/java/tomato/tasks/TasksController.java`, `src/main/java/tomato/tasks/TaskView.java`

## 의존

```
tasks → notify — 순환
```

## 의존받음

```
comments → tasks
notify → tasks
```

## 규칙

- `notify` 와 서로 import 하는 순환(`순환 1: notify → tasks → notify`)에 들어 있다. 두 모듈 사이에 import 를 더할 때는 순환이 넓어지지 않는지 `graph.sh` 로 다시 확인한다.
- 상태는 `todo` · `doing` · `done` 3개뿐이다 — `TaskService.java:10`
- 상태 변경 메일은 상태가 실제로 바뀐 때만 보낸다 — `TaskService.java:39-41`
- 입력 오류는 `ValidationError` 를 던지고 컨트롤러가 400 `{ "error": … }` 로 바꾼다 — `TaskService.java:21`, `TasksController.java:42-45`
- 마감일은 `'YYYY-MM-DD'` 문자열로 저장하고 로컬 시간대 기준으로 판정한다 — `Due.java`
- 날짜 문자열(`YYYY-MM-DD`) 변환은 `Due.toDateString` 한 곳에서만 한다. 다른 패키지(`server` 포함)도 이 메서드를 쓴다 — `Due.java:16-18`, `docs/conventions/structure.md`
- 화면(`web/`)은 마감일을 판정하지 않는다. `TaskView` 가 계산한 `daysLeft` · `overdue` 를 보여 준다 — `TaskView.java:17-18`
