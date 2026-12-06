package tomato.comments;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

/** 할 일에 단 댓글 하나 */
@JsonPropertyOrder({"id", "taskId", "author", "body"})
public record Comment(int id, int taskId, String author, String body) {
}
