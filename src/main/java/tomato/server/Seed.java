package tomato.server;

import java.time.LocalDateTime;
import tomato.tasks.Task;
import tomato.tasks.TaskService;

public final class Seed {

    private Seed() {
    }

    /** 화면에서 바로 볼 수 있게 오늘 기준 예시 할 일을 넣는다 */
    public static void seed(LocalDateTime now) {
        TaskService.createTask("분기 보고서 초안", Dates.addDaysString(now, 5));
        TaskService.createTask("팀 위키 목차 정리", null);
        TaskService.createTask("고객 문의 답변", Dates.addDaysString(now, 1));
        TaskService.createTask("주간 회의록 정리", Dates.addDaysString(now, -1));
        TaskService.createTask("배포 체크리스트 점검", Dates.addDaysString(now, 0));
        Task done = TaskService.createTask("신규 입사자 계정 발급", Dates.addDaysString(now, -2));
        TaskService.updateStatus(done.getId(), "done");
    }
}
