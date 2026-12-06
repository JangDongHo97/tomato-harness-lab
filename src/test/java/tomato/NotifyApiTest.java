package tomato;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import tomato.notify.Mailer;
import tomato.server.TomatoApplication;
import tomato.tasks.TaskService;

// 버그 due-today-overdue 재현 — 미리 보기는 ?date= 로 준 날 아침 9시 기준이다.
@SpringBootTest(classes = TomatoApplication.class)
@AutoConfigureMockMvc
@DisplayName("GET /api/notify/preview — 마감일 당일 경계")
class NotifyApiTest {

    @Autowired
    MockMvc mvc;

    @BeforeEach
    void setUp() {
        TaskService.resetTasks();
        Mailer.clearOutbox();
        TaskService.createTask("배포 점검", "2026-12-07");
    }

    List<String> overdue(String date) throws Exception {
        String body = mvc.perform(get("/api/notify/preview").param("date", date))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        return JsonPath.read(body, "$.overdue[*].subject");
    }

    @Test
    @DisplayName("마감일 전날을 미리 보면 기한 지남이 없다")
    void dayBefore() throws Exception {
        assertEquals(List.of(), overdue("2026-12-06"));
    }

    @Test
    @DisplayName("마감일 당일을 미리 보면 기한 지남이 없다")
    void sameDay() throws Exception {
        assertEquals(List.of(), overdue("2026-12-07"));
    }

    @Test
    @DisplayName("마감일 다음 날을 미리 보면 기한 지남 1건")
    void nextDay() throws Exception {
        assertEquals(List.of("[기한 지남] 배포 점검"), overdue("2026-12-08"));
    }
}
