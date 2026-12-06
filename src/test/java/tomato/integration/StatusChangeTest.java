// 상태 변경 흐름의 API 통합 테스트.
// 근거: docs/design/시퀀스설계서.md SQ-003 (원본 docs/diagrams/시퀀스-SQ-003.mmd),
//       docs/design/인터페이스정의서.md IF-003 · IF-010 (다시 조회는 IF-002).
// 모듈을 대역으로 바꾸지 않는다 — 실제 앱(스프링 컨텍스트 전체)에 MockMvc 로 요청을 보내고, 메일은 Mailer 의 outbox 로 확인한다.
package tomato.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import tomato.notify.Mail;
import tomato.notify.Mailer;
import tomato.server.TomatoApplication;
import tomato.tasks.TaskService;

@SpringBootTest(classes = TomatoApplication.class)
@AutoConfigureMockMvc
@DisplayName("SQ-003 상태 변경 · 상태 변경 메일 발송")
class StatusChangeTest {

    static final String TEAM_MAIL = "team-it@tomato.example";

    @Autowired
    MockMvc mvc;

    private String savedNotifyEnabled;
    private String savedTeamMail;

    @BeforeEach
    void setUp() {
        // 테스트마다 저장소와 outbox 를 비운다 — 앞 테스트의 할 일 · 메일이 남지 않게.
        TaskService.resetTasks();
        Mailer.clearOutbox();
        // 설정 값도 테스트마다 같은 값에서 시작한다(시스템 속성). 원래 값은 tearDown 에서 되돌린다.
        savedNotifyEnabled = System.getProperty("NOTIFY_ENABLED");
        savedTeamMail = System.getProperty("TEAM_MAIL");
        System.clearProperty("NOTIFY_ENABLED");
        System.setProperty("TEAM_MAIL", TEAM_MAIL);
    }

    @AfterEach
    void tearDown() {
        restoreProperty("NOTIFY_ENABLED", savedNotifyEnabled);
        restoreProperty("TEAM_MAIL", savedTeamMail);
    }

    // 근거: SQ-003 정상 흐름 (else 성공 → opt 상태가 실제로 바뀜 → opt NOTIFY_ENABLED 가 false 가 아님 → 목록 다시 조회)
    //       IF-003 응답 200 { id, title, due?, status } · IF-010 받는 사람 TEAM_MAIL, 제목 머리 [상태 변경] · IF-002
    @Test
    @DisplayName("IT-001 상태를 바꾸면 200 으로 바뀐 할 일을 주고 상태 변경 메일 1통을 보내며 목록에도 바뀐 상태가 나온다")
    void it001() throws Exception {
        int id = createOne();

        mvc.perform(patchStatus(id, "doing"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.title").value("보고서 쓰기"))
                .andExpect(jsonPath("$.due").value("2026-12-10"))
                .andExpect(jsonPath("$.status").value("doing"));

        List<Mail> mails = Mailer.sentMails();
        assertEquals(1, mails.size());
        assertEquals(TEAM_MAIL, mails.get(0).to());
        assertTrue(mails.get(0).subject().startsWith("[상태 변경]"));

        // 목록(IF-002)은 남은 날 수 · 기한 지남 표시도 주지만 날짜에 따라 달라지므로 할 일 필드만 본다.
        mvc.perform(get("/api/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(id))
                .andExpect(jsonPath("$[0].title").value("보고서 쓰기"))
                .andExpect(jsonPath("$[0].due").value("2026-12-10"))
                .andExpect(jsonPath("$[0].status").value("doing"));
    }

    // 근거: SQ-003 alt 「상태가 todo · doing · done 이 아님」 · IF-003 오류 「그 밖의 상태 값이면 400 { error }」
    @Test
    @DisplayName("IT-002 상태가 todo · doing · done 이 아니면 400 { error } 이고 상태도 메일도 그대로다")
    void it002() throws Exception {
        int id = createOne();

        mvc.perform(patchStatus(id, "hold"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").isString());
        assertEquals(0, Mailer.sentMails().size());

        mvc.perform(get("/api/tasks"))
                .andExpect(jsonPath("$[0].status").value("todo"));
    }

    // 근거: SQ-003 alt 「없는 할 일」 · IF-003 오류 「없는 할 일이면 400 { error }」
    @Test
    @DisplayName("IT-003 없는 할 일이면 400 { error } 이고 메일을 보내지 않는다")
    void it003() throws Exception {
        createOne();

        mvc.perform(patchStatus(999, "doing"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").isString());
        assertEquals(0, Mailer.sentMails().size());
    }

    // 근거: SQ-003 opt 「상태가 실제로 바뀜」을 타지 않는 쪽 · IF-003 「상태가 실제로 바뀌면 IF-010 으로 상태 변경 메일을 보낸다」
    @Test
    @DisplayName("IT-004 지금과 같은 상태로 바꾸면 200 이지만 메일을 보내지 않는다")
    void it004() throws Exception {
        int id = createOne();

        mvc.perform(patchStatus(id, "todo"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("todo"));
        assertEquals(0, Mailer.sentMails().size());
    }

    // 근거: SQ-003 opt 「NOTIFY_ENABLED 가 false 가 아님」을 타지 않는 쪽 · IF-003 · IF-010
    @Test
    @DisplayName("IT-005 NOTIFY_ENABLED 가 false 면 상태는 바뀌어도 메일을 보내지 않는다")
    void it005() throws Exception {
        System.setProperty("NOTIFY_ENABLED", "false");
        int id = createOne();

        mvc.perform(patchStatus(id, "done"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("done"));
        assertEquals(0, Mailer.sentMails().size());
    }

    /** 시작 상태 — 할 일 1개(상태 todo)를 API 로 저장하고 그 번호를 준다 */
    private int createOne() throws Exception {
        String body = mvc.perform(post("/api/tasks").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\": \"보고서 쓰기\", \"due\": \"2026-12-10\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        return JsonPath.read(body, "$.id");
    }

    private static org.springframework.test.web.servlet.RequestBuilder patchStatus(int id, String status) {
        return patch("/api/tasks/" + id + "/status").contentType(MediaType.APPLICATION_JSON)
                .content("{\"status\": \"" + status + "\"}");
    }

    private static void restoreProperty(String key, String value) {
        if (value == null) {
            System.clearProperty(key);
        } else {
            System.setProperty(key, value);
        }
    }
}
