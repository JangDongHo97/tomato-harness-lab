package tomato.notify;

import java.util.ArrayList;
import java.util.List;

// 사내 메일 서버로 보내는 대신, 실습에서는 보낸 메일을 outbox 에 쌓고 콘솔에 찍는다.
// 계정 값은 .env 의 MAIL_* 항목을 읽는다.
public final class Mailer {

    /** 메일 계정 값 */
    public record MailConfig(String host, String user, String to) {
    }

    private static final List<Mail> outbox = new ArrayList<>();

    /** 콘솔에 찍을지 — 서버를 띄울 때(main)만 켠다. 테스트 중에는 찍지 않는다. */
    public static boolean consoleEnabled = false;

    private Mailer() {
    }

    public static MailConfig mailConfig() {
        return new MailConfig(
                env("MAIL_HOST", "localhost"),
                env("MAIL_USER", ""),
                env("TEAM_MAIL", "team@tomato.example"));
    }

    public static void sendMail(Mail mail) {
        outbox.add(mail);
        if (consoleEnabled) {
            System.out.println("[mail] " + mail.to() + " · " + mail.subject());
        }
    }

    public static List<Mail> sentMails() {
        return new ArrayList<>(outbox);
    }

    public static void clearOutbox() {
        outbox.clear();
    }

    /** 환경 변수 → 없으면 .env 값(서버가 시작할 때 시스템 속성에 넣어 둔다) → 없으면 기본값 */
    static String env(String key, String fallback) {
        String value = System.getenv(key);
        if (value == null) {
            value = System.getProperty(key);
        }
        return value == null ? fallback : value;
    }
}
