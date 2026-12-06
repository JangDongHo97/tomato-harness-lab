package tomato.tasks;

/** 입력 오류 — API 는 400 으로 응답한다 */
public class ValidationError extends RuntimeException {

    public ValidationError(String message) {
        super(message);
    }
}
