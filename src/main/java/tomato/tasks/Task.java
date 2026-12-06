package tomato.tasks;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

/** 할 일 하나. 상태는 todo · doing · done */
@JsonPropertyOrder({"id", "title", "due", "status"})
public class Task {

    private final int id;
    private final String title;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private final String due; // YYYY-MM-DD · 없으면 마감일 없음
    private String status;

    public Task(int id, String title, String due, String status) {
        this.id = id;
        this.title = title;
        this.due = due;
        this.status = status;
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDue() {
        return due;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
