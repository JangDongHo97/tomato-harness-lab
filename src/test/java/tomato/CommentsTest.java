package tomato;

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

@SpringBootTest(classes = TomatoApplication.class)
@AutoConfigureMockMvc
@DisplayName("댓글 API")
class CommentsTest {

    @Autowired
    MockMvc mvc;

    @BeforeEach
    void setUp() {
        TaskService.resetTasks();
    }

    @Test
    @DisplayName("댓글을 달면 목록에 나온다")
    void addAndList() throws Exception {
        Task task = TaskService.createTask("배포 준비", "2026-12-10");
        mvc.perform(post("/api/tasks/" + task.getId() + "/comments").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"author\": \"민수\", \"body\": \"체크리스트 올렸어요\"}"))
                .andExpect(status().isCreated());
        mvc.perform(get("/api/tasks/" + task.getId() + "/comments"))
                .andExpect(jsonPath("$").exists());
    }
}
