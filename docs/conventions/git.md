# Git 규칙 — 할 일 게시판 팀

브랜치 모델은 `main` · `develop` 상시 브랜치 2개와 `feature/<이름>` 작업 브랜치다.

## 브랜치

- 작업은 `develop` 에서 `feature/<이름>` 브랜치를 만들어 한다. 예: `feature/work-6` · `feature/assignee`
- `main` · `develop` 에는 직접 커밋하지 않는다. 변경은 PR 로만 들어간다.
- 머지된 feature 브랜치는 지운다.

## 커밋

- 형식: `type(scope): 설명` — 설명은 한국어 한 줄, 마침표 없이.
- type: `feat`(기능) · `fix`(버그 수정) · `refactor`(동작이 바뀌지 않는 구조 변경) · `test`(테스트) · `docs`(문서) · `chore`(설정 · 도구)
- scope: `tasks` · `notify` · `comments` · `files` · `server` · `docs` · `web` · `test` — 바뀐 파일이 가장 많은 것 하나를 고른다. 세는 법: `src/main/java/tomato/<모듈>/` 은 그 모듈, `src/test/java/` 는 `test`, 그 밖의 경로는 맨 위 폴더(`docs` · `web`), 저장소 맨 위의 파일(`build.gradle` · `README.md` 등)은 세지 않는다. 설정 파일(`.claude/` · `.github/`)만 바뀌면 scope 를 생략한다.
- 예: `fix(tasks): 오늘 마감인 할 일이 기한 지남으로 표시되는 문제 수정`

## PR

- 방향: `feature/<이름>` → `develop`. `main` 으로 가는 PR 은 릴리스 담당자만 연다.
- 크기: 기능 1개 + 그 기능의 테스트 + 문서.
- 설명은 아래 5개 절로 쓴다.
  - 대상 브랜치
  - 무엇을
  - 왜
  - 테스트
  - 위험

## 승인 조건

- `./gradlew test` 통과(CI 의 컴파일 · 테스트 검사 통과).
- 사람 리뷰어 1명 승인. AI 리뷰 코멘트만으로는 머지하지 않는다.
- 리뷰에서 「사람 판단」으로 분류한 코멘트가 모두 해결됨.
