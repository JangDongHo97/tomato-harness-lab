package tomato.tasks;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import java.time.LocalDateTime;

/**
 * 목록 화면용 할 일 — GET /api/tasks 응답에만 쓴다.
 * daysLeft · overdue 는 마감 알림 메일(notify)과 같은 마감일 판정(Due)으로 계산한다.
 */
@JsonPropertyOrder({"id", "title", "due", "status", "daysLeft", "overdue", "assigneeId"})
@JsonInclude(JsonInclude.Include.NON_NULL)
public record TaskView(int id, String title, String due, String status, Integer daysLeft, boolean overdue, Integer assigneeId) {

    public static TaskView of(Task task, LocalDateTime now) {
        boolean hasDue = task.getDue() != null && !task.getDue().isEmpty();
        Integer daysLeft = hasDue ? Due.daysUntilDueOrNull(task.getDue(), now) : null; // 날짜가 아니면 빠진다
        boolean overdue = hasDue && !task.getStatus().equals("done") && Due.isOverdue(task.getDue(), now);
        return new TaskView(task.getId(), task.getTitle(), task.getDue(), task.getStatus(), daysLeft, overdue, task.getAssigneeId());
    }
}
