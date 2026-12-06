#!/usr/bin/env bash
# 외부 의존성 · 라이선스 · 취약점 — 서버는 build.gradle(./gradlew dependencies · Gradle 캐시의 .pom),
# 화면은 package.json(node_modules · npm audit --json)을 읽는다.
# 사용: bash .claude/skills/arch-map/scripts/deps-audit.sh   (./gradlew test · npm install 을 먼저 한 번 해 둔다)
set -uo pipefail
HERE="$(cd "$(dirname "$0")" && pwd)"
ROOT="$(git -C "$HERE" rev-parse --show-toplevel)"
if ! command -v node >/dev/null 2>&1 && [ -s "$HOME/.nvm/nvm.sh" ]; then
  export NVM_DIR="$HOME/.nvm"; . "$NVM_DIR/nvm.sh" >/dev/null
fi
RT="$(mktemp)"; TT="$(mktemp)"; AU="$(mktemp)"
trap 'rm -f "$RT" "$TT" "$AU"' EXIT
( cd "$ROOT" && ./gradlew -q dependencies --configuration runtimeClasspath >"$RT" 2>/dev/null )
( cd "$ROOT" && ./gradlew -q dependencies --configuration testRuntimeClasspath >"$TT" 2>/dev/null )
( cd "$ROOT" && npm audit --json >"$AU" 2>/dev/null )
node "$HERE/deps-audit.mjs" "$ROOT" "$RT" "$TT" "$AU"
