# 테스트

실행 명령은 CLAUDE.md 에 있다. 여기는 테스트를 쓸 때의 규칙이다. 테스트는 `src/test/java/tomato/` 에 JUnit 5 로 쓴다.

- 저장소가 `static` 메모리 리스트라 테스트끼리 상태가 샌다. `@BeforeEach` 에서 `TaskService.resetTasks()` 로 비우고, 메일을 검증하는 테스트는 `Mailer.clearOutbox()` 도 부른다.
- 날짜 로직은 `LocalDateTime now` 를 인자로 받는다. 테스트는 `LocalDateTime.of(2026, 12, 7, 9, 0)` 처럼 고정 시각을 넘기고, 현재 시각에 기대지 않는다.
- API 테스트는 `@SpringBootTest(classes = TomatoApplication.class)` + `@AutoConfigureMockMvc` 로 `MockMvc` 를 받아 쓴다(포트를 열지 않음).
- 테스트는 `TomatoApplication.main` 을 거치지 않으므로 `.env` 를 읽지 않고, 파일 로그(`ServerLog`)와 `[mail]` 콘솔 출력도 꺼져 있다.
- 테스트 이름은 `@DisplayName("…")` 에 한국어로 쓴다. 메서드 이름은 영어 동사구(`yesterdayIsOverdue`)로 쓴다 — `--tests` 로 하나만 돌릴 때 이 이름을 쓴다.
