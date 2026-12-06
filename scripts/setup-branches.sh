#!/usr/bin/env bash
# 6교시 실습 브랜치를 로컬에 만든다 — git clone 으로 받은 저장소에서 6교시 시작 때 1회 실행한다.
#   clone 직후에는 develop · trim-6 · conflict-6 · review-6 · demo-ci-fail-6 이 origin/<이름> 으로만 있어
#   `git switch -c feature/work-6 develop` · `git merge trim-6` 이 「브랜치를 찾을 수 없다」로 실패한다.
#   이 스크립트는 origin/<이름> 에서 같은 이름의 로컬 브랜치를 만든다(이미 있으면 그대로 둔다 · 지금 브랜치는 바꾸지 않는다).
# (폴더째 받아 로컬 브랜치가 이미 있으면 「있음」만 찍는다.)
#   사용: bash scripts/setup-branches.sh [원격 이름 — 기본 origin]
set -u
REMOTE="${1:-origin}"
cd "$(git rev-parse --show-toplevel)" || exit 1
MISSING=0
for b in develop trim-6 conflict-6 review-6 demo-ci-fail-6; do
  if git show-ref --verify --quiet "refs/heads/$b"; then
    echo "있음    $b"
  elif git show-ref --verify --quiet "refs/remotes/$REMOTE/$b"; then
    git branch --quiet --track "$b" "$REMOTE/$b" && echo "만듦    $b  ← $REMOTE/$b"
  else
    echo "없음    $b  — 로컬에도 $REMOTE 에도 없다" >&2
    MISSING=1
  fi
done
if [ "$MISSING" = 1 ]; then
  echo "→ git fetch $REMOTE 뒤 다시 실행한다. 그래도 없으면 강사에게 알린다." >&2
  exit 1
fi
git rev-parse -q --verify 'refs/tags/start-6' >/dev/null || echo "! 태그 start-6 이 없다 — git fetch $REMOTE --tags" >&2
echo "다음: git switch -c feature/work-6 develop"
