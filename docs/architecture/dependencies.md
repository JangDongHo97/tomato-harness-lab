# 외부 의존성 명세서

> deps-audit.sh 출력 근거로 만든 문서. 직접 고치지 말고 `/arch-map` 을 다시 실행한다.
> 버전 · 라이선스 · 취약점 수는 2026-12-06 에 실행한 deps-audit.sh 출력 값이다.

## 서버 외부 의존성 (build.gradle 직접 의존 3개)

| 패키지 | 범위 | 설치 버전 | 라이선스 | 구분 |
|---|---|---|---|---|
| org.springframework.boot:spring-boot-starter-webmvc | (BOM 관리) | 4.2.0 | Apache-2.0 | implementation |
| org.springframework.boot:spring-boot-starter-webmvc-test | (BOM 관리) | 4.2.0 | Apache-2.0 | testImplementation |
| org.junit.platform:junit-platform-launcher | (BOM 관리) | 6.1.3 | EPL-2.0 | testRuntimeOnly |

취약점 (Gradle): 조회하지 않음 — Gradle 에는 npm audit 같은 기본 명령이 없다(OWASP dependency-check 같은 플러그인이 필요하다)

## 화면 · 도구 외부 의존성 (package.json 직접 의존 6개)

| 패키지 | 범위 | 설치 버전 | 라이선스 | 구분 |
|---|---|---|---|---|
| react | ^19.3.1 | 19.3.1 | MIT | dependencies |
| react-dom | ^19.3.1 | 19.3.1 | MIT | dependencies |
| @mermaid-js/mermaid-cli | ^11.17.1 | 11.17.1 | MIT | devDependencies |
| @vitejs/plugin-react | ^6.3.1 | 6.3.1 | MIT | devDependencies |
| exceljs | ^4.4.0 | 4.4.0 | MIT | devDependencies |
| vite | ^8.4.1 | 8.4.1 | MIT | devDependencies |

## 라이선스

라이선스 집계: Apache-2.0 2 · EPL-2.0 1 · MIT 6

## 취약점

취약점 (npm audit — 화면 · 도구 패키지): 총 12 — critical 0 · high 0 · moderate 7 · low 5 · info 0

- @mermaid-js/layout-elk (low) <=0.2.3
- @mermaid-js/layout-tidy-tree (low) <=1.0.0
- @mermaid-js/mermaid-cli (low) 11.1.1 - 12.0.0
- archiver (moderate) 0.20.0 - 7.0.1
- archiver-utils (moderate) >=0.2.0
- exceljs (moderate) >=0.3.1
- glob (moderate) <=14.0.5
- katex (low) 0.11.0 - 0.18.1
- mermaid (low) 10.9.0-rc.1 - 12.1.0
- rimraf (moderate) 2.3.0 - 3.0.2 || 4.2.0 - 6.1.3
- uuid (moderate) <11.1.1
- zip-stream (moderate) 0.8.0 - 6.0.1

서버(Gradle) 쪽 취약점은 조회하지 않았다. 위 12건은 모두 화면 · 도구 패키지(`package.json`)의 것이다.
