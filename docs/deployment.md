# 배포 준비

Docker Compose가 Spring Boot를 호스트의 `127.0.0.1:8080`에 연결합니다. 호스트 Nginx가 HTTPS 요청을 받아 이 주소로 전달합니다. 앱은 별도로 준비한 PostgreSQL에 접속하며, 최초 실행 시 Flyway가 마이그레이션을 적용합니다.

## 서버 선택

| 항목 | Lightsail | EC2 |
| --- | --- | --- |
| 운영 방식 | 서버 크기와 전송량이 포함된 요금제를 선택 | 인스턴스, 디스크, 네트워크 옵션을 개별 구성 |
| 적합한 상황 | 단일 웹 서버와 단순한 네트워크 구성 | 세부 VPC 설계, 사설 DB 연동이나 확장이 필요한 구성 |
| 비용 비교 | 리전별 월 요금제와 초과 전송량·스냅샷 비용 확인 | 인스턴스·디스크·전송량·백업 비용을 합산 |

단일 서버로 시작한다면 Lightsail을 우선 검토할 수 있습니다. 네트워크 구성이나 사설 AWS 서비스 연동이 중요하면 EC2와 함께 비교합니다. 구매 전 서울 리전의 가용 옵션과 예상 비용을 팀에서 확인합니다. [AWS 선택 가이드](https://docs.aws.amazon.com/decision-guides/latest/decision-guides/lightsail-elastic-beanstalk-ec2.html)

## 컨테이너 실행

1. 배포할 Git 커밋을 체크아웃합니다. 배포 호스트에 Docker Engine과 Compose 플러그인, Nginx, Certbot을 준비합니다.
2. `.env.example`을 참고해 Git에서 제외된 `.env.prod`를 작성합니다. `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`를 설정하고 읽기 권한을 배포 계정으로 제한합니다. DB 주소는 **컨테이너에서 접근 가능한 호스트명**을 사용합니다. 외부 PostgreSQL에 연결할 때는 서버 인증서를 검증하도록 JDBC TLS 설정을 구성합니다.
3. 아래 명령으로 설정과 직접 응답을 확인합니다.

```bash
docker compose --env-file .env.prod config --quiet
docker compose --env-file .env.prod up --build -d
docker compose --env-file .env.prod logs --tail=100 backend
curl --fail --show-error http://127.0.0.1:8080/api/v1/generations
```

Compose는 `prod` 프로필로 실행하며 Swagger UI와 OpenAPI JSON은 기본 비활성화됩니다. 로컬 개발은 README의 `local` 프로필을 사용합니다. DB 포트는 앱에서 접근할 수 있는 네트워크에만 열고, 서버 방화벽은 HTTP·HTTPS 및 관리용 SSH 접근을 필요한 범위로 제한합니다.

호스트 포트를 바꿔야 하면 `.env.prod`에 `BACKEND_PORT`를 설정하고 Nginx 예시의 `proxy_pass` 포트도 맞춥니다. [Docker Compose 운영 가이드](https://docs.docker.com/compose/how-tos/production/)

## HTTPS 설정

1. API 도메인의 DNS를 서버로 연결하고 [Nginx 예시](../deploy/nginx.conf)의 `api.example.com`을 실제 도메인으로 바꿉니다.
2. 인증서 발급 전에는 포트 80의 첫 번째 `server` 블록만 Nginx 설정에 적용합니다. `sudo mkdir -p /var/www/certbot`으로 검증 디렉터리를 준비하고 `sudo nginx -t` 후 Nginx를 다시 읽힙니다.
3. `sudo certbot certonly --webroot -w /var/www/certbot -d api.example.com`으로 인증서를 발급합니다. 명령의 도메인도 실제 값으로 바꿉니다.
4. 두 번째 HTTPS 블록을 적용한 뒤 `sudo nginx -t`와 `sudo systemctl reload nginx`를 실행합니다. `curl --fail --show-error https://api.example.com/api/v1/generations`로 실제 응답을 확인합니다.
5. 갱신 후 Nginx를 재로드하도록 Certbot 배포 훅을 설정하고 `sudo certbot renew --dry-run`으로 갱신 절차를 검증합니다. [Certbot 갱신 문서](https://eff-certbot.readthedocs.io/en/stable/using.html#renewing-certificates)

프론트엔드가 같은 출처의 `/api` 경로를 사용하면 별도 브라우저 CORS 설정 없이 호출할 수 있습니다. 프론트엔드와 API가 서로 다른 출처라면 실제 프론트엔드 출처를 확인해 허용할 CORS 설정을 배포 전에 추가합니다.

## DB 백업과 복구

초기 배포 전과 마이그레이션 적용 전에 백업을 생성합니다. 비밀번호는 셸 명령에 적지 않고 환경에서 제공하는 비밀 저장소나 접근 제한된 `.pgpass`로 전달합니다. 아래 예시는 `PGHOST`, `PGUSER`, `PGDATABASE`가 설정된 관리 호스트에서 실행합니다.

```bash
pg_dump --format=custom --file="dwu-likelion-$(date +%F).dump"
pg_restore --list "dwu-likelion-$(date +%F).dump"
pg_restore --exit-on-error --no-owner --no-privileges \
  --dbname=dwu_likelion_restore_test "dwu-likelion-$(date +%F).dump"
```

복구 대상은 사전에 생성한 별도 빈 테스트 DB입니다. 복구한 뒤 Flyway 이력과 주요 조회 API를 확인합니다. 정기 백업 주기, 보관 기간, 접근 권한과 복구 담당자를 정하고 서버와 분리된 위치에 보관합니다. [PostgreSQL 백업 문서](https://www.postgresql.org/docs/16/backup-dump.html)

## 정식 운영 전 결정 사항

- Nginx에 설정할 API 도메인과 프론트엔드 출처
- 실제 PostgreSQL의 위치, 연결 설정, 백업 일정 및 복구 담당자
- S3 또는 Cloudflare R2 중 사용할 저장소와 이미지·발표 원본의 배포 URL
- 배포 호스트 접근 권한과 배포 커밋·이전 이미지 기록 방법

[배포 검증 워크플로](../.github/workflows/deployment-smoke.yml)는 이미지 빌드, 임시 PostgreSQL에 연결한 API 기동, 운영 프로필에서의 OpenAPI 비활성화와 Nginx 설정 구문을 검사합니다.
