package tomato.unit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import tomato.tasks.Task;
import tomato.tasks.TaskService;
import tomato.tasks.ValidationError;

// 케이스 표: docs/tests/create-task.md
// 입력에 적지 않은 값은 유효 대표값이다 — 제목 "장보기", 마감일 "2026-12-10".
// 「거절」은 ValidationError 를 던지고 TaskService.listTasks() 가 0건인 것이다.
@DisplayName("createTask — 할 일 저장")
class CreateTaskTest {

    @BeforeEach
    void setUp() {
        TaskService.resetTasks();
    }

    // 「제목은 1~100자다.」
    @Test
    @DisplayName("UT-001 제목 '가' 50자는 저장되고 반환값의 title 이 입력과 같으며 목록이 1건이다")
    void ut001() {
        String title = "가".repeat(50);
        Task task = TaskService.createTask(title, "2026-12-10");
        assertEquals(title, task.getTitle());
        assertEquals(1, TaskService.listTasks().size());
    }

    // 「빈 제목과 101자 이상인 제목은 저장하지 않는다.」
    @Test
    @DisplayName("UT-002 제목 '' (0자)는 ValidationError 로 거절되고 목록이 0건이다")
    void ut002() {
        assertThrows(ValidationError.class, () -> TaskService.createTask("", "2026-12-10"));
        assertEquals(0, TaskService.listTasks().size());
    }

    // 「빈 제목과 101자 이상인 제목은 저장하지 않는다.」
    @Test
    @DisplayName("UT-003 제목 '가' 150자는 ValidationError 로 거절되고 목록이 0건이다")
    void ut003() {
        assertThrows(ValidationError.class, () -> TaskService.createTask("가".repeat(150), "2026-12-10"));
        assertEquals(0, TaskService.listTasks().size());
    }

    // 「제목은 1~100자다.」
    @Test
    @DisplayName("UT-004 제목 '가' 1자는 저장되고 목록이 1건이다")
    void ut004() {
        TaskService.createTask("가".repeat(1), "2026-12-10");
        assertEquals(1, TaskService.listTasks().size());
    }

    // 「제목은 1~100자다.」
    @Test
    @DisplayName("UT-005 제목 '가' 2자는 저장되고 목록이 1건이다")
    void ut005() {
        TaskService.createTask("가".repeat(2), "2026-12-10");
        assertEquals(1, TaskService.listTasks().size());
    }

    // 「제목은 1~100자다.」
    @Test
    @DisplayName("UT-006 제목 '가' 99자는 저장되고 목록이 1건이다")
    void ut006() {
        TaskService.createTask("가".repeat(99), "2026-12-10");
        assertEquals(1, TaskService.listTasks().size());
    }

    // 「제목은 1~100자다.」
    @Test
    @DisplayName("UT-007 제목 '가' 100자는 저장되고 목록이 1건이다")
    void ut007() {
        TaskService.createTask("가".repeat(100), "2026-12-10");
        assertEquals(1, TaskService.listTasks().size());
    }

    // 「빈 제목과 101자 이상인 제목은 저장하지 않는다.」
    @Test
    @DisplayName("UT-008 제목 '가' 101자는 ValidationError 로 거절되고 목록이 0건이다")
    void ut008() {
        assertThrows(ValidationError.class, () -> TaskService.createTask("가".repeat(101), "2026-12-10"));
        assertEquals(0, TaskService.listTasks().size());
    }

    // 특성화 — src/main/java/tomato/tasks/TaskService.java:20
    @Test
    @DisplayName("UT-009 제목 없이 마감일만 넘기면 ValidationError 로 거절되고 목록이 0건이다 (특성화)")
    void ut009() {
        // 제목 없음 = API 요청 본문에 title 이 없을 때 서비스가 받는 값(null)
        assertThrows(ValidationError.class, () -> TaskService.createTask(null, "2026-12-10"));
        assertEquals(0, TaskService.listTasks().size());
    }

    // 특성화 — src/main/java/tomato/tasks/TaskService.java:20
    @Test
    @DisplayName("UT-011 제목 '😀' 51개(length 102)는 ValidationError 로 거절되고 목록이 0건이다 (특성화)")
    void ut011() {
        assertThrows(ValidationError.class, () -> TaskService.createTask("😀".repeat(51), "2026-12-10"));
        assertEquals(0, TaskService.listTasks().size());
    }

    // 「마감일은 YYYY-MM-DD 로 저장한다.」
    @Test
    @DisplayName("UT-012 마감일 '2026-12-10' 은 저장되고 반환값의 due 가 '2026-12-10' 이다")
    void ut012() {
        Task task = TaskService.createTask("장보기", "2026-12-10");
        assertEquals("2026-12-10", task.getDue());
    }

    // 특성화 — src/main/java/tomato/tasks/TaskService.java:23
    @Test
    @DisplayName("UT-013 마감일 없이 제목만 넘기면 저장되고 반환값의 due 가 null 이다 (특성화)")
    void ut013() {
        Task task = TaskService.createTask("장보기", null);
        assertNull(task.getDue());
    }

    // 특성화 — src/main/java/tomato/tasks/TaskService.java:23
    @Test
    @DisplayName("UT-014 마감일 '2026/12/10' 은 저장되고 반환값의 due 가 '2026/12/10' 그대로다 (특성화)")
    void ut014() {
        Task task = TaskService.createTask("장보기", "2026/12/10");
        assertEquals("2026/12/10", task.getDue());
    }

    // 특성화 — src/main/java/tomato/tasks/TaskService.java:23
    @Test
    @DisplayName("UT-015 마감일 '2026-02-30' 은 저장되고 반환값의 due 가 '2026-02-30' 그대로다 (특성화)")
    void ut015() {
        Task task = TaskService.createTask("장보기", "2026-02-30");
        assertEquals("2026-02-30", task.getDue());
    }
}
