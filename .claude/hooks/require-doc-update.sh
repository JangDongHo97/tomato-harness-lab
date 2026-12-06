#!/usr/bin/env bash
# 문서 미갱신 차단 훅 (Stop) — 모듈 의존 구조가 바뀌었는데 구조 문서(docs/architecture/)는 그대로면 종료를 막는다.
#
#   판정: 지금 graph.sh 출력 ≠ 문서를 만든 시점의 출력(docs/architecture/graph.txt)
#         그리고 docs/architecture/ 에 커밋하지 않은 변경이 없다  →  사유를 stderr 에 쓰고 exit 2
#   그 밖에는 exit 0 — 구조가 같다 · 구조 문서를 고치는 중이다 · graph.txt 가 아직 없다(/arch-map 을 한 번도 안 돌림)
#   앱 코드가 바뀐 것만으로는 막지 않는다(의존 구조가 그대로면 통과).
#   입력(stdin JSON)의 stop_hook_active 가 true 면 — 이 훅 때문에 이미 한 번 이어진 응답이면 — 다시 막지 않는다.
#
# 이 스크립트는 .claude/settings.json 에 등록돼 있지 않다(강사 시연용 — 직접 실행한다):
#   H=.claude/hooks/require-doc-update.sh; echo '{}' | bash $H; echo $?
# 구조 변경 예: src/main/java/tomato/files/FilesController.java 의 package 줄 아래에 import tomato.tasks.TaskService; 1줄
#   → graph.sh 에 files → tasks 가 생긴다(쓰지 않는 import 라도 컴파일된다). 앱 코드만 바뀐 턴(import 그대로)은 통과한다.
set -u

HERE="$(cd "$(dirname "$0")" && pwd)"
ROOT="${CLAUDE_PROJECT_DIR:-$(git -C "$HERE" rev-parse --show-toplevel 2>/dev/null || pwd)}"
cd "$ROOT" || exit 0

INPUT="$(cat 2>/dev/null || true)"
if printf '%s' "$INPUT" | grep -Eq '"stop_hook_active"[[:space:]]*:[[:space:]]*true'; then
  exit 0
fi

SNAP="docs/architecture/graph.txt"
GRAPH=".claude/skills/arch-map/scripts/graph.sh"
[ -f "$SNAP" ] || exit 0
[ -f "$GRAPH" ] || exit 0

NOW="$(bash "$GRAPH" 2>/dev/null)" || exit 0
[ -n "$NOW" ] || exit 0

# 줄 끝 공백 · 파일 끝 빈 줄 차이는 구조 변경으로 보지 않는다
norm() { sed -e 's/[[:space:]]*$//' | awk 'NF { for (; b > 0; b--) print ""; print; next } { b++ }'; }
if [ "$(printf '%s\n' "$NOW" | norm)" = "$(norm < "$SNAP")" ]; then
  exit 0
fi

# 구조 문서를 고치는 중이면(커밋 전 변경이 있으면) 막지 않는다
if [ -n "$(git status --porcelain -- docs/architecture 2>/dev/null)" ]; then
  exit 0
fi

{
  echo "구조 변경 · 문서 미갱신 → /arch-map"
  echo "모듈 의존이 docs/architecture/graph.txt(문서를 만든 시점)와 다릅니다:"
  diff <(norm < "$SNAP") <(printf '%s\n' "$NOW" | norm) | grep -E '^[<>]' | sed -e 's/^</  문서:/' -e 's/^>/  지금:/'
  echo "/arch-map 을 실행해 docs/architecture/ 를 다시 만드세요."
} >&2
exit 2
