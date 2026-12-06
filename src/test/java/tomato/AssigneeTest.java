package tomato;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import tomato.server.TomatoApplication;
import tomato.tasks.Task;
import tomato.tasks.TaskService;

// 요구사항 「담당자 지정」 — POST /api/tasks { title, due?, assigneeId? }
@SpringBootTest(classes = TomatoApplication.class)
@AutoConfigureMockMvc
@DisplayName("담당자 지정")
class AssigneeTest {

    @Autowired
    MockMvc mvc;

    @BeforeEach
    void setUp() {
        TaskService.resetTasks();
    }

    @Test
    @DisplayName("담당자를 지정해 저장하면 할 일에 assigneeId 가 남는다")
    void savesAssignee() {
        Task task = TaskService.createTask("주간 보고", "2026-12-10", 7);
        assertEquals(7, task.getAssigneeId());
    }

    @Test
    @DisplayName("담당자 없이 저장할 수 있다")
    void withoutAssignee() {
        Task task = TaskService.createTask("주간 보고", null);
        assertNull(task.getAssigneeId());
    }

    @Test
    @DisplayName("POST /api/tasks 가 assigneeId 를 받아 저장하고 GET 에 나온다")
    void apiSavesAssignee() throws Exception {
        mvc.perform(post("/api/tasks").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\": \"주간 보고\", \"assigneeId\": 7}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.assigneeId").value(7));
        mvc.perform(get("/api/tasks"))
                .andExpect(jsonPath("$[0].assigneeId").value(7));
    }
}
