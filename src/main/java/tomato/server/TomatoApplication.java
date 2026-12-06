package tomato.server;

import java.time.LocalDateTime;
import java.util.Map;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import tomato.notify.Mailer;

// tasks · notify · comments · files · server 를 모두 찾도록 tomato 아래 전체를 훑는다
@SpringBootApplication(scanBasePackages = "tomato")
public class TomatoApplication {

    public static void main(String[] args) {
        EnvLoader.loadEnv(".env");
        // 서버를 띄울 때만 로그 파일 · 메일 콘솔 출력을 켠다 (테스트는 main 을 거치지 않는다)
        ServerLog.enabled = true;
        Mailer.consoleEnabled = true;
        Seed.seed(LocalDateTime.now());

        String port = EnvLoader.get("PORT", "3000");
        SpringApplication app = new SpringApplication(TomatoApplication.class);
        app.setDefaultProperties(Map.of("server.port", port));
        app.run(args);
        System.out.println("할 일 게시판 API — http://localhost:" + port + "/api/tasks");
    }
}
