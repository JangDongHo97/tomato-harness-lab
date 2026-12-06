package tomato;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import tomato.tasks.Task;
import tomato.tasks.TaskService;

@DisplayName("제목 공백 제거")
class TrimTest {

    @BeforeEach
    void setUp() {
        TaskService.resetTasks();
    }

    @Test
    @DisplayName("제목 앞뒤 공백을 제거해 저장한다")
    void trimsTitle() {
        Task task = TaskService.createTask("  주간 보고  ", "2026-12-10");
        assertEquals("주간 보고", task.getTitle());
    }
}
