---
name: team-commit
description: 팀 Git 규칙(docs/conventions/git.md)에 맞춰 type(scope) 한국어 커밋 메시지를 고르고 커밋한다. 커밋해 달라 · 커밋 메시지 써 달라 · 변경 사항을 커밋으로 남겨 달라는 요청이 오면 이 스킬을 따른다.
---

# 팀 규칙으로 커밋하기

## 먼저 읽을 것

- `docs/conventions/git.md` — 커밋 형식 · type · scope 목록과 고르는 법. **매번 다시 읽는다.** 규칙은 이 스킬에 옮겨 적지 않고, git.md 가 바뀌면 바뀐 규칙을 따른다.

## 순서

### 1. 브랜치 확인

`git branch --show-current` 로 현재 브랜치를 본다. git.md 가 직접 커밋을 금지한 브랜치(`main` · `develop`)면 커밋하지 않고 멈춘 뒤, `develop` 에서 `feature/<이름>` 브랜치를 만들자고 제안한다. 브랜치는 사용자가 정하기 전에 만들지 않는다.

### 2. 커밋할 변경 확인

- `git status` · `git diff --staged` 로 무엇이 커밋될지 본다. 스테이징된 것이 없으면 `git diff` 를 보고 어떤 파일을 넣을지 사용자에게 확인한다.
- `.env` 같은 비밀 파일이 섞여 있으면 빼고 알린다.
- 관련 없는 변경이 섞여 있으면(git.md 의 「기능 1개」 단위를 넘으면) 커밋을 나누자고 제안한다.

### 3. type 고르기

git.md 의 type 목록과 뜻풀이를 보고 변경의 성격에 맞는 것 1개를 고른다. 동작이 바뀌면 `refactor` 가 아니다.

### 4. scope 고르기 — git.md 의 규칙을 그대로 적용한다

1. 커밋될 파일 목록을 `git diff --staged --name-only` 로 뽑는다.
2. 파일마다 어느 폴더의 변경인지 센다. 최상위 폴더는 모두 `src/` 라서 그대로 세면 구분이 안 된다.
   - `src/main/java/tomato/<모듈>/` 아래 → 그 모듈 폴더(`tasks` · `notify` · `comments` · `files` · `server`)
   - `src/test/java/` 아래 → 테스트 폴더
   - 그 밖의 파일 → 최상위 폴더(`docs/` · `web/` 등). 저장소 루트의 파일(`README.md` · `build.gradle` 등)은 세지 않는다.
3. 가장 많은 폴더를 git.md 의 scope 목록에 대응시킨다(예: `src/test/java/` → `test`). 목록에 없는 폴더(`server` · `web/` 등)가 가장 많거나, 1위가 동점이면 scope 를 지어내지 말고 후보와 개수를 보여 주고 사용자에게 묻는다.
4. git.md 가 scope 를 생략하라고 한 경우(설정 파일만 바뀜 등)는 `type: 설명` 으로 쓴다.

고른 근거(폴더별 파일 수)를 한 줄로 사용자에게 보여 준다.

### 5. 메시지 쓰기

- git.md 의 형식대로 `type(scope): 설명` — 설명은 한국어 한 줄, 마침표 없이.
- 「무엇을 왜」 바꿨는지가 드러나게 쓴다. 파일 이름 나열은 하지 않는다.
- 저장소 · 세션에서 요구하는 꼬리 줄(Co-Authored-By 등)이 있으면 본문 뒤에 붙인다.

### 6. 커밋

HEREDOC 으로 메시지를 넘겨 `git commit` 한다. `--no-verify` 는 쓰지 않는다. 훅(`block-main.sh` 등)에 막히면 우회하지 말고 이유를 사용자에게 전한다. 커밋 뒤 `git log -1 --stat` 으로 결과를 보여 준다.
