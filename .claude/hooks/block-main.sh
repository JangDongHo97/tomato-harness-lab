#!/bin/bash
# PreToolUse 훅(Bash): 현재 브랜치가 main · develop 이면 git commit 을 막는다.
# 근거: docs/conventions/git.md — 「main · develop 에는 직접 커밋하지 않는다. 변경은 PR 로만 들어간다.」
# stdin 으로 들어오는 훅 입력(JSON)에서 명령과 작업 폴더를 꺼낸다.

input=$(cat)
command=$(printf '%s' "$input" | jq -r '.tool_input.command // empty')
cwd=$(printf '%s' "$input" | jq -r '.cwd // empty')

# git commit 이 아니면 통과. 명령 맨 앞이나 ; & | ( 뒤에 오는 git ... commit 만 본다.
# git -C 경로 commit · git -c 키=값 commit 같은 전역 옵션도 잡는다. git log --grep commit 은 잡지 않는다.
if ! printf '%s\n' "$command" | grep -Eq '(^|[;&|(])[[:space:]]*git([[:space:]]+-[Cc][[:space:]]+[^[:space:]]+)*[[:space:]]+commit([[:space:]]|$)'; then
  exit 0
fi

dir="${cwd:-${CLAUDE_PROJECT_DIR:-$(pwd)}}"
branch=$(git -C "$dir" branch --show-current 2>/dev/null)

case "$branch" in
  main|develop)
    {
      echo "현재 브랜치($branch)에는 직접 커밋할 수 없어 막았습니다."
      echo "docs/conventions/git.md: main · develop 에는 직접 커밋하지 않고 변경은 PR 로만 들어갑니다."
      echo "develop 에서 feature/<이름> 브랜치를 만들어 커밋하세요. 예: git switch -c feature/<이름> develop"
    } >&2
    exit 2
    ;;
esac

exit 0
