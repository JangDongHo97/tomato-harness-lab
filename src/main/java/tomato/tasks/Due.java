package tomato.tasks;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

// 마감일 판정 — 목록 화면(web)과 마감 알림 메일(notify)이 함께 쓴다.
// 마감일은 'YYYY-MM-DD' 문자열로 저장한다.
public final class Due {

    private Due() {
    }

    /** 날짜 · 시각 → 'YYYY-MM-DD' (로컬 날짜) */
    public static String toDateString(LocalDateTime date) {
        return String.format("%04d-%02d-%02d", date.getYear(), date.getMonthValue(), date.getDayOfMonth());
    }

    /** 'YYYY-MM-DD' → 그날 0시(로컬) */
    public static LocalDateTime parseDate(String value) {
        String[] parts = value.split("-");
        int y = Integer.parseInt(parts[0]);
        int m = Integer.parseInt(parts[1]);
        int d = Integer.parseInt(parts[2]);
        return LocalDate.of(y, 1, 1).plusMonths(m - 1).plusDays(d - 1).atStartOfDay();
    }

    /** 오늘부터 마감일까지 남은 날 수. 내일이 마감이면 1, 오늘이면 0, 어제였으면 -1 */
    public static int daysUntilDue(String due, LocalDateTime now) {
        LocalDateTime today = parseDate(toDateString(now));
        return (int) ChronoUnit.DAYS.between(today, parseDate(due));
    }

    /** daysUntilDue 와 같다. 마감일이 날짜 형식이 아니면 null (TS 의 NaN 과 같다) */
    public static Integer daysUntilDueOrNull(String due, LocalDateTime now) {
        try {
            return daysUntilDue(due, now);
        } catch (NumberFormatException | ArrayIndexOutOfBoundsException | DateTimeException e) {
            return null;
        }
    }

    /** 기한이 지났는가 — 마감일 다음 날부터 「기한 지남」 */
    public static boolean isOverdue(String due, LocalDateTime now) {
        // 시각이 아니라 로컬 날짜끼리 비교한다 — 마감일 당일은 하루 종일 기한 지남이 아니다.
        return due.compareTo(toDateString(now)) < 0;
    }
}
