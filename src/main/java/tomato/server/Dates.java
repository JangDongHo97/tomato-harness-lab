package tomato.server;

import java.time.LocalDateTime;

public final class Dates {

    private Dates() {
    }

    /** 오늘에서 n 일 뒤 날짜 문자열 (시드 데이터용) */
    public static String addDaysString(LocalDateTime now, int n) {
        LocalDateTime d = now.plusDays(n);
        return String.format("%04d-%02d-%02d", d.getYear(), d.getMonthValue(), d.getDayOfMonth());
    }
}
