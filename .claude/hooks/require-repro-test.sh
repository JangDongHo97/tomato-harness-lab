#!/usr/bin/env bash
# Stop 훅 — 교시 시작 태그 이후 바뀐 파일(커밋 · 미커밋 · 새 파일)에 앱 코드(src/main/java/tomato/tasks/ · notify/)만 있고
#   src/test/java/ 변경이 없으면 「재현 테스트를 먼저 추가」를 stderr 에 쓰고 exit 2.
#
# 강사 보정본(키트 results-4/overrides). 예행 원본과 다른 곳은 BASE 1곳이다:
#   원본  BASE="start-4" 고정 — 4-3 에서 src/test/java/ 를 바꾼 뒤로는 늘 「테스트 변경 있음」이라 5교시부터 막지 못한다.
#          태그 이름이 다르면(start-5 고정판) 태그를 못 찾아 4교시에도 늘 통과한다.
#   보정  BASE = HEAD 에서 가장 가까운 start-N 태그 — 4교시에는 start-4(원본과 같은 동작), 5교시부터는 그 교시의 태그.
set -u
ROOT="${CLAUDE_PROJECT_DIR:-$(pwd)}"
cd "$ROOT" || exit 0

# 이번 응답이 이미 이 훅 때문에 이어진 것이면 다시 막지 않는다(무한 반복 방지)
ACTIVE="$(node -e 'let s="";process.stdin.on("data",d=>s+=d).on("end",()=>{try{process.stdout.write(String(!!JSON.parse(s).stop_hook_active))}catch{process.stdout.write("false")}})')"
[ "$ACTIVE" = "true" ] && exit 0

BASE="$(git describe --tags --abbrev=0 --match 'start-[0-9]*' HEAD 2>/dev/null || true)"
[ -n "$BASE" ] || exit 0
git rev-parse -q --verify "$BASE^{commit}" >/dev/null 2>&1 || exit 0

# 커밋 · 미커밋(스테이징 포함) = BASE 대비 작업 트리 diff, 새 파일 = 추적 안 되는 파일
CHANGED="$( {
  git -c core.quotePath=false diff --name-only "$BASE" --
  git -c core.quotePath=false ls-files --others --exclude-standard
} | sort -u )"

APP="$(printf '%s\n' "$CHANGED" | grep -E '^src/main/java/tomato/(tasks|notify)/' || true)"
TESTS="$(printf '%s\n' "$CHANGED" | grep -E '^src/test/java/' || true)"

if [ -n "$APP" ] && [ -z "$TESTS" ]; then
  {
    echo "재현 테스트를 먼저 추가: $BASE 이후 앱 코드만 바뀌었고 src/test/java/ 변경이 없습니다."
    echo "바뀐 앱 코드:"
    printf '%s\n' "$APP" | sed 's/^/  /'
    echo "버그를 재현하는(수정 전에는 실패하는) 테스트를 src/test/java/ 에 추가하세요."
  } >&2
  exit 2
fi
exit 0
