package tomato.server;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

// 서버 로그 — logs/server.log 에 한 줄씩 덧붙인다. 테스트 중에는 쓰지 않는다.
public final class ServerLog {

    public static final Path LOG_FILE = Path.of("logs", "server.log");

    // 2026-12-07T00:12:03.456Z 처럼 UTC · 밀리초까지
    private static final DateTimeFormatter TIME =
            DateTimeFormatter.ofPattern("uuuu-MM-dd'T'HH:mm:ss.SSS'Z'").withZone(ZoneOffset.UTC);

    /** 서버를 띄울 때(main)만 켠다 */
    public static boolean enabled = false;

    private ServerLog() {
    }

    /** level 은 INFO · WARN · ERROR */
    public static synchronized void log(String level, String message) {
        if (!enabled) return;
        String line = TIME.format(Instant.now()) + " " + String.format("%-5s", level) + " " + message + "\n";
        try {
            Files.createDirectories(LOG_FILE.getParent());
            Files.writeString(LOG_FILE, line, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
