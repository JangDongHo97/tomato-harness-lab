---
name: arch-map
description: 저장소의 모듈 의존 관계 · 순환 의존 · 외부 의존성을 스크립트로 뽑아 docs/architecture/ 에 구성도 · 모듈 명세서 · 외부 의존성 명세서를 만든다. 아키텍처 문서를 새로 만들거나 코드가 바뀐 뒤 다시 만들 때 쓴다.
allowed-tools: Bash(bash .claude/skills/arch-map/scripts/graph.sh) Bash(bash .claude/skills/arch-map/scripts/graph.sh --save) Bash(bash .claude/skills/arch-map/scripts/graph.sh --mermaid) Bash(bash .claude/skills/arch-map/scripts/deps-audit.sh) Read Write Glob
---

# arch-map — 아키텍처 문서 만들기

숫자 · 화살표는 스크립트가, 형식은 템플릿이, 해석 · 문장은 Claude 가 맡는다.

## 순서

1. `bash .claude/skills/arch-map/scripts/graph.sh --save` 를 실행한다. 모듈(`src/main/java/tomato/` 아래 패키지 — `server` 제외) 사이 의존(`A → B`)과 순환 의존(`순환 N: …`), 근거(`import` 줄 위치 — 파일:줄)가 나온다. `--save` 는 같은 출력을 `docs/architecture/graph.txt` 에 저장한다 — 문서를 만든 시점의 구조 기록이다(직접 고치지 않는다).
2. `bash .claude/skills/arch-map/scripts/deps-audit.sh` 를 실행한다. build.gradle(서버) · package.json(화면 · 도구)의 외부 의존성 · 설치 버전 · 라이선스 · 취약점 수가 나온다.
3. `templates/module-spec.md` 를 읽는다. 모듈 명세서는 이 형식만 쓴다.
4. 문서 3종을 쓴다.
   - `docs/architecture/overview.md` — 구성도(모듈 목록과 의존 방향 — mermaid 또는 텍스트 화살표) · 모듈 목록. 순환 의존은 `## 순환 의존` 절에 따로 적는다.
   - `docs/architecture/modules/<모듈>.md` — 모듈마다 1개. 템플릿 형식.
   - `docs/architecture/dependencies.md` — deps-audit.sh 출력의 표 · 취약점 줄.

## 현행 구조 그림 (설계 그림과 나란히 볼 때)

- `bash .claude/skills/arch-map/scripts/graph.sh --mermaid` 는 같은 그래프를 Mermaid flowchart 로 찍는다. 순환에 든 화살표는 빨간 선이다.
- 그림 원본은 이 출력을 **고치지 않고** `docs/diagrams/현행구조.mmd` 로 저장한다. 그림 파일은 2교시와 같은 렌더링 스크립트로 만든다.

## 규칙

- 의존 · 의존받음 · 순환 항목은 graph.sh 출력 줄을 **그대로** 옮긴다. 출력에 없는 의존을 지어 쓰지 않는다.
- 버전 · 라이선스 · 취약점 수는 deps-audit.sh 출력 값만 쓴다.
- 맡는 일 · 규칙 항목은 코드를 읽고 Claude 가 쓴다. 근거 파일을 함께 적는다.
- 사용자가 인자로 요청을 주면(`/arch-map <요청>`) 그 요청을 따른다.
- 결과 문서는 직접 고치지 않는다. 형식을 바꾸려면 템플릿을, 추출을 바꾸려면 스크립트를 고치고 다시 실행한다.
