package tomato.notify;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import tomato.tasks.Due;
import tomato.tasks.Task;
import tomato.tasks.TaskService;

public final class NotifyService {

    // 마감 알림은 마감 하루 전에 보낸다.
    private static final int REMIND_BEFORE_DAYS = 1;

    private NotifyService() {
    }

    /** 알림을 끄려면 .env 에서 NOTIFY_ENABLED=false */
    public static boolean notifyEnabled() {
        return !"false".equals(Mailer.env("NOTIFY_ENABLED", null));
    }

    /** 오늘 마감 알림을 보낼 할 일인가 */
    public static boolean shouldRemind(Task task, LocalDateTime now) {
        if (task.getStatus().equals("done") || task.getDue() == null || task.getDue().isEmpty()) return false;
        Integer left = Due.daysUntilDueOrNull(task.getDue(), now);
        if (left == null) return false; // 날짜가 아니면 남은 날 수를 셀 수 없다
        return left < REMIND_BEFORE_DAYS && left >= 0;
    }

    /** 마감 알림 메일 */
    public static List<Mail> buildDueReminders(List<Task> tasks, LocalDateTime now) {
        String to = Mailer.mailConfig().to();
        return tasks.stream()
                .filter(t -> shouldRemind(t, now))
                .map(t -> new Mail(
                        to,
                        "[마감 알림] " + t.getTitle(),
                        "「" + t.getTitle() + "」 의 마감일은 " + t.getDue() + " 입니다."))
                .toList();
    }

    /** 「기한 지남」 메일 — 목록 화면의 「기한 지남」 표시와 같은 판정을 쓴다 */
    public static List<Mail> buildOverdueNotices(List<Task> tasks, LocalDateTime now) {
        String to = Mailer.mailConfig().to();
        return tasks.stream()
                .filter(t -> !t.getStatus().equals("done")
                        && t.getDue() != null && !t.getDue().isEmpty()
                        && Due.isOverdue(t.getDue(), now))
                .map(t -> new Mail(
                        to,
                        "[기한 지남] " + t.getTitle(),
                        "「" + t.getTitle() + "」 의 마감일 " + t.getDue() + " 이 지났습니다."))
                .toList();
    }

    /** 매일 아침 1번 — 마감 알림 + 기한 지남 메일을 보낸다 */
    public static List<Mail> runDailyNotify(LocalDateTime now) {
        if (!notifyEnabled()) return List.of();
        List<Task> tasks = TaskService.listTasks();
        List<Mail> mails = new ArrayList<>(buildDueReminders(tasks, now));
        mails.addAll(buildOverdueNotices(tasks, now));
        mails.forEach(Mailer::sendMail);
        System.out.println("[notify] " + Due.toDateString(now) + " 메일 " + mails.size() + "통");
        return mails;
    }

    /** 할 일 상태가 바뀌면 팀에 알린다 (tasks 가 호출) */
    public static void notifyStatusChange(Task task, String before) {
        if (!notifyEnabled()) return;
        String to = Mailer.mailConfig().to();
        Mailer.sendMail(new Mail(
                to,
                "[상태 변경] " + task.getTitle(),
                "「" + task.getTitle() + "」 " + before + " → " + task.getStatus()));
    }
}
