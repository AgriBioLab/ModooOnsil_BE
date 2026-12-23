# 모두의 온실 · ModooOnsil BE

온실 재배 정보를 관리하는 모두의 온실의 API 서버입니다. 

화면은 FE([ModooOnsil_FE](https://github.com/AgriBioLab/ModooOnsil_FE)) 서버가 관리하고, FE가 `/api/**` 요청을 이 서버로 프록시합니다.

## 주요 기능

| 영역 | 내용 |
|---|---|
| 회원·인증 | 회원가입, JWT 로그인, 회원·농장 정보 관리 |
| 작기계획 | 작기계획 조회·등록·수정·삭제, 시작·종료 |
| 재배일지 | 재배일지 등록·조회·삭제, 작업 내역 관리 |
| 작업 템플릿 | 자주 쓰는 작업을 템플릿으로 저장·불러오기|
| 작업 사진 | 작업별 사진 업로드·삭제 |
| AI 작성 | 자연어 메모로 작업 초안 생성 (Gemini AI) |
| 온실 | 온실 관리, 환경변화 이력, 환경 이슈 |
| 품목·환경기준 | 품목 및 생육단계별 환경기준 조회 |

## 기술 스택

| 구분 | 기술 |
|---|---|
| 언어 | Java 21 |
| 프레임워크 | Spring Boot 4.0.9 (Spring MVC, Security) |
| 인증 | JWT (java-jwt 4.4.0) |
| API 문서 | Swagger UI |
| AI | Google Gemini API (기본 모델 `gemini-3.5-flash-lite`) |
| 데이터 접근 | MyBatis 4.0.1, PageHelper |
| DB | MariaDB |
| 빌드 | Gradle Wrapper |
| 테스트 | JUnit 5 |
| 실행 환경 | Docker |
| 기타 | Lombok, DevTools |

## 실행

필요 버전: JDK 21, MariaDB. Gradle은 저장소의 Wrapper를 씁니다.

### 1. 저장소 받기

```bash
git clone --branch dev https://github.com/AgriBioLab/ModooOnsil_BE.git
cd ModooOnsil_BE
```

### 2. DB 준비

MariaDB에 데이터베이스를 만들고 아래 순서로 SQL을 실행합니다.

```bash
mysql -u <계정> -p <DB이름> < .github/sql/schema.sql    # 테이블 생성
mysql -u <계정> -p <DB이름> < .github/sql/crop.sql      # 품목·생육단계 기준 (작기 등록에 필요)
mysql -u <계정> -p <DB이름> < .github/sql/fixtures.sql  # 시연용 더미 데이터 (선택)
```

- `schema.sql`은 기존 테이블을 `DROP` 후 다시 만듭니다. 이미 쓰고 있는 공용 DB에는 실행하지 않습니다.
- `crop.sql`은 같은 번호의 품목·기준이 있으면 값만 갱신하므로 여러 번 실행해도 됩니다.
- 더미 데이터 계정은 로그인할 수 없으므로, 로그인은 회원가입으로 만든 계정으로 합니다.

### 3. 환경변수 (`.env`)

프로젝트 루트에 `.env`를 만듭니다. `application.yml`이 이 파일을 읽습니다. `.env`는 커밋하지 않습니다.

```dotenv
SERVER_PORT=8881
DB_DRIVER_NAME=org.mariadb.jdbc.Driver
DB_URL=jdbc:mariadb://localhost:3306/modooonsil
DB_USERNAME=YOUR_DB_USERNAME
DB_PASSWORD=YOUR_DB_PASSWORD
JWT_SECRET_KEY=YOUR_JWT_SECRET_KEY
JWT_EXPIRATION_MS=1800000
JWT_TOKEN_PREFIX=Bearer
JWT_HEADER_NAME=Authorization
SWAGGER_ENABLED=true
GEMINI_API_KEY=YOUR_GEMINI_API_KEY
UPLOAD_DIR=uploads
```

`JWT_SECRET_KEY`는 필수입니다. 나머지 `JWT_*` 항목은 없으면 위 값을 기본으로 씁니다.

요청별 JWT 인증 로그까지 보려면 `LOG_LEVEL=DEBUG`를 추가합니다. (기본 `INFO`)

`SWAGGER_ENABLED`는 로컬에서만 `true`로 둡니다. 
- 비우면 `false`라서 운영(EC2)에서는 Swagger 문서와 화면이 등록되지 않습니다.

`GEMINI_API_KEY`는 AI 작성 기능에 필요합니다. 비워도 서버는 뜨지만 AI 작성 요청은 실패합니다. 

- 모델은 `GEMINI_MODEL`로 바꿀 수 있습니다.

`UPLOAD_DIR`은 작업 사진을 저장할 폴더입니다. 비우면 프로젝트 루트의 `uploads/`를 씁니다.

- 사진은 한 장 10MB, 한 번에 50MB까지 올릴 수 있습니다.

`SERVER_PORT`를 비우면 8881을 씁니다. 
- FE 서버는 기본으로 `http://localhost:8881`에 `/api`를 프록시합니다.

### 4. 실행 · 테스트

```bash
./gradlew bootRun     # Windows: .\gradlew.bat bootRun
./gradlew test        # Windows: .\gradlew.bat test
```

테스트는 `.env`의 DB 대신 내장 MariaDB를 띄우고 `schema.sql`·`fixtures.sql`로 매번 새로 만듭니다.

### Docker로 실행

```bash
docker build -t modooonsil-be .
docker run --rm -p 8881:8881 --env-file .env -e UPLOAD_DIR=/app/uploads -v ./uploads:/app/uploads modooonsil-be
```

- 이미지 빌드에서는 테스트를 건너뜁니다 (`bootJar -x test`).
- 컨테이너 안의 `localhost`는 컨테이너 자신입니다. `.env`의 `DB_URL`은 DB가 있는 주소(같은 compose면 서비스 이름, 내 PC의 DB면 `host.docker.internal`)로 바꿉니다.
- 사진이 컨테이너와 함께 지워지지 않도록 `/app/uploads`에 볼륨을 연결합니다.
- MariaDB도 컨테이너로 띄우면 `schema.sql`, `crop.sql`을 `/docker-entrypoint-initdb.d`에 연결해 초기 데이터를 넣습니다. 이름순으로 실행되므로 번호를 붙이고, DB 볼륨이 비어 있는 첫 실행 때만 적용됩니다.

```yaml
# docker-compose.yml의 db.volumes (compose 파일이 저장소 상위 폴더에 있을 때)
- ./ModooOnsil_BE/.github/sql/schema.sql:/docker-entrypoint-initdb.d/01-schema.sql:ro
- ./ModooOnsil_BE/.github/sql/crop.sql:/docker-entrypoint-initdb.d/02-crop.sql:ro
```

### 5. API 문서 (Swagger)

`SWAGGER_ENABLED=true`로 실행한 뒤 http://localhost:8881/swagger-ui.html 에 접속합니다.
OpenAPI JSON은 `/v3/api-docs`입니다.

1. `01. 인증·회원`의 로그인을 실행하고, 응답 헤더 `Authorization`의 `Bearer ` 뒤 토큰 값을 복사합니다.
2. 오른쪽 위 Authorize에 토큰만 붙여 넣으면 나머지 API를 호출할 수 있습니다.

컨트롤러별 문서는 같은 controller 패키지의 `*ApiDocs` 인터페이스에, 공통 설정은 `common/swagger`에 있습니다. 수정 API는 PUT만 씁니다.

## 폴더 구조

```text
src/
    ├── main/
    │   ├── java/kr/swdl/modooonsil/
    │   │   ├── common/        # 공통 DTO, swagger 설정, storage(사진 저장), taskGenerator(Gemini 호출)
    │   │   ├── security/      # JWT 로그인, 접근 제어 (SecurityConfig)
    │   │   ├── member/        # 회원·농장 정보
    │   │   ├── cultivation/   # plan(작기계획), diary(재배일지·작업·사진·AI 초안), template(작업 템플릿)
    │   │   ├── greenhouse/    # 온실
    │   │   ├── environment/   # 환경변화 이력·환경 이슈
    │   │   └── cropstandard/  # 품목·생육단계별 환경기준
    │   └── resources/
    │       ├── mappers/       # MyBatis SQL 매퍼 XML
    │       ├── prompts/       # AI 작성 프롬프트·응답 스키마
    │       └── application.yml
    └── test/                  # 도메인별 테스트
        └── java/kr/swdl/modooonsil/
            ├── common/        # 공통 DTO, swagger(문서 설정), storage(사진 저장), taskGenerator(Gemini 호출)
            ├── security/      # JWT 로그인, 접근 제어 (SecurityConfig)
            ├── member/        # 회원·농장 정보
            ├── cultivation/   # plan(작기계획), diary(재배일지·작업·사진·AI 초안), template(작업 템플릿)
            ├── greenhouse/    # 온실
            ├── environment/   # 환경변화 이력·환경 이슈
            └── cropstandard/  # 품목·생육단계별 환경기준

```

각 도메인은 `controller` / `service` / `repository` / `domain`(또는 `dto`)으로 나뉩니다.

## 브랜치 · PR 규칙

- 기본 브랜치는 `dev`입니다. 작업 브랜치를 만들어 `dev`로 PR을 올립니다.
- 커밋·PR 제목: `말머리: 내용 (MOD-xxx)` 예) `feat: 재배일지 임시저장 API 추가 (MOD-12)`
  - 말머리: `feat`, `fix`, `refactor`, `chore`, `docs` 등
  - Jira 이슈 키는 `MOD-xxx`를 씁니다.
- PR 본문은 `.github/PULL_REQUEST_TEMPLATE.md` 양식을 따르고, 올리기 전에 `./gradlew build`가 통과하는지 확인합니다.

## 배포

CI/CD는 추후 구성합니다.
