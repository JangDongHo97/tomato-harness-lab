#!/usr/bin/env bash
# 테스트 실행 훅 (PostToolUse · Edit|Write) — 앱 코드나 테스트를 고쳤을 때만 ./gradlew test 를 돌린다.
#
#   대상: src/main/java/tomato/ · src/test/java/ 아래의 .java
#   그 밖의 파일(문서 · 설정 · 훅 · 화면 web/ 등)을 고쳤으면 아무것도 하지 않고 exit 0
#   테스트가 실패하면 결과를 stderr 에 쓰고 exit 2 — Claude 가 실패 내용을 받아 이어서 고친다
#   LIMIT 초(기본 110 — settings.json 의 timeout 120 보다 짧게) 안에 끝나지 않으면 멈추고 exit 0 (막지 않는다)
#
# 직접 실행해 보기:
#   echo '{"tool_input":{"file_path":"src/main/java/tomato/tasks/Due.java"}}' | bash .claude/hooks/run-tests.sh; echo $?
set -u
LIMIT="${RUN_TESTS_LIMIT:-110}"

HERE="$(cd "$(dirname "$0")" && pwd)"
ROOT="${CLAUDE_PROJECT_DIR:-$(git -C "$HERE" rev-parse --show-toplevel 2>/dev/null || pwd)}"
cd "$ROOT" || exit 0

# stdin 으로 들어오는 훅 입력(JSON)에서 고친 파일 경로를 꺼낸다 (jq 가 없는 Windows 도 있어 node 로 읽는다)
file_path="$(node -e 'let s="";process.stdin.on("data",d=>s+=d).on("end",()=>{try{process.stdout.write(String(JSON.parse(s).tool_input?.file_path??""))}catch{}})' 2>/dev/null)"
[ -n "$file_path" ] || exit 0

# 저장소 기준 상대 경로로 바꾼다 (Windows 의 \ 도 / 로)
file_path="${file_path//\\//}"
rel="${file_path#"$ROOT"/}"

case "$rel" in
  src/main/java/tomato/*|src/test/java/*) ;;
  *) exit 0 ;;
esac
case "$rel" in
  *.java) ;;
  *) exit 0 ;;
esac

GRADLEW="./gradlew"
case "$(uname -s 2>/dev/null)" in MINGW*|MSYS*|CYGWIN*) GRADLEW="./gradlew.bat" ;; esac

OUT="$(mktemp)"
# 지난 실행의 결과 XML 을 지운다 — 컴파일 오류로 테스트가 안 돌면 옛 실패 목록이 보이지 않게
rm -f build/test-results/test/TEST-*.xml
"$GRADLEW" test -q >"$OUT" 2>&1 &
PID=$!
waited=0
while kill -0 "$PID" 2>/dev/null; do
  if [ "$waited" -ge "$LIMIT" ]; then
    kill "$PID" 2>/dev/null; wait "$PID" 2>/dev/null
    echo "테스트가 ${LIMIT}초 안에 끝나지 않아 멈췄습니다 — ./gradlew test 를 직접 돌려 확인하세요." >&2
    rm -f "$OUT"
    exit 0
  fi
  sleep 1
  waited=$((waited + 1))
done
wait "$PID"; rc=$?

if [ "$rc" -ne 0 ]; then
  {
    echo "테스트 실패 — $rel 을 고친 뒤 ./gradlew test 가 통과하지 않습니다."
    # -q 는 테스트 이름을 찍지 않는다 — JUnit XML 에서 실패한 테스트 이름을 꺼낸다
    for x in build/test-results/test/TEST-*.xml; do
      [ -f "$x" ] || continue
      grep -q '<failure' "$x" || continue
      awk '/<testcase /{match($0,/name="[^"]*"/); n=substr($0,RSTART+6,RLENGTH-7)} /<failure message=/{match($0,/message="[^"]*"/); print "  실패: " n " — " substr($0,RSTART+9,RLENGTH-10)}' "$x" \
        | sed 's/&lt;/</g; s/&gt;/>/g; s/&quot;/"/g; s/&amp;/\&/g'
    done
    tail -n 40 "$OUT"
  } >&2
  rm -f "$OUT"
  exit 2
fi
rm -f "$OUT"
exit 0
