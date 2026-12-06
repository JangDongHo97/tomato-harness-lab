package tomato;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import tomato.tasks.Due;

@DisplayName("기한 지남")
class DueTest {

    final LocalDateTime morning = LocalDateTime.of(2026, 12, 7, 9, 0); // 2026-12-07 09:00

    @Test
    @DisplayName("마감일이 어제면 기한 지남")
    void yesterdayIsOverdue() {
        assertTrue(Due.isOverdue("2026-12-06", morning));
    }

    @Test
    @DisplayName("마감일이 내일이면 기한 지남이 아니다")
    void tomorrowIsNotOverdue() {
        assertFalse(Due.isOverdue("2026-12-08", morning));
    }

    // 버그 due-today-overdue 재현 — 마감일 당일은 하루 종일 「기한 지남」이 아니다.
    @Nested
    @DisplayName("기한 지남 — 마감일 당일 경계")
    class DueTodayBoundary {

        final String due = "2026-12-07";

        @Test
        @DisplayName("마감일 전날 23:59 는 기한 지남이 아니다")
        void dayBefore2359() {
            assertFalse(Due.isOverdue(due, LocalDateTime.of(2026, 12, 6, 23, 59)));
        }

        @Test
        @DisplayName("마감일 당일 00:00 은 기한 지남이 아니다")
        void sameDay0000() {
            assertFalse(Due.isOverdue(due, LocalDateTime.of(2026, 12, 7, 0, 0)));
        }

        @Test
        @DisplayName("마감일 당일 09:00 은 기한 지남이 아니다")
        void sameDay0900() {
            assertFalse(Due.isOverdue(due, LocalDateTime.of(2026, 12, 7, 9, 0)));
        }

        @Test
        @DisplayName("마감일 당일 23:59 는 기한 지남이 아니다")
        void sameDay2359() {
            assertFalse(Due.isOverdue(due, LocalDateTime.of(2026, 12, 7, 23, 59)));
        }

        @Test
        @DisplayName("마감일 다음 날 00:00 부터 기한 지남이다")
        void nextDay0000() {
            assertTrue(Due.isOverdue(due, LocalDateTime.of(2026, 12, 8, 0, 0)));
        }
    }
}
