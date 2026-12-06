package tomato.comments;

import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tasks")
public class CommentsController {

    // GET /api/tasks/{id}/comments
    @GetMapping("/{id}/comments")
    public List<Comment> list(@PathVariable int id) {
        return CommentService.listComments(id);
    }

    // POST /api/tasks/{id}/comments  { "author": "민수", "body": "..." }
    @PostMapping("/{id}/comments")
    public ResponseEntity<?> create(@PathVariable int id, @RequestBody(required = false) Map<String, Object> input) {
        Object author = input == null ? null : input.get("author");
        Object body = input == null ? null : input.get("body");
        if (!(author instanceof String a) || !(body instanceof String b) || b.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "author · body 가 필요합니다"));
        }
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(CommentService.addComment(id, a, b));
        } catch (IllegalArgumentException err) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", err.getMessage()));
        }
    }

    // DELETE /api/tasks/{id}/comments/{commentId}
    @DeleteMapping("/{id}/comments/{commentId}")
    public ResponseEntity<Void> delete(@PathVariable int id, @PathVariable int commentId) {
        boolean ok = CommentService.deleteComment(commentId);
        return ResponseEntity.status(ok ? HttpStatus.NO_CONTENT : HttpStatus.NOT_FOUND).build();
    }
}
