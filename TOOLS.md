# 도구 목록

| 이름 | 버전 | 용도 | 라이선스 |
|---|---|---|---|
| Spotless Gradle 플러그인 (`com.diffplug.spotless`) | 8.12.0 | Java 코드 포맷 검사와 자동 수정 | Apache-2.0 |
| Eclipse JDT 포매터 | 4.41 | Spotless가 사용하는 Java 포매터 | EPL-2.0 |
| Checkstyle | 14.6.0 | Java 코드 컨벤션 검사 (네이밍 등 자동 수정이 안 되는 규칙 포함) | LGPL-2.1-or-later |
| Gradle `checkstyle` 플러그인 | Gradle 9.9.4 내장 | Checkstyle 실행 | Apache-2.0 |
| [Naver Java Coding Convention](https://github.com/naver/hackday-conventions-java) | 1.2 (commit e12658e) | Checkstyle 규칙과 Eclipse 포매터 설정의 원본 | 저장소에 명시되지 않음 |
| EditorConfig | - (`.editorconfig` 파일) | 에디터의 들여쓰기, 줄바꿈 설정 | - |
| Bouncy Castle (`org.bouncycastle:bcprov-jdk18on`) | 1.87 | 비밀번호 해시 (Spring Security `Argon2PasswordEncoder`가 사용) | Bouncy Castle Licence |
| Node.js | 24.22.0 (내장 모듈만 사용) | Claude Code Hook의 의사결정 기록 스크립트 실행 | MIT (포함된 외부 구성 요소는 각 라이선스) |

## 사용법

```bash
./gradlew spotlessApply   # 포맷 자동 수정
./gradlew check           # Spotless + Checkstyle + 테스트 (main, test 모두 검사, 위반 시 실패)
```

자동 수정되지 않아 직접 고쳐야 하는 규칙: 네이밍, 와일드카드 import, 중괄호 없는 `if`/`for`, 120자를 넘는 문자열 등

## 로드·설치

- 별도 설치는 필요 없다. Gradle 실행 시 Gradle Plugin Portal, Maven Central, Eclipse 저장소에서 내려받는다.
- Java 21 이상이 필요하다. (현재 환경: 21.0.1 설치됨)
- 의사결정 기록 자동화에는 Node.js가 필요하다. (현재 환경: 24.22.0 설치됨) 애플리케이션 빌드와 실행에는 필요 없다.

## 설정 파일

원본 컨벤션과 다른 부분은 각 파일에 `[project]` 로 표시했다. 규칙을 바꿀 때는 두 파일을 함께 맞춘다.

- `config/checkstyle/naver-checkstyle-rules.xml`
- `config/spotless/naver-eclipse-formatter.xml`

## 직접 구현한 부분

- `.claude/hooks/decision-log.mjs`: 의사결정 기록 경로 계산과 ADR 검사. 프로젝트 고유 형식을 다루고, ADR 도구를 쓰려면 Java 저장소에 npm 의존성이 필요해 직접 구현했다. 교체 후보인 `log4brains`(1.1.0, Apache-2.0)는 2024년 12월 이후 릴리스가 없어 지금은 쓰지 않는다.
- 코드 컨벤션 검사는 직접 구현하지 않았다. Checkstyle 기본 모듈로 다루지 못하는 일부 규칙만 `RegexpSinglelineJava` 정규식 설정으로 보완했다.
