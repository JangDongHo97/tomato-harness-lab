package tomato.tasks;

import java.util.ArrayList;
import java.util.List;
import tomato.notify.NotifyService;

/** 할 일 저장 · 상태 변경. 저장소는 메모리(서버를 끄면 사라진다) */
public final class TaskService {

    private static final List<String> STATUSES = List.of("todo", "doing", "done");

    private static List<Task> tasks = new ArrayList<>();
    private static int nextId = 1;

    private TaskService() {
    }

    /** 할 일 저장 — 담당자 없이 */
    public static Task createTask(Object title, String due) {
        return createTask(title, due, null);
    }

    /** 할 일 저장 */
    public static Task createTask(Object title, String due, Integer assigneeId) {
        if (!(title instanceof String text) || text.length() < 1 || text.length() > 100) {
            throw new ValidationError("제목은 1~100자여야 합니다");
        }
        Task task = new Task(nextId++, text, due, "todo", assigneeId);
        tasks.add(task);
        return task;
    }

    /** 상태 변경 */
    public static Task updateStatus(int id, Object status) {
        if (!STATUSES.contains(status)) {
            throw new ValidationError("상태는 " + String.join(" · ", STATUSES) + " 중 하나여야 합니다");
        }
        Task task = getTask(id);
        if (task == null) {
            throw new ValidationError("할 일 " + id + " 이 없습니다");
        }
        String before = task.getStatus();
        task.setStatus((String) status);
        if (!before.equals(status)) {
            NotifyService.notifyStatusChange(task, before);
        }
        return task;
    }

    public static Task getTask(int id) {
        return tasks.stream().filter(t -> t.getId() == id).findFirst().orElse(null);
    }

    /** 할 일 목록 — 저장한 순서대로 */
    public static List<Task> listTasks() {
        return new ArrayList<>(tasks);
    }

    /** 테스트 · 시드용 — 저장소를 비운다 */
    public static void resetTasks() {
        tasks = new ArrayList<>();
        nextId = 1;
    }
}
