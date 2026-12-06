package tomato.server;

import java.time.LocalDateTime;
import tomato.tasks.Due;

public final class Dates {

    private Dates() {
    }

    /** 오늘에서 n 일 뒤 날짜 문자열 (시드 데이터용) */
    public static String addDaysString(LocalDateTime now, int n) {
        return Due.toDateString(now.plusDays(n));
    }
}
