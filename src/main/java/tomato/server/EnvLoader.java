package tomato.server;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** .env 를 읽어 시스템 속성에 넣는다 (이미 있는 값은 그대로 둔다) */
public final class EnvLoader {

    private static final Pattern LINE = Pattern.compile("^\\s*([A-Z0-9_]+)\\s*=\\s*(.*)\\s*$");

    private EnvLoader() {
    }

    public static void loadEnv(String file) {
        Path path = Path.of(file);
        if (!Files.exists(path)) return;
        try {
            for (String line : Files.readString(path, StandardCharsets.UTF_8).split("\n")) {
                Matcher m = LINE.matcher(line);
                if (m.matches() && get(m.group(1), null) == null) {
                    System.setProperty(m.group(1), m.group(2));
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException(".env 를 읽지 못했습니다", e);
        }
    }

    /** 환경 변수 → 없으면 .env 값 → 없으면 기본값 */
    public static String get(String key, String fallback) {
        String value = System.getenv(key);
        if (value == null) {
            value = System.getProperty(key);
        }
        return value == null ? fallback : value;
    }
}
