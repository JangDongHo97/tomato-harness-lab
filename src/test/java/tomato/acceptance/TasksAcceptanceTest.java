// 할 일 등록 · 상태 변경 인수 테스트.
// 근거: docs/tests/인수기준.md — 인수 기준 1행마다 테스트 1개, 이름 앞의 AT-nnn 이 인수ID 다.
// 실제 앱(스프링 컨텍스트 전체)에 MockMvc 로 API 요청을 보내 사용자가 보는 결과(응답 · 목록)로 확인한다.
package tomato.acceptance;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import com.jayway.jsonpath.JsonPath;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.MockMvc;
import tomato.notify.Mailer;
import tomato.server.TomatoApplication;
import tomato.tasks.TaskService;

@SpringBootTest(classes = TomatoApplication.class)
@AutoConfigureMockMvc
@DisplayName("인수 기준 — 할 일 등록 · 상태 변경")
class TasksAcceptanceTest {

    @Autowired
    MockMvc mvc;

    @BeforeEach
    void setUp() {
        // Given 의 「게시판에 할 일이 하나도 없다」에서 시작한다. 상태 변경이 쌓는 메일도 비운다.
        TaskService.resetTasks();
        Mailer.clearOutbox();
    }

    @Nested
    @DisplayName("정상 시나리오")
    class Normal {

        // 관련 요구사항: REQ-F-010
        @Test
        @DisplayName("AT-001 제목과 마감일을 넣어 등록하면 201 과 상태 todo 로 등록되고 목록에 나온다")
        void at001() throws Exception {
            MockHttpServletResponse res = register("{\"title\": \"보고서 쓰기\", \"due\": \"2026-12-10\"}");

            assertEquals(201, res.getStatus());
            Map<String, Object> body = JsonPath.read(text(res), "$");
            assertEquals("보고서 쓰기", body.get("title"));
            assertEquals("2026-12-10", body.get("due"));
            assertEquals("todo", body.get("status"));
            List<Map<String, Object>> list = listOf();
            assertEquals(1, list.size());
            assertEquals("보고서 쓰기", list.get(0).get("title"));
        }

        // 관련 요구사항: REQ-F-010
        @Test
        @DisplayName("AT-002 마감일 없이 등록하면 201 로 등록되고 목록에 나온다")
        void at002() throws Exception {
            MockHttpServletResponse res = register("{\"title\": \"회의실 예약\"}");

            assertEquals(201, res.getStatus());
            List<Map<String, Object>> list = listOf();
            assertEquals(1, list.size());
            assertEquals("회의실 예약", list.get(0).get("title"));
        }

        // 관련 요구사항: REQ-F-010
        @Test
        @DisplayName("AT-003 제목 1자로 등록하면 201 로 등록되고 목록에 나온다")
        void at003() throws Exception {
            MockHttpServletResponse res = register("{\"title\": \"가\", \"due\": \"2026-12-10\"}");

            assertEquals(201, res.getStatus());
            List<Map<String, Object>> list = listOf();
            assertEquals(1, list.size());
            assertEquals("가", list.get(0).get("title"));
        }

        // 관련 요구사항: REQ-F-010
        @Test
        @DisplayName("AT-004 제목 100자로 등록하면 201 로 등록되고 목록에 100자 제목 그대로 나온다")
        void at004() throws Exception {
            String title = "가".repeat(100);

            MockHttpServletResponse res = register("{\"title\": \"" + title + "\", \"due\": \"2026-12-10\"}");

            assertEquals(201, res.getStatus());
            List<Map<String, Object>> list = listOf();
            assertEquals(1, list.size());
            assertEquals(title, list.get(0).get("title"));
        }

        // 관련 요구사항: REQ-F-009
        @Test
        @DisplayName("AT-005 할 일을 doing 으로 바꾸면 200 과 진행 중 상태가 응답과 목록에 나온다")
        void at005() throws Exception {
            int id = registerOne();

            MockHttpServletResponse res = changeStatus(id, "doing");

            assertEquals(200, res.getStatus());
            assertEquals("doing", JsonPath.read(text(res), "$.status"));
            assertEquals("doing", listOf().get(0).get("status"));
        }

        // 관련 요구사항: REQ-F-009
        @Test
        @DisplayName("AT-006 할 일을 done 으로 바꾸면 200 과 완료 상태가 응답과 목록에 나온다")
        void at006() throws Exception {
            int id = registerOne();

            MockHttpServletResponse res = changeStatus(id, "done");

            assertEquals(200, res.getStatus());
            assertEquals("done", JsonPath.read(text(res), "$.status"));
            assertEquals("done", listOf().get(0).get("status"));
        }

        // 관련 요구사항: REQ-F-009
        @Test
        @DisplayName("AT-007 진행 중인 할 일을 todo 로 되돌리면 200 과 할 일 상태가 응답과 목록에 나온다")
        void at007() throws Exception {
            int id = registerOne();
            changeStatus(id, "doing");

            MockHttpServletResponse res = changeStatus(id, "todo");

            assertEquals(200, res.getStatus());
            assertEquals("todo", JsonPath.read(text(res), "$.status"));
            assertEquals("todo", listOf().get(0).get("status"));
        }
    }

    @Nested
    @DisplayName("거부 시나리오")
    class Rejected {

        // 관련 요구사항: REQ-F-010
        @Test
        @DisplayName("AT-008 빈 제목으로 등록하면 400 과 오류 안내를 받고 목록은 비어 있다")
        void at008() throws Exception {
            MockHttpServletResponse res = register("{\"title\": \"\", \"due\": \"2026-12-10\"}");

            expectRejected(res);
            assertEquals(0, listOf().size());
        }

        // 관련 요구사항: REQ-F-010
        @Test
        @DisplayName("AT-009 제목 101자로 등록하면 400 과 오류 안내를 받고 목록은 비어 있다")
        void at009() throws Exception {
            MockHttpServletResponse res = register("{\"title\": \"" + "가".repeat(101) + "\", \"due\": \"2026-12-10\"}");

            expectRejected(res);
            assertEquals(0, listOf().size());
        }

        // 관련 요구사항: REQ-F-010
        @Test
        @DisplayName("AT-010 제목 없이 등록하면 400 과 오류 안내를 받고 목록은 비어 있다")
        void at010() throws Exception {
            MockHttpServletResponse res = register("{\"due\": \"2026-12-10\"}");

            expectRejected(res);
            assertEquals(0, listOf().size());
        }

        // 관련 요구사항: REQ-F-009
        @Test
        @DisplayName("AT-011 3개에 없는 상태 hold 로 바꾸면 400 과 오류 안내를 받고 상태는 todo 그대로다")
        void at011() throws Exception {
            int id = registerOne();

            MockHttpServletResponse res = changeStatus(id, "hold");

            expectRejected(res);
            assertEquals("todo", listOf().get(0).get("status"));
        }

        // 관련 요구사항: REQ-F-009
        @Test
        @DisplayName("AT-012 없는 999번 할 일의 상태를 바꾸면 400 과 오류 안내를 받고 있던 할 일은 todo 그대로다")
        void at012() throws Exception {
            registerOne();

            MockHttpServletResponse res = changeStatus(999, "doing");

            expectRejected(res);
            List<Map<String, Object>> list = listOf();
            assertEquals(1, list.size());
            assertEquals("todo", list.get(0).get("status"));
        }
    }

    private MockHttpServletResponse register(String json) throws Exception {
        return mvc.perform(post("/api/tasks").contentType(MediaType.APPLICATION_JSON).content(json))
                .andReturn().getResponse();
    }

    private MockHttpServletResponse changeStatus(int id, String status) throws Exception {
        return mvc.perform(patch("/api/tasks/" + id + "/status").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\": \"" + status + "\"}"))
                .andReturn().getResponse();
    }

    /** Given — 상태가 「할 일」인 할 일 1건을 등록하고 그 번호를 준다 */
    private int registerOne() throws Exception {
        MockHttpServletResponse res = register("{\"title\": \"보고서 쓰기\", \"due\": \"2026-12-10\"}");
        assertEquals(201, res.getStatus());
        return JsonPath.read(text(res), "$.id");
    }

    /** 사용자가 보는 목록 */
    private List<Map<String, Object>> listOf() throws Exception {
        MockHttpServletResponse res = mvc.perform(get("/api/tasks")).andReturn().getResponse();
        assertEquals(200, res.getStatus());
        return JsonPath.read(text(res), "$");
    }

    private static String text(MockHttpServletResponse res) throws Exception {
        return res.getContentAsString(StandardCharsets.UTF_8);
    }

    /** 거부 응답(400)과 오류 안내 — 안내 문구는 근거 문서에 없어 「글이 있다」까지만 본다(인수기준 AQ-03) */
    private static void expectRejected(MockHttpServletResponse res) throws Exception {
        assertEquals(400, res.getStatus());
        Object error = JsonPath.read(text(res), "$.error");
        assertInstanceOf(String.class, error);
        assertFalse(((String) error).isEmpty());
    }
}
