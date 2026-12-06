package tomato.server;

import jakarta.servlet.http.HttpServletRequest;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** 처리하지 못한 오류 — 로그에 스택을 남기고 500 { "error": "서버 오류" } */
@RestControllerAdvice
public class ErrorHandler {

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> serverError(Exception err, HttpServletRequest req) throws Exception {
        if (err instanceof ErrorResponse) {
            throw err; // 없는 경로(404) 같은 스프링 기본 응답은 그대로 둔다
        }
        ServerLog.log("ERROR", req.getMethod() + " " + RequestLogFilter.fullUrl(req) + " 처리 실패\n" + stackTrace(err));
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", "서버 오류"));
    }

    private static String stackTrace(Exception err) {
        StringWriter out = new StringWriter();
        err.printStackTrace(new PrintWriter(out));
        return out.toString().stripTrailing();
    }
}
