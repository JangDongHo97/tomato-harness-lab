package tomato;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import tomato.notify.Mail;
import tomato.notify.Mailer;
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

    // 버그 due-today-overdue 재현 — 마감일 당일에는 「기한 지남」 메일을 만들지 않는다.
    @Nested
    @DisplayName("기한 지남 메일 — 마감일 당일 경계")
    class OverdueNoticeBoundary {

        @BeforeEach
        void setUp() {
            TaskService.resetTasks();
            TaskService.createTask("배포 점검", "2026-12-07");
        }

        List<String> subjects(LocalDateTime now) {
            return NotifyService.buildOverdueNotices(TaskService.listTasks(), now).stream().map(Mail::subject).toList();
        }

        @Test
        @DisplayName("마감일 전날 아침에는 기한 지남 메일이 없다")
        void dayBefore() {
            assertEquals(List.of(), subjects(LocalDateTime.of(2026, 12, 6, 9, 0)));
        }

        @Test
        @DisplayName("마감일 당일 아침에는 기한 지남 메일이 없다")
        void sameDay() {
            assertEquals(List.of(), subjects(LocalDateTime.of(2026, 12, 7, 9, 0)));
        }

        @Test
        @DisplayName("마감일 다음 날 아침에는 기한 지남 메일 1통")
        void nextDay() {
            assertEquals(List.of("[기한 지남] 배포 점검"), subjects(LocalDateTime.of(2026, 12, 8, 9, 0)));
        }
    }

    // 버그 due-today-overdue 재현 — 일일 알림이 마감일 당일에 「기한 지남」 메일을 보내지 않는다.
    // 당일의 [마감 알림] 메일은 이 버그와 별개(Q-11)라 여기서는 [기한 지남] 메일만 본다.
    // POST /api/notify/run 은 이 함수를 LocalDateTime.now() 로 부르기만 한다 — 시각을 고정하려고 함수를 직접 부른다.
    @Nested
    @DisplayName("일일 알림 실행 — 마감일 당일 경계")
    class DailyNotifyBoundary {

        @BeforeEach
        void setUp() {
            TaskService.resetTasks();
            Mailer.clearOutbox();
            TaskService.createTask("배포 점검", "2026-12-07");
        }

        List<String> overdueSent() {
            return Mailer.sentMails().stream().map(Mail::subject).filter(s -> s.startsWith("[기한 지남]")).toList();
        }

        @Test
        @DisplayName("마감일 전날 아침에 돌리면 기한 지남 메일을 보내지 않는다")
        void dayBefore() {
            NotifyService.runDailyNotify(LocalDateTime.of(2026, 12, 6, 9, 0));
            assertEquals(List.of(), overdueSent());
        }

        @Test
        @DisplayName("마감일 당일 아침에 돌리면 기한 지남 메일을 보내지 않는다")
        void sameDay() {
            NotifyService.runDailyNotify(LocalDateTime.of(2026, 12, 7, 9, 0));
            assertEquals(List.of(), overdueSent());
        }

        @Test
        @DisplayName("마감일 다음 날 아침에 돌리면 기한 지남 메일 1통을 보낸다")
        void nextDay() {
            NotifyService.runDailyNotify(LocalDateTime.of(2026, 12, 8, 9, 0));
            assertEquals(List.of("[기한 지남] 배포 점검"), overdueSent());
        }
    }
}
