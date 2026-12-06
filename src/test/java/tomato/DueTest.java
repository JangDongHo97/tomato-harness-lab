package tomato;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import org.junit.jupiter.api.DisplayName;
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
}
