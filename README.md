# 할 일 게시판

팀이 함께 쓰는 사내 할 일 게시판이다. 할 일마다 마감일을 적어 두면 마감 하루 전에 팀 메일로 알림이 간다.

기능: 할 일 · 마감 알림 · 댓글

## 설치 · 실행

Java 21 · Node 22 가 필요하다. API 서버는 Java(Spring Boot · Gradle), 화면은 React(Vite)다.

```bash
npm install      # 화면(web) 패키지
npm run dev      # API http://localhost:3000 · 화면 http://localhost:5173
./gradlew test   # Windows 는 gradlew.bat test
```

메일 서버 계정은 `.env` 에 있다. 서버를 띄우면 오늘 기준 예시 할 일 6개가 들어간다(메모리 저장 — 서버를 끄면 사라진다).

## 할 일 API

| 메서드 | 경로 | 설명 |
|---|---|---|
| GET | /api/tasks | 할 일 목록 |
| POST | /api/tasks | 할 일 저장 — `{ "title": "...", "due": "YYYY-MM-DD" }` |
| PATCH | /api/tasks/{id}/status | 상태 변경 — `{ "status": "doing" }` |

필드: `id` · `title` · `due` · `status`. 상태는 `todo`(할 일) · `doing`(진행 중) · `done`(완료).

## 마감 알림

매일 아침 마감 알림 메일과 「기한 지남」 메일을 팀 메일(`TEAM_MAIL`)로 보낸다. 미리 보기는 `GET /api/notify/preview?date=YYYY-MM-DD`, 지금 보내기는 `POST /api/notify/run`.

알림을 끄려면 `.env` 의 `NOTIFY_ENABLED` 를 `false` 로 바꾸고 서버를 다시 띄운다. 상태 변경 알림도 함께 꺼진다.

## 상태가 3개인 이유

처음에는 「보류」 상태도 있었지만 보류한 할 일이 쌓이기만 하고 아무도 보지 않아 0.2 에서 뺐다. 지금은 할 일 · 진행 중 · 완료 3개만 쓴다.

## 0.3 에서 바뀐 것

- 「기한 지남」 메일 추가
- 목록 화면에 「기한 지남」 표시 추가

## 설계

모듈은 3개다.

| 모듈 | 맡는 일 |
|---|---|
| tasks | 할 일 저장 · 상태 변경 · 마감일 판정 |
| notify | 마감 알림 · 기한 지남 · 상태 변경 메일 |
| comments | 할 일 댓글 |

의존 방향 (`bash .claude/skills/arch-map/scripts/graph.sh` 출력 줄 그대로):

```
comments → tasks
files → (없음)
notify → tasks
tasks → notify

순환 1: notify → tasks → notify
```

## 할 일 규칙

- 제목은 1~100자다. 빈 제목과 101자 이상인 제목은 저장하지 않는다.
- 마감일은 YYYY-MM-DD 로 저장한다. 마감일 당일까지는 「기한 지남」이 아니다 — 마감일 다음 날부터 「기한 지남」이다.
- 상태는 todo(할 일) · doing(진행 중) · done(완료) 3개다.
