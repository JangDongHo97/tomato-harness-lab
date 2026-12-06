# 산출물 목록 · 순서 · ID 규칙

분석 · 설계 산출물을 쓰는 스킬과 서브에이전트는 이 문서의 표 순서대로, 표에 적힌 파일 위치에, 표에 적힌 양식으로 쓴다.
산출물을 더하거나 빼려면 이 문서의 표와 `docs/templates/양식/export-map*.json` 을 함께 고친다.

## 1. 산출물 목록 · 순서

위에서 아래로 쓴다. 뒤 산출물은 앞 산출물의 ID 를 근거로 삼는다.

| 순서 | 단계 | 산출물 | 파일 위치 | 양식 |
|---|---|---|---|---|
| 1 | 분석 | 요구사항 정의서 | docs/analysis/요구사항정의서.md | docs/templates/요구사항정의서.md |
| 2 | 분석 | 유스케이스 다이어그램 | docs/diagrams/유스케이스.mmd | docs/templates/diagrams/유스케이스.mmd |
| 3 | 분석 | 총괄테스트 계획서 | docs/analysis/총괄테스트계획서.md | docs/templates/총괄테스트계획서.md |
| 4 | 설계 | 아키텍처 설계서 | docs/design/아키텍처설계서.md | docs/templates/아키텍처설계서.md |
| 5 | 설계 | 기능정의서(기능 차트) | docs/design/기능정의서.md | docs/templates/기능정의서.md |
| 6 | 설계 | 클래스 설계서 | docs/design/클래스설계서.md | docs/templates/클래스설계서.md |
| 7 | 설계 | 시퀀스 설계서 | docs/design/시퀀스설계서.md | docs/templates/시퀀스설계서.md |
| 8 | 설계 | 인터페이스 정의서 | docs/design/인터페이스정의서.md | docs/templates/인터페이스정의서.md |
| 9 | 설계 | UI 설계서 | docs/design/UI설계서.md | docs/templates/UI설계서.md |
| 10 | 설계 | ERD | docs/design/ERD.md | docs/templates/ERD.md |
| 11 | 설계 | 테이블 목록 | docs/design/테이블목록.md | docs/templates/테이블목록.md |
| 12 | 설계 | 테이블 정의서 | docs/design/테이블정의서.md | docs/templates/테이블정의서.md |
| 13 | 분석 | 요구사항 추적표 | docs/analysis/요구사항추적표.md | docs/templates/요구사항추적표.md |

요구사항 추적표는 설계 산출물의 ID 를 모으는 문서라 맨 뒤에 쓴다. 「코드 위치」 · 「테스트」 열은 코드와 테스트를 확인한 뒤에 채운다.

## 2. 다이어그램

그림은 Mermaid 원본(`.mmd`)으로 쓰고 `npm run diagrams` 로 `docs/diagrams/out/<이름>.svg · .png` 를 만든다. 문서에는 PNG 링크를 넣는다.

| 그림 | 원본 | 양식 | 그림을 넣는 문서 |
|---|---|---|---|
| 유스케이스 다이어그램 | docs/diagrams/유스케이스.mmd | docs/templates/diagrams/유스케이스.mmd | 요구사항 정의서 |
| 기능 차트 | docs/diagrams/기능차트.mmd | 양식 없음 — flowchart 로 업무 → 기능 2단계 | 기능정의서 |
| 아키텍처 구조도 | docs/diagrams/아키텍처구조도.mmd | docs/templates/diagrams/아키텍처구조도.mmd | 아키텍처 설계서 |
| 클래스 다이어그램 | docs/diagrams/클래스.mmd | docs/templates/diagrams/클래스.mmd | 클래스 설계서 |
| 시퀀스 다이어그램 | docs/diagrams/시퀀스-SQ-nnn.mmd (시퀀스마다 1개) | docs/templates/diagrams/시퀀스.mmd | 시퀀스 설계서 |
| ERD | docs/diagrams/ERD.mmd | docs/templates/diagrams/ERD.mmd | ERD |

## 3. ID 규칙

- 요구사항 `REQ-F-nnn`(기능) · `REQ-N-nnn`(비기능) → 기능 `FN-nnn` → 시퀀스 `SQ-nnn` · 인터페이스 `IF-nnn` · 화면 `UI-nnn` → 테이블 `TB-nnn`
- 뒤 단계 문서는 행마다 「관련 …」 칸에 앞 단계 ID 를 적는다. 근거가 없으면 지어내지 않고 「미결 사항」에 적는다.
- 추적 검사: `node scripts/trace-check.mjs`
