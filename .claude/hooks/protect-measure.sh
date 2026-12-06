#!/bin/bash
# PreToolUse 훅: Edit·Write 로 productivity.csv 를 직접 고치지 못하게 막는다.
# stdin 으로 들어오는 훅 입력(JSON)에서 대상 파일 경로를 꺼내 파일 이름만 비교한다.

file_path=$(jq -r '.tool_input.file_path // empty')

if [ "$(basename "$file_path")" = "productivity.csv" ]; then
  echo "측정표는 /measure 로 1행만 추가" >&2
  exit 2
fi

exit 0
