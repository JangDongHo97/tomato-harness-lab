# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

사내 「할 일 게시판」 — 클로드 코드 기반 개발 자동화 실습 저장소. Java 21 · Spring Boot 4.2 API(Gradle 래퍼) + React 19(Vite) 화면.

## 명령

```bash
npm install          # 화면(web) 패키지 — 처음 1번
npm run dev          # API(3000, ./gradlew bootRun) + 화면(5173) 동시 실행
./gradlew bootRun    # API 만
npm run dev:web      # 화면만
./gradlew test       # src/test/java 전체 (Windows: gradlew.bat test)
./gradlew compileJava compileTestJava   # 컴파일만 (린터 없음)
npm run build:web    # web/dist 로 빌드

./gradlew test --tests 'tomato.DueTest'                      # 테스트 클래스 1개
./gradlew test --tests 'tomato.DueTest.yesterdayIsOverdue'   # 테스트 1개 (@DisplayName 이 아니라 메서드 이름)
```

## 항상 지킬 규칙

- 코드 주석 · 테스트 이름(`@DisplayName`) · 오류 메시지 · 커밋 메시지는 한국어로 쓴다.
- 마감일은 `'YYYY-MM-DD'` 문자열로 저장하고, 판정은 로컬 시간대 기준이다.
- 상태는 `todo` · `doing` · `done` 3개뿐이다.
- 문서와 코드가 다르면 조용히 한쪽에 맞추지 말고 어느 쪽이 맞는지 먼저 확인한다.

## 상세 문서

- 구조 — 모듈(패키지), 메모리 저장소, 서버·화면 공용 코드, 오류 처리, 환경 변수: @docs/architecture.md
- 테스트 작성 규칙: @docs/testing.md
- 알림 메일 — outbox, 수동 실행, 끄는 법: @docs/notify.md
