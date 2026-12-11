# DWU_Likelion_BE

동덕여자대학교 멋쟁이사자처럼 공식 홈페이지의 백엔드입니다. 기수, 운영진, 행사, 프로젝트와 활동을 공개 조회 API로 제공합니다.

## 개발 환경

- JDK 21, Gradle Wrapper 8.14.3, PostgreSQL 16
- Spring Boot 3.5.16, Spring Web MVC, Spring Data JPA, Jakarta Validation, Lombok
- Springdoc OpenAPI 2.10.1, Flyway, JUnit 5, Mockito

Spring Boot 3.5.16은 Java 21과 Gradle 8.4 이상 8.x를 지원합니다. Springdoc 호환표에서 Spring Boot 3.5.x에 대응하는 버전은 Springdoc 2.8.x~2.10.x입니다. PostgreSQL JDBC와 Flyway 모듈 버전은 Spring Boot BOM에서 관리합니다. [Spring Boot 시스템 요구사항](https://docs.spring.io/spring-boot/3.5/system-requirements.html), [Springdoc 호환표](https://springdoc.org/v2/faq.html)

## Windows에서 실행

IntelliJ에서 저장소를 Gradle 프로젝트로 열고 Project SDK와 Gradle JVM을 JDK 21로 설정합니다.

신규 개발 DB가 필요한 경우 DBeaver에서 관리자 계정으로 `postgres` DB에 접속한 뒤, 아래 SQL을 한 문장씩 실행합니다. 개발용 비밀번호를 정해 예시 문구를 교체합니다.

```sql
CREATE ROLE dwu_likelion LOGIN PASSWORD '여기에_개발용_비밀번호';
CREATE DATABASE dwu_likelion OWNER dwu_likelion;
```

PowerShell에서 DB 연결값을 설정하고 실행합니다. IntelliJ에서 실행할 경우 Run Configuration의 환경변수에 같은 값을 설정합니다. `.env.example`은 환경변수 목록을 확인하는 용도로 사용합니다.

```powershell
$env:DB_URL = 'jdbc:postgresql://localhost:5432/dwu_likelion'
$env:DB_USERNAME = 'dwu_likelion'
$env:DB_PASSWORD = Read-Host 'PostgreSQL 비밀번호' -MaskInput
$env:SPRING_PROFILES_ACTIVE = 'local'
.\gradlew.bat bootRun
```

`Read-Host -MaskInput`은 PowerShell 7.2 이상에서 사용할 수 있습니다. Windows PowerShell 5.1에서는 IntelliJ 실행 구성으로 비밀번호를 전달할 수 있습니다.

- [Swagger UI](http://localhost:8080/swagger-ui/index.html)
- [OpenAPI JSON](http://localhost:8080/v3/api-docs)

`prod` 프로필에서는 Swagger UI와 OpenAPI JSON이 기본 비활성화됩니다. 공개가 필요한 환경에서 `OPENAPI_ENABLED=true`로 활성화합니다.

## API 목록

| 메서드 | 경로 | 용도 |
| --- | --- | --- |
| GET | `/api/v1/generations` | 최신 기수부터 전체 기수 조회 |
| GET | `/api/v1/executives` | 전체 운영진 조회, `generation=14` 형식으로 기수 선택 |
| GET | `/api/v1/events` | 행사 목록 조회 |
| GET | `/api/v1/projects` | 프로젝트 목록, 페이지네이션과 기수·행사·수상 여부 필터 |
| GET | `/api/v1/projects/{id}` | 프로젝트 상세, 팀원과 발표 원본 및 이미지 조회 |
| GET | `/api/v1/activity-categories` | 활동 카테고리 조회 |
| GET | `/api/v1/activities` | 활동 목록, 카테고리·기수 필터 |
| GET | `/api/v1/activities/{id}` | 활동 상세와 이미지 조회 |

응답 필드와 오류 예시는 [API 명세](docs/api.md)를 참고합니다.

## DBeaver에서 스키마 확인

PostgreSQL 데이터 소스를 추가하고 호스트 `localhost`, 포트 `5432`, 데이터베이스 `dwu_likelion`, 위에서 설정한 계정으로 연결합니다. 애플리케이션 최초 실행 후 데이터 소스를 새로고침하고 `Schemas → public → Tables`에서 테이블을 확인합니다. 다음 SQL로 접속 대상과 스키마를 확인할 수 있습니다.

```sql
SELECT current_database(), current_user, current_schema();

SELECT table_name
FROM information_schema.tables
WHERE table_schema = 'public'
ORDER BY table_name;
```

## 빌드와 테스트

```powershell
.\gradlew.bat clean build
```

인프라 테스트는 `DB_TEST_URL`을 설정했을 때 실행합니다. 별도 테스트 DB를 미리 생성하고 위에서 설정한 `DB_USERNAME`, `DB_PASSWORD`로 접근할 수 있는지 확인합니다.

```powershell
$env:DB_TEST_URL = 'jdbc:postgresql://localhost:5432/dwu_likelion_test'
.\gradlew.bat test
```

테스트는 PostgreSQL 연결, Flyway 마이그레이션과 초기 데이터, DB 제약조건, 공개 조회 API, OpenAPI JSON과 Swagger UI 응답을 확인합니다. 초기 데이터 검증에는 빈 테스트 DB를 사용합니다. 프로젝트·활동 예시는 테스트 SQL로 등록하고 검증 후 롤백합니다. `DB_TEST_URL` 없이 실행하면 DB 통합 테스트를 건너뛰고 서비스 단위 테스트를 실행합니다.

애플리케이션을 로컬에서 기동한 뒤 아래 요청으로 실제 응답을 확인할 수 있습니다.

```powershell
Invoke-RestMethod 'http://localhost:8080/api/v1/executives?generation=14'
Invoke-RestMethod 'http://localhost:8080/api/v1/projects?page=0&size=9'
Invoke-RestMethod 'http://localhost:8080/api/v1/activity-categories'
```

[Backend CI](.github/workflows/ci.yml)는 push와 pull request에서 JDK 21과 별도 PostgreSQL 16 서비스로 `./gradlew --no-daemon clean build`를 실행합니다. 테스트 컨테이너 계정으로 단위·통합 테스트를 실행하며, Gradle Wrapper JAR도 검증합니다. 실행 결과는 GitHub Actions 탭 또는 PR의 Checks에서 확인할 수 있습니다. [GitHub PostgreSQL 서비스 문서](https://docs.github.com/en/actions/tutorials/use-containerized-services/create-postgresql-service-containers), [Gradle Actions 문서](https://docs.gradle.org/current/userguide/github-actions.html)

## ERD와 Flyway

[데이터베이스 설계](docs/database.md)에서 ERD, 컬럼, 외래키, 인덱스와 DBeaver 검증 SQL을 확인할 수 있습니다. 최초 실행 시 `src/main/resources/db/migration/`의 V1~V4를 적용해 테이블 10개와 기수 3개, 운영진 25명, 활동 카테고리 6개를 생성합니다. 적용한 마이그레이션에 변경이 필요하면 다음 버전의 SQL을 작성합니다. Hibernate는 `ddl-auto=validate`를 사용합니다.

## 패키지 구조

```text
src/main/java/com/dongduk/likelion/
├── LikelionApplication.java
├── domain/
│   ├── generation/
│   ├── executive/
│   ├── event/
│   ├── project/
│   └── activity/
└── global/
    ├── config/
    ├── exception/
    └── response/
```

각 도메인은 Controller, Service, Repository, Entity, DTO 패키지를 사용합니다. Controller는 입력 검증과 응답 형식을 정의하고, Service는 읽기 트랜잭션에서 조회 결과를 DTO로 변환합니다. 공통 오류 응답과 OpenAPI 설정은 `global`에 있습니다.

## 브랜치 운영

- `main`은 기본 브랜치, `develop`은 개발 통합 브랜치입니다.
- `feat/init`, `feat/schema`, `feat/executives`, `feat/projects`, `feat/activities` 등 기능 브랜치에서 작업하고 `develop`을 대상으로 PR을 작성합니다. CI와 문서 작업에도 별도 브랜치를 사용합니다.
- 커밋 메시지는 Conventional Commits 형식을 사용합니다. 초기 설정 커밋 예시는 `chore: bootstrap Spring Boot backend`입니다.

## 프로젝트 발표 자료

PPT 또는 PPTX는 PowerPoint에서 PDF로 내보낼 수 있습니다. PDF 원본이나 내보낸 PDF를 페이지별로 이미지화하려면 Poppler의 `pdftoppm`을 실행합니다.

```powershell
pdftoppm -r 150 -png .\presentation.pdf .\slide
```

이미지 번호를 기준으로 첫 페이지부터 확인한 뒤, 이미지 URL을 `project_images`에 유형 `PPT`와 페이지 순서대로 등록합니다. 원본 PPT·PPTX·PDF의 URL과 형식은 `projects`의 `presentation_file_url`과 `presentation_file_type`에 함께 등록합니다. 원본과 이미지 파일은 저장소 위치가 정해지면 해당 저장소에 보관합니다.

프로젝트 목록과 상세 응답에는 첫 페이지 URL인 `thumbnailUrl`, 순서대로 정렬한 `pptImages`, 페이지 수인 `totalSlides`가 포함됩니다. 상세 응답에는 `presentationFileUrl`과 `presentationFileType`도 포함됩니다. 슬라이드가 없으면 `thumbnailUrl`은 `null`, `pptImages`는 `[]`, `totalSlides`는 `0`입니다. 프론트엔드는 한 번 받은 이미지 배열로 페이지를 전환합니다.

## 다음 기수 인수인계

1. `develop` 기준으로 로컬 개발 DB를 준비하고 Swagger에서 기수·운영진·활동 카테고리 조회를 확인합니다.
2. 기수, 운영진 표시 순서, 프로젝트·수상 정보, 활동 설명과 사진을 담당자에게 확인합니다. 피그마의 OT 설명은 OT와 정기 세션 중 어디에 속하는지 확인한 뒤 등록합니다.
3. 확정된 데이터는 새 Flyway 버전에 추가합니다. 운영진 사진과 활동·프로젝트 이미지는 실제 URL이 준비된 뒤 등록하고, 발표 원본과 페이지 이미지는 위 형식으로 연결합니다.
4. 프론트엔드와 필드 변경이나 배포 일정을 공유하고 [API 명세](docs/api.md)를 같이 갱신합니다. PR의 CI가 통과하면 리뷰 후 `develop`에 통합합니다.
5. 동아리 GitHub 조직의 접근 권한, 개발·운영 환경변수의 보관 위치, 배포 계정과 백업 복구 담당자를 다음 기수에 전달합니다.

## 향후 배포 계획

Phase 7에서 AWS Lightsail과 EC2의 운영 부담, 네트워크 설정, 예상 비용을 비교해 서버를 선택합니다. 배포 시 Docker로 애플리케이션을 실행하고 Nginx로 HTTPS를 종료합니다. 실행 환경은 `prod` 프로필로 설정하고, DB 접속 정보는 배포 환경에서 주입합니다.

PostgreSQL 백업 주기와 복구 절차를 정하고, 운영 반영 전 별도 DB로 복구를 검증합니다. 이미지와 발표 원본의 저장소는 S3 또는 Cloudflare R2에서 결정합니다. 배포 도메인이 정해지면 프론트엔드 API 주소와 브라우저 접근 정책을 함께 확인합니다.
