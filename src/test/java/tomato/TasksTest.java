package tomato;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import tomato.tasks.Task;
import tomato.tasks.TaskService;

@DisplayName("할 일")
class TasksTest {

    @BeforeEach
    void setUp() {
        TaskService.resetTasks();
    }

    @Test
    @DisplayName("할 일을 저장하면 목록에 나온다")
    void savedTaskIsListed() {
        TaskService.createTask("장보기", "2026-12-10");
        assertEquals(1, TaskService.listTasks().size());
    }

    @Test
    @DisplayName("새 할 일의 상태는 todo 다")
    void newTaskIsTodo() {
        Task task = TaskService.createTask("장보기", "2026-12-10");
        assertEquals("todo", task.getStatus());
    }

    @Test
    @DisplayName("상태를 doing 으로 바꿀 수 있다")
    void canChangeToDoing() {
        Task task = TaskService.createTask("장보기", "2026-12-10");
        assertEquals("doing", TaskService.updateStatus(task.getId(), "doing").getStatus());
    }
}
