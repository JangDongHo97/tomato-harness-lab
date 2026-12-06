package tomato.notify;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import tomato.tasks.Due;
import tomato.tasks.Task;
import tomato.tasks.TaskService;

@RestController
@RequestMapping("/api/notify")
public class NotifyController {

    /** 보내지 않고 미리 보기 — ?date=YYYY-MM-DD 로 그날 아침 기준 */
    @GetMapping("/preview")
    public Map<String, List<Mail>> preview(@RequestParam(required = false) String date) {
        LocalDateTime day = date != null ? Due.parseDate(date) : LocalDateTime.now();
        LocalDateTime now = day.toLocalDate().atTime(9, 0);
        List<Task> tasks = TaskService.listTasks();
        Map<String, List<Mail>> result = new LinkedHashMap<>();
        result.put("reminders", NotifyService.buildDueReminders(tasks, now));
        result.put("overdue", NotifyService.buildOverdueNotices(tasks, now));
        return result;
    }

    /** 지금 보내기 (원래는 매일 아침 스케줄러가 호출) */
    @PostMapping("/run")
    public List<Mail> run() {
        return NotifyService.runDailyNotify(LocalDateTime.now());
    }
}
