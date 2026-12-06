package tomato;

import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import tomato.server.TomatoApplication;
import tomato.tasks.TaskService;

@SpringBootTest(classes = TomatoApplication.class)
@AutoConfigureMockMvc
@DisplayName("할 일 API")
class ApiTest {

    @Autowired
    MockMvc mvc;

    @BeforeEach
    void setUp() {
        TaskService.resetTasks();
    }

    @Test
    @DisplayName("POST /api/tasks 로 저장하고 GET 으로 본다")
    void createAndList() throws Exception {
        mvc.perform(post("/api/tasks").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\": \"보고서 쓰기\", \"due\": \"2026-12-10\"}"))
                .andExpect(status().isCreated());
        mvc.perform(get("/api/tasks"))
                .andExpect(jsonPath("$[*].title", hasItem("보고서 쓰기")));
    }

    @Test
    @DisplayName("없는 상태 값이면 400")
    void unknownStatus() throws Exception {
        String created = mvc.perform(post("/api/tasks").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\": \"보고서 쓰기\", \"due\": \"2026-12-10\"}"))
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        int id = JsonPath.read(created, "$.id");
        mvc.perform(patch("/api/tasks/" + id + "/status").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\": \"paused\"}"))
                .andExpect(status().isBadRequest());
    }
}
