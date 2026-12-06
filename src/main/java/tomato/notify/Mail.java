package tomato.notify;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

/** 보낼 메일 한 통 */
@JsonPropertyOrder({"to", "subject", "body"})
public record Mail(String to, String subject, String body) {
}
