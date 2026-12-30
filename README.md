# build-up-stack

[![CI](https://github.com/justswb/build-up-stack/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/justswb/build-up-stack/actions/workflows/ci.yml)
![Java](https://img.shields.io/badge/Java-21-437291?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.2.1-6DB33F?logo=springboot&logoColor=white)
![Spring Security](https://img.shields.io/badge/Spring%20Security-6DB33F?logo=springsecurity&logoColor=white)
![Spring Data JPA](https://img.shields.io/badge/Spring%20Data%20JPA-6DB33F?logo=spring&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-4169E1?logo=postgresql&logoColor=white)
![Flyway](https://img.shields.io/badge/Flyway-CC0200?logo=flyway&logoColor=white)
![springdoc-openapi](https://img.shields.io/badge/springdoc--openapi-3.2.1-85EA2D?logo=swagger&logoColor=white)
![Gradle](https://img.shields.io/badge/Gradle-9.9.4-02303A?logo=gradle&logoColor=white)
![SonarQube](https://img.shields.io/badge/SonarQube-26.11-126ED3?logo=sonarqubeserver&logoColor=white)

## How to run
### http://localhost:8080
PostgreSQL이 필요하다. 접속 정보는 환경 변수로 넘긴다.

| 환경 변수 | 기본값 |
|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5432/demo` |
| `DB_USERNAME` | `postgres` |
| `DB_PASSWORD` | `postgres` |

```bash
./gradlew bootRun
```

## Code format
```bash
./gradlew spotlessApply
```

## Code quality (SonarQube)
로컬 서버를 Docker로 띄우고 분석한다. 처음 설정하는 방법은 [TOOLS.md](TOOLS.md#sonarqube)를 참고한다.

```bash
docker compose -f config/sonarqube/compose.yaml up -d
./gradlew sonar   # 환경 변수 SONAR_TOKEN 필요, 결과: http://localhost:9100
```

## Decision records
설계 결정은 [docs/adr](docs/adr/README.md)에 남긴다. 기록 방식은 [의사결정 기록 자동화](docs/decision-log.md)를 참고한다.
