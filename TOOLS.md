# 도구 목록

| 이름 | 버전 | 용도 | 라이선스 |
|---|---|---|---|
| Spotless Gradle 플러그인 (`com.diffplug.spotless`) | 8.12.0 | Java 코드 포맷 검사와 자동 수정 | Apache-2.0 |
| Eclipse JDT 포매터 | 4.41 | Spotless가 사용하는 Java 포매터 | EPL-2.0 |
| Checkstyle | 14.6.0 | Java 코드 컨벤션 검사 (네이밍 등 자동 수정이 안 되는 규칙 포함) | LGPL-2.1-or-later |
| Gradle `checkstyle` 플러그인 | Gradle 9.9.4 내장 | Checkstyle 실행 | Apache-2.0 |
| [Naver Java Coding Convention](https://github.com/naver/hackday-conventions-java) | 1.2 (commit e12658e) | Checkstyle 규칙과 Eclipse 포매터 설정의 원본 | 저장소에 명시되지 않음 |
| EditorConfig | - (`.editorconfig` 파일) | 에디터의 들여쓰기, 줄바꿈 설정 | - |
| GitHub Actions `actions/checkout` | 7.0.1 | CI에서 저장소 체크아웃 | MIT |
| GitHub Actions `actions/setup-java` | 6.3.0 | CI에서 JDK 21 설치, Gradle 캐시 | MIT |
| GitHub Actions `actions/upload-artifact` | 7.0.2 | CI 실패 시 리포트 보관 | MIT |
| Bouncy Castle (`org.bouncycastle:bcprov-jdk18on`) | 1.87 | 비밀번호 해시 (Spring Security `Argon2PasswordEncoder`가 사용) | Bouncy Castle Licence |
| SonarQube Community Build (`sonarqube`) | 26.11.0.134175 | 정적 분석 서버 (로컬 Docker) | LGPL-3.0 (포함된 분석기는 별도 라이선스) |
| PostgreSQL (`postgres` 이미지) | 18.6 | SonarQube 서버의 DB | PostgreSQL License |
| SonarQube Cloud | - (SaaS) | CI의 정적 분석 (`main`, PR) | 상용 서비스 (공개 저장소 무료) |
| SonarScanner for Gradle (`org.sonarqube`) | 7.6.0.18749 | 분석 실행과 서버 전송 | LGPL-3.0 |
| JaCoCo (Gradle `jacoco` 플러그인) | 0.8.16 | 테스트 커버리지 측정 | EPL-2.0 |
| Node.js | 24.22.0 (내장 모듈만 사용) | Claude Code Hook의 의사결정 기록 스크립트 실행 | MIT (포함된 외부 구성 요소는 각 라이선스) |

## 사용법

```bash
./gradlew spotlessApply   # 포맷 자동 수정
./gradlew check           # Spotless + Checkstyle + 테스트 (main, test 모두 검사, 위반 시 실패)
```

자동 수정되지 않아 직접 고쳐야 하는 규칙: 네이밍, 와일드카드 import, 중괄호 없는 `if`/`for`, 120자를 넘는 문자열 등

### SonarQube

처음 한 번만 설정한다.

1. 서버를 띄운다: `docker compose -f config/sonarqube/compose.yaml up -d`
2. http://localhost:9100 에 `admin` / `admin`으로 로그인하고 비밀번호를 바꾼다.
3. My Account > Security에서 토큰을 만든다. (첫 분석이 프로젝트를 만들므로 유형은 User Token)
4. 토큰을 환경 변수 `SONAR_TOKEN`에 넣는다. 파일에 적거나 커밋하지 않는다.

```bash
./gradlew sonar                                          # 테스트 + 커버리지 + 분석
docker compose -f config/sonarqube/compose.yaml stop     # 서버 중지 (데이터 유지)
```

- `check`와 `build`는 SonarQube 서버 없이 실행된다.
- Community Build는 브랜치·PR 분석을 지원하지 않는다. 어느 브랜치에서 실행해도 같은 프로젝트의 결과를 덮어쓴다.

## 로드·설치

- 별도 설치는 필요 없다. Gradle 실행 시 Gradle Plugin Portal, Maven Central, Eclipse 저장소에서 내려받는다.
- Java 21 이상이 필요하다. (현재 환경: 21.0.1 설치됨)
- SonarQube 서버에는 Docker가 필요하다. (현재 환경: Docker 29.10.2, Compose 5.8.1 설치됨) 애플리케이션 빌드와 실행에는 필요 없다.
- 의사결정 기록 자동화에는 Node.js가 필요하다. (현재 환경: 24.22.0 설치됨) 애플리케이션 빌드와 실행에는 필요 없다.

## 설정 파일

원본 컨벤션과 다른 부분은 각 파일에 `[project]` 로 표시했다. 규칙을 바꿀 때는 두 파일을 함께 맞춘다.

- `config/checkstyle/naver-checkstyle-rules.xml`
- `config/spotless/naver-eclipse-formatter.xml`

## CI

`main` push와 PR마다 GitHub Actions(`.github/workflows/ci.yml`)가 `./gradlew build`를 실행한다.
실패하면 실행 결과 페이지에서 `reports`를 내려받아 확인한다. 액션은 커밋 SHA로 고정하고 버전을 주석으로 적는다.

빌드가 성공하면 SonarQube Cloud로 분석 결과를 보낸다. `SONAR_TOKEN` Secret이 없으면 분석만 건너뛴다. 처음 한 번만 설정한다.

1. https://sonarcloud.io 에 GitHub 계정으로 로그인하고 `justswb/build-up-stack` 저장소를 가져온다.
2. Organization 키가 `justswb`, Project 키가 `justswb_build-up-stack`인지 확인한다. 다르면 `ci.yml`의 값을 고친다.
3. 프로젝트의 Administration > Analysis Method에서 Automatic Analysis를 끈다. 켜져 있으면 CI 분석이 실패한다.
4. 토큰을 만들어 GitHub 저장소의 Settings > Secrets and variables > Actions에 `SONAR_TOKEN`으로 등록한다. 로컬 서버의 토큰과 다르다.

## 직접 구현한 부분

- `.claude/hooks/decision-log.mjs`: 의사결정 기록 경로 계산과 ADR 검사. 프로젝트 고유 형식을 다루고, ADR 도구를 쓰려면 Java 저장소에 npm 의존성이 필요해 직접 구현했다. 교체 후보인 `log4brains`(1.1.0, Apache-2.0)는 2024년 12월 이후 릴리스가 없어 지금은 쓰지 않는다.
- 코드 컨벤션 검사는 직접 구현하지 않았다. Checkstyle 기본 모듈로 다루지 못하는 일부 규칙만 `RegexpSinglelineJava` 정규식 설정으로 보완했다.
