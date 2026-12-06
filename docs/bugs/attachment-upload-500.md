# 첨부파일 업로드 500 오류 — 원인 분석

- 분석일: 2026-12-03
- 범위: 원인 분석까지. 코드와 테스트는 수정하지 않았다.

## 원인 한 줄

커밋 「refactor(files): 첨부파일 저장 경로를 환경 변수로 분리」가 저장 경로 기본값을 `data/uploads` → `storage/attachments` 로 바꾸면서 폴더를 만드는 `static` 블록(`Files.createDirectories(UPLOAD_DIR)`)을 함께 지워, 존재하지 않는 폴더에 `Files.write` 를 하다가 `NoSuchFileException` 이 나고 `ErrorHandler` 가 500 으로 돌려준다.

## 근거

### 로그 (`logs/server.log`, 시각은 UTC)

| 줄(내용으로 찾기) | 내용 | 뜻 |
|---|---|---|
| `00:35:02` 줄 | `INFO  POST /api/tasks/2/files 201` | 09:35 KST 에는 업로드가 성공했다 |
| `02:12:03` ERROR 줄과 그다음 줄 | `ERROR POST /api/tasks/3/files 처리 실패` / `java.nio.file.NoSuchFileException: storage/attachments/3-회의록.pdf` | 11:12 KST 첫 실패. 경로가 새 기본값 `storage/attachments` 다 |
| 같은 스택의 `tomato.` 줄 2개 | `at java.base/java.nio.file.Files.write(…)` ← `at tomato.files.UploadService.saveAttachment(UploadService.java:25)` ← `at tomato.files.FilesController.upload(FilesController.java:28)` | 던지는 곳은 `UploadService.java` 25행의 `Files.write(storedAt, data)` |
| 스택 다음 줄 | `INFO  POST /api/tasks/3/files 500` | 그 예외가 500 응답이 됐다 |
| `02:15:09` · `02:40:12` ERROR 블록 | `POST /api/tasks/5/files` · `5-화면설계.png` · 500 / `POST /api/tasks/7/files` · `7-견적서.xlsx` · 500 | 같은 오류 |

- 첫 성공 이후의 업로드 3건은 전부 실패했고, 예외 · 스택이 모두 같다.
- 실패한 3건은 할 일 번호 · 확장자가 제각각이다(pdf · png · xlsx).

### 커밋 (`git log`)

| 커밋 | 시각 (KST) | 내용 |
|---|---|---|
| refactor(files): 첨부파일 저장 경로를 환경 변수로 분리 | 오늘 10:05 | `src/main/java/tomato/files/UploadService.java` 변경. 아래 diff |

```diff
-    private static final Path UPLOAD_DIR = Path.of("data", "uploads");
-
-    static {
-        try {
-            Files.createDirectories(UPLOAD_DIR);
-        } catch (IOException e) {
-            throw new UncheckedIOException(e);
-        }
-    }
+    // 저장 경로는 환경 변수로 받는다. 폴더는 배포 스크립트가 만든다.
+    private static final Path UPLOAD_DIR = Path.of(System.getenv().getOrDefault("UPLOAD_DIR", "storage/attachments"));
```

- 시간 순서가 맞는다: 마지막 성공 09:35 KST → 커밋 10:05 KST → 첫 실패 11:12 KST.
- 주석은 「폴더는 배포 스크립트가 만든다」 고 하지만 저장소에 배포 스크립트가 없다(`scripts/` 에는 `dev.mjs` · `export-docs.mjs` · `render-diagrams.mjs` · `trace-check.mjs` 뿐). `storage/` 폴더도 없고 `.gitignore` 에 들어 있어 커밋으로 생길 수도 없다.

### 재현 (코드 수정 없이 MockMvc 로 `POST /api/tasks/{id}/files` 요청, 한 번에 조건 1개)

| 순서 | 조건 | 결과 |
|---|---|---|
| 1 | 현재 코드 그대로, `회의록.pdf` | 500 `{"error":"서버 오류"}` — 로그와 같은 증상(`NoSuchFileException`) |
| 2 | 1 에서 파일명만 영문 `minutes.pdf` 로 | 500 — 파일명과 무관 |
| 3 | 1 에서 `UPLOAD_DIR` 환경 변수만 실제로 있는 임시 폴더로(`UPLOAD_DIR=<폴더> ./gradlew test …`) | 201 — 폴더만 있으면 성공 |

## 기각한 후보

| 후보 | 기각 근거 |
|---|---|
| 한글 파일명 · 파일명 처리 문제 | 재현 2 에서 영문 파일명도 500, 재현 3 에서 한글 파일명이 201. `NoSuchFileException` 은 파일이 아니라 상위 폴더가 없어서 난다 |
| `UPLOAD_DIR` 환경 변수를 잘못 넣음 | 로그의 경로 3개가 코드 기본값 `storage/attachments` 와 같다. 값이 잘못 들어간 것이 아니라 기본값의 폴더가 없는 것이다. (`.env` 는 읽기 권한이 막혀 직접 열어 보지 않았다 — 아래 「확인하지 못한 것」 참고) |
| 커밋 「refactor(tasks): 저장 요청의 제목 검증을 라우터로 앞당김」 — 같은 경로 `/api/tasks` 라 업로드 요청을 가로챘을 가능성 | 바뀐 곳은 `TasksController` 의 `POST /api/tasks` 메서드(`create`)뿐이다. 업로드는 `FilesController` 의 `POST /api/tasks/{id}/files` 로 들어갔고(스택의 `FilesController.java:28`), 이 검증에 걸렸다면 500 이 아니라 400 이다 |
| 커밋 「refactor(tasks): 기한 지남 판정을 Date 비교로 단순화」 | `Due.java` 만 바꿨고 스택에 `tomato.tasks` 가 없다 |
| 요청 본문 · base64 처리 문제 | base64 가 깨졌다면 `IllegalArgumentException` 이 `Base64` 디코더에서 나고 `Files.write` 까지 오지 않는다. 로그는 `Files.write` 의 `NoSuchFileException` 이다 |
| 컨트롤러 연결(매핑) 문제 | 첫 실패 직전에 `GET /api/tasks/3/files 200` 이 같은 `FilesController` 에서 정상 응답했다 |

## 확인하지 못한 것

- `.env` 에 `UPLOAD_DIR` 이 있는지: 파일 읽기가 거부돼 확인하지 않았다. 다만 `.env` 에 넣어도 이 상수에는 반영되지 않는다. `EnvLoader.loadEnv` 는 `.env` 값을 **시스템 속성**(`System.setProperty`)에 넣고(`src/main/java/tomato/server/EnvLoader.java:25`), `UploadService.java:14` 는 **환경 변수**(`System.getenv()`)만 읽는다. 셸 환경 변수로 넣은 경우만 반영된다. 다른 설정은 `EnvLoader.get` · `Mailer.env` 로 두 곳을 다 본다. 수정할 때 함께 다뤄야 한다.
- 운영 서버(`/srv/tomato-harness-lab`)에 그 커밋이 배포된 정확한 시각: 로그에 재시작 기록이 없다. 시간 순서와 오류 경로로 추정했다.

## 함께 발견한 문서 불일치 (수정하지 않음)

`docs/architecture.md` · `docs/architecture/modules/files.md` · `docs/design/아키텍처설계서.md` · `docs/diagrams/아키텍처구조도.mmd` 는 저장 위치를 `data/uploads/` 로 적고 있고, 코드는 `storage/attachments` 다. 어느 쪽이 맞는지 정한 뒤 고쳐야 한다.
