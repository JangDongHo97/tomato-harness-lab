package tomato.files;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

/** 할 일 첨부파일 하나 */
@JsonPropertyOrder({"taskId", "filename", "size", "storedAt"})
public record Attachment(int taskId, String filename, int size, String storedAt) {
}
