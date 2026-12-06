package tomato;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import tomato.notify.Mail;
import tomato.notify.NotifyService;
import tomato.tasks.TaskService;

@DisplayName("기한 지남 메일")
class NotifyTest {

    @BeforeEach
    void setUp() {
        TaskService.resetTasks();
    }

    @Test
    @DisplayName("기한이 지난 할 일마다 메일 1통")
    void oneMailPerOverdueTask() {
        TaskService.createTask("회의록 정리", "2026-12-01");
        List<Mail> mails = NotifyService.buildOverdueNotices(TaskService.listTasks(), LocalDateTime.of(2026, 12, 7, 9, 0));
        assertEquals(1, mails.size());
        assertEquals("[기한 지남] 회의록 정리", mails.get(0).subject());
    }
}
