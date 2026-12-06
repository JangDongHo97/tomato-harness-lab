package tomato.files;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tasks")
public class FilesController {

    // POST /api/tasks/{id}/files  { "filename": "회의록.pdf", "contentBase64": "..." }
    @PostMapping("/{id}/files")
    public ResponseEntity<?> upload(@PathVariable int id, @RequestBody(required = false) Map<String, Object> body)
            throws IOException {
        Map<String, Object> input = body == null ? Map.of() : body;
        if (!(input.get("filename") instanceof String filename)
                || !(input.get("contentBase64") instanceof String contentBase64)) {
            return ResponseEntity.badRequest().body(Map.of("error", "filename · contentBase64 가 필요합니다"));
        }
        Attachment attachment = UploadService.saveAttachment(id, filename, contentBase64);
        return ResponseEntity.status(HttpStatus.CREATED).body(attachment);
    }

    @GetMapping("/{id}/files")
    public List<Attachment> list(@PathVariable int id) {
        return UploadService.listAttachments(id);
    }
}
