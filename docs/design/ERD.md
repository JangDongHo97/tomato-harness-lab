---
문서명: ERD(엔티티 관계도)
문서ID: DE-06
단계: 설계
방법론: 객체지향(CBD)
버전: 0.1
작성일: 2026-12-03
작성자: spec-writer
근거 문서: docs/analysis/요구사항정의서.md, docs/design/아키텍처설계서.md, docs/design/기능정의서.md, docs/request/착수회의록-1203.md
---

# ERD (엔티티 관계도)

![ERD](../diagrams/out/ERD.png)

원본: `docs/diagrams/ERD.mmd` — 그림은 `npm run diagrams` 로 만든다

## 엔티티

| 엔티티 | 설명 | 관련 요구사항 |
|---|---|---|
| TASK | 할 일. 지금 `Task` 클래스의 id · title · due · status 를 그대로 두고 저장을 메모리 목록에서 데이터베이스로 옮긴다(FN-001 ~ FN-004). | REQ-F-009, REQ-F-010, REQ-F-011, REQ-N-001, REQ-N-002 |
| TASK.assignee(신규) | 할 일의 담당자 1명(FN-005 · FN-006). 사원을 가리키는 값과 타입은 미결(Q-04), 비어 있어도 되는지는 미결(Q-03)이다. | REQ-F-001, REQ-F-002, REQ-F-003 |
| COMMENT | 댓글. 지금 `Comment` record 의 id · taskId · author · body 를 그대로 두고 저장을 데이터베이스로 옮긴다(FN-009 · FN-010). | REQ-F-005, REQ-F-006, REQ-N-001, REQ-N-005 |
| COMMENT.deleted(신규) | 댓글의 삭제 표시(FN-011). 저장하는 값과 타입은 미결(Q-21)이다. | REQ-F-007, REQ-F-008 |
| EMPLOYEE(신규) | 담당자로 고를 수 있는 사원 약 40명(FN-007 · FN-008). 식별자를 포함한 속성은 미결(Q-04)이다. | REQ-F-003, REQ-F-004 |

## 관계

| 관계 | 카디널리티 | 규칙 |
|---|---|---|
| TASK — COMMENT | 1 : 0..N | 댓글은 있는 할 일에만 달린다(`CommentService.addComment` 가 할 일을 확인). 지금 코드에는 할 일 삭제가 없다. |
| EMPLOYEE(신규) — TASK | 1 : 0..N | 할 일의 담당자는 사원 목록에 있는 1명이다(REQ-F-001 · REQ-F-003). 담당자 없는 할 일을 허용하면 0..1 : 0..N 이 되며 미결(Q-03)이다. |
| EMPLOYEE(신규) — COMMENT | 미결(Q-05) | 댓글을 쓴 사람(요청 헤더의 사용자 이름)이 사원과 어떻게 대응하는지 정해지지 않아 그림에 그리지 않았다. |
