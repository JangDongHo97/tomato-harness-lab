package tomato;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import tomato.tasks.Task;
import tomato.tasks.TaskService;
import tomato.tasks.TaskView;

// 버그 due-today-overdue 재현 — 보고된 증상 그대로: 오늘 마감인 할 일이 목록에서 「기한 지남」에 뜬다.
// 목록 화면(web/src/App.tsx)은 「기한 지남」 배지를 GET /api/tasks 응답의 overdue 값으로만 그린다.
// 그 값은 TaskView.of(할 일, 지금 시각)가 계산한다. 컨트롤러는 지금 시각을 LocalDateTime.now() 로 정해
// 바꿀 수 없으므로, 같은 계산을 고정 시각으로 부른다.
@DisplayName("목록 화면 「기한 지남」 표시(overdue) — 마감일 당일 경계")
class TaskListTest {

    Task task;

    @BeforeEach
    void setUp() {
        TaskService.resetTasks();
        task = TaskService.createTask("배포 점검", "2026-12-07");
    }

    boolean overdueAt(LocalDateTime now) {
        return TaskView.of(task, now).overdue();
    }

    @Test
    @DisplayName("마감일 전날 23:59 에 열면 기한 지남이 아니다")
    void dayBefore2359() {
        assertFalse(overdueAt(LocalDateTime.of(2026, 12, 6, 23, 59)));
    }

    @Test
    @DisplayName("마감일 당일 09:00 에 열면 기한 지남이 아니다")
    void sameDay0900() {
        assertFalse(overdueAt(LocalDateTime.of(2026, 12, 7, 9, 0)));
    }

    @Test
    @DisplayName("마감일 당일 23:59 에 열면 기한 지남이 아니다")
    void sameDay2359() {
        assertFalse(overdueAt(LocalDateTime.of(2026, 12, 7, 23, 59)));
    }

    @Test
    @DisplayName("마감일 다음 날 00:00 에 열면 기한 지남이다")
    void nextDay0000() {
        assertTrue(overdueAt(LocalDateTime.of(2026, 12, 8, 0, 0)));
    }
}
