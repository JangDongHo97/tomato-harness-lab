package tomato.comments;

import java.util.ArrayList;
import java.util.List;
import tomato.tasks.TaskService;

public final class CommentService {

    private static final List<Comment> comments = new ArrayList<>();

    private CommentService() {
    }

    /** 할 일에 댓글을 단다 */
    public static Comment addComment(int taskId, String author, String body) {
        if (TaskService.getTask(taskId) == null) {
            throw new IllegalArgumentException("할 일 " + taskId + " 이 없습니다");
        }
        Comment comment = new Comment(comments.size() + 1, taskId, author, body);
        comments.add(comment);
        return comment;
    }

    public static List<Comment> listComments(int taskId) {
        return comments.stream().filter(c -> c.taskId() == taskId).toList();
    }

    /** 댓글 삭제 */
    public static boolean deleteComment(int id) {
        return comments.removeIf(c -> c.id() == id);
    }

    /** 테스트용 — 댓글을 비운다 */
    public static void resetComments() {
        comments.clear();
    }
}
