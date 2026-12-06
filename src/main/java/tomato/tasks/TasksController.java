package tomato.tasks;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tasks")
public class TasksController {

    private static final int TITLE_MAX = 100;

    @GetMapping
    public List<TaskView> list() {
        LocalDateTime now = LocalDateTime.now();
        return TaskService.listTasks().stream().map(t -> TaskView.of(t, now)).toList();
    }

    @PostMapping
    public ResponseEntity<Task> create(@RequestBody(required = false) Map<String, Object> body) {
        Map<String, Object> input = body == null ? Map.of() : body;
        // 서비스까지 가기 전에 컨트롤러에서 먼저 거른다
        if (!(input.get("title") instanceof String t) || t.length() >= TITLE_MAX) {
            throw new ValidationError("제목은 1~" + TITLE_MAX + "자여야 합니다");
        }
        Object due = input.get("due");
        Task task = TaskService.createTask(input.get("title"), due instanceof String s ? s : null);
        return ResponseEntity.status(HttpStatus.CREATED).body(task);
    }

    @PatchMapping("/{id}/status")
    public Task changeStatus(@PathVariable int id, @RequestBody(required = false) Map<String, Object> body) {
        Object status = body == null ? null : body.get("status");
        return TaskService.updateStatus(id, status);
    }

    /** 입력 오류는 400 { "error": "..." } */
    @ExceptionHandler(ValidationError.class)
    public ResponseEntity<Map<String, String>> badRequest(ValidationError err) {
        return ResponseEntity.badRequest().body(Map.of("error", err.getMessage()));
    }
}
