#!/usr/bin/env bash
# 모듈 의존 그래프 — src/main/java/tomato/ 아래 패키지 폴더(server 제외)를 모듈로 보고 import tomato.<모듈>. 줄을 센다.
# 같은 입력이면 같은 출력(정렬해서 찍는다). 사용: bash .claude/skills/arch-map/scripts/graph.sh [--mermaid | --save]
#   --save  같은 출력을 docs/architecture/graph.txt 에도 저장한다(문서를 만든 시점의 구조 —
#           .claude/hooks/require-doc-update.sh 가 이 파일과 지금 구조를 비교한다)
set -euo pipefail
HERE="$(cd "$(dirname "$0")" && pwd)"
ROOT="$(git -C "$HERE" rev-parse --show-toplevel)"
if ! command -v node >/dev/null 2>&1 && [ -s "$HOME/.nvm/nvm.sh" ]; then
  export NVM_DIR="$HOME/.nvm"; . "$NVM_DIR/nvm.sh" >/dev/null
fi
if [ "${1:-}" = "--save" ]; then
  OUT="$(node "$HERE/graph.mjs" "$ROOT")"
  mkdir -p "$ROOT/docs/architecture"
  printf '%s\n' "$OUT" > "$ROOT/docs/architecture/graph.txt"
  printf '%s\n' "$OUT"
  exit 0
fi
node "$HERE/graph.mjs" "$ROOT" "$@"
