# 구성도

> graph.sh 출력 근거로 만든 문서. 직접 고치지 말고 `/arch-map` 을 다시 실행한다.
> 만든 시점의 출력 원본은 [graph.txt](graph.txt) 에 있다.

## 구성도

`graph.sh --mermaid` 출력 그대로다. 빨간 선은 순환 의존에 든 화살표다.

```mermaid
%% graph.sh --mermaid 출력 — 현행 모듈 의존. 같은 코드면 같은 그림, 빨간 선 = 순환 의존
flowchart LR
  comments[comments]
  files[files]
  notify[notify]
  tasks[tasks]
  comments --> tasks
  notify --> tasks
  tasks --> notify
  linkStyle 1,2 stroke:#d33,stroke-width:3px
```

의존 (모듈 → 의존하는 모듈) — graph.sh 출력 줄 그대로:

```
comments → tasks
files → (없음)
notify → tasks
tasks → notify
```

## 모듈 목록

graph.sh 는 `src/main/java/tomato/` 바로 아래 패키지를 모듈로 본다. 다만 `server` 는 조립(시작 · 시드 · 로그)을 맡아 모듈로 세지 않는다. 그래서 아래 4개만 나온다. `server` 패키지와 `web/`(화면)은 이 그래프에 들어 있지 않다.

| 모듈 | 맡는 일 | 명세서 |
|---|---|---|
| comments | 할 일에 다는 댓글 저장 · 조회 | [modules/comments.md](modules/comments.md) |
| files | 할 일 첨부파일 저장 · 조회 | [modules/files.md](modules/files.md) |
| notify | 마감 알림 · 기한 지남 · 상태 변경 메일 | [modules/notify.md](modules/notify.md) |
| tasks | 할 일 저장 · 상태 변경 · 마감일 판정 | [modules/tasks.md](modules/tasks.md) |

## 순환 의존

graph.sh 출력 줄 그대로:

```
순환 1: notify → tasks → notify
```

순환을 이루는 import 위치(graph.sh 근거 줄 그대로):

```
notify → tasks  src/main/java/tomato/notify/NotifyController.java:12, src/main/java/tomato/notify/NotifyController.java:13, src/main/java/tomato/notify/NotifyController.java:14, src/main/java/tomato/notify/NotifyService.java:6, src/main/java/tomato/notify/NotifyService.java:7, src/main/java/tomato/notify/NotifyService.java:8
tasks → notify  src/main/java/tomato/tasks/TaskService.java:5
```

- `notify → tasks` — 알림 대상을 고르려고 할 일 목록(`TaskService`)과 `Task`, 마감일 판정(`Due`)을 가져온다(`NotifyService.java:6-8`, `NotifyController.java:12-14`).
- `tasks → notify` — 상태가 바뀌면 `NotifyService.notifyStatusChange` 를 불러 메일을 보낸다(`TaskService.java:5`).

## 근거

import 문 위치(파일:줄) — graph.sh 출력 줄 그대로:

```
comments → tasks  src/main/java/tomato/comments/CommentService.java:5
notify → tasks  src/main/java/tomato/notify/NotifyController.java:12, src/main/java/tomato/notify/NotifyController.java:13, src/main/java/tomato/notify/NotifyController.java:14, src/main/java/tomato/notify/NotifyService.java:6, src/main/java/tomato/notify/NotifyService.java:7, src/main/java/tomato/notify/NotifyService.java:8
tasks → notify  src/main/java/tomato/tasks/TaskService.java:5
```

외부 패키지는 [dependencies.md](dependencies.md) 에 있다.
