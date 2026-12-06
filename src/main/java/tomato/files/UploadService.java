package tomato.files;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

public final class UploadService {

    private static final Path UPLOAD_DIR = Path.of("data", "uploads");

    static {
        try {
            Files.createDirectories(UPLOAD_DIR);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static final List<Attachment> attachments = new ArrayList<>();

    private UploadService() {
    }

    /** 첨부파일 저장 — 본문은 base64 문자열로 받는다 */
    public static Attachment saveAttachment(int taskId, String filename, String contentBase64) throws IOException {
        byte[] data = Base64.getMimeDecoder().decode(contentBase64);
        Path storedAt = UPLOAD_DIR.resolve(taskId + "-" + basename(filename));
        Files.write(storedAt, data);
        Attachment attachment = new Attachment(taskId, filename, data.length, storedAt.toString());
        attachments.add(attachment);
        return attachment;
    }

    public static List<Attachment> listAttachments(int taskId) {
        return attachments.stream().filter(a -> a.taskId() == taskId).toList();
    }

    /** 테스트용 — 첨부파일 목록을 비운다 */
    public static void resetAttachments() {
        attachments.clear();
    }

    /** 경로를 뺀 파일 이름 — 'a/b/회의록.pdf' → '회의록.pdf' */
    private static String basename(String filename) {
        Path name = Path.of(filename).getFileName();
        return name == null ? "" : name.toString();
    }
}
