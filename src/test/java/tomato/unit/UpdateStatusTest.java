package tomato.unit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import tomato.notify.Mailer;
import tomato.tasks.Task;
import tomato.tasks.TaskService;
import tomato.tasks.ValidationError;

// 케이스 표: docs/tests/update-status.md (UT-016 ~ UT-023)
@DisplayName("updateStatus — 상태 변경")
class UpdateStatusTest {

    private String savedNotifyEnabled;

    // 행마다의 시작 상태 — 할 일 1개(id 1, 상태 todo)를 저장하고, outbox 를 비우고, NOTIFY_ENABLED 는 설정하지 않는다.
    // (알림 설정은 환경 변수 → 시스템 속성 순으로 읽는다. 테스트는 시스템 속성만 지운다.)
    @BeforeEach
    void setUp() {
        savedNotifyEnabled = System.getProperty("NOTIFY_ENABLED");
        System.clearProperty("NOTIFY_ENABLED");
        TaskService.resetTasks();
        Mailer.clearOutbox();
        TaskService.createTask("장보기", "2026-12-10");
    }

    // 테스트가 지운 설정 값을 원래대로 돌려놓는다.
    @AfterEach
    void tearDown() {
        if (savedNotifyEnabled == null) {
            System.clearProperty("NOTIFY_ENABLED");
        } else {
            System.setProperty("NOTIFY_ENABLED", savedNotifyEnabled);
        }
    }

    // 근거: 「상태는 todo(할 일) · doing(진행 중) · done(완료) 3개다.」
    @Test
    @DisplayName("UT-016 상태를 'todo' 로 바꾸면 반환값의 status 가 'todo' 다")
    void ut016() {
        Task task = TaskService.updateStatus(1, "todo");
        assertEquals("todo", task.getStatus());
    }

    // 근거: 「상태는 todo(할 일) · doing(진행 중) · done(완료) 3개다.」
    @Test
    @DisplayName("UT-017 상태를 'doing' 으로 바꾸면 반환값의 status 가 'doing' 이다")
    void ut017() {
        Task task = TaskService.updateStatus(1, "doing");
        assertEquals("doing", task.getStatus());
    }

    // 근거: 「상태는 todo(할 일) · doing(진행 중) · done(완료) 3개다.」
    @Test
    @DisplayName("UT-018 상태를 'done' 으로 바꾸면 반환값의 status 가 'done' 이다")
    void ut018() {
        Task task = TaskService.updateStatus(1, "done");
        assertEquals("done", task.getStatus());
    }

    // 근거: 특성화 — src/main/java/tomato/tasks/TaskService.java:30
    @Test
    @DisplayName("UT-019 목록에 없는 상태 'hold' 는 ValidationError 이고 저장된 status 는 'todo' 그대로다 (특성화)")
    void ut019() {
        assertThrows(ValidationError.class, () -> TaskService.updateStatus(1, "hold"));
        assertEquals("todo", TaskService.getTask(1).getStatus());
    }

    // 근거: 특성화 — src/main/java/tomato/tasks/TaskService.java:34
    @Test
    @DisplayName("UT-020 없는 id 999 의 상태를 'doing' 으로 바꾸면 ValidationError 다 (특성화)")
    void ut020() {
        assertThrows(ValidationError.class, () -> TaskService.updateStatus(999, "doing"));
    }

    // 근거: 특성화 — src/main/java/tomato/tasks/TaskService.java:39
    @Test
    @DisplayName("UT-021 todo 인 할 일을 'doing' 으로 바꾸면 메일 1통을 보낸다 (특성화)")
    void ut021() {
        TaskService.updateStatus(1, "doing");
        assertEquals(1, Mailer.sentMails().size());
    }

    // 근거: 특성화 — src/main/java/tomato/tasks/TaskService.java:39
    @Test
    @DisplayName("UT-022 todo 인 할 일을 같은 'todo' 로 바꾸면 메일을 보내지 않는다 (특성화)")
    void ut022() {
        TaskService.updateStatus(1, "todo");
        assertEquals(0, Mailer.sentMails().size());
    }

    // 근거: 특성화 — src/main/java/tomato/tasks/TaskService.java:38
    @Test
    @DisplayName("UT-023 'done' 으로 바꾼 뒤 'todo' 로 되돌리면 반환값의 status 가 'todo' 다 (특성화)")
    void ut023() {
        TaskService.updateStatus(1, "done");
        Task task = TaskService.updateStatus(1, "todo");
        assertEquals("todo", task.getStatus());
    }
}
