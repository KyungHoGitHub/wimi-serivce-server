# CLAUDE.md

## 1. 프로젝트 개요

MSA 구성 중 **service-server**(서비스 도메인 API 서버, 포트 `8082`). 그룹·모임(meeting)·데일리(피드/댓글/좋아요)·캘린더·맛집(foodSpot)·여행(travel/trip)·알림(푸시)·SMS 인증 등 앱 기능 API를 제공한다. 인증은 별도 인증 서버가 발급한 JWT를 공개키(`public.pem`)로 검증만 하며, 회원가입 이벤트는 Kafka(`user.registered`)로 수신해 `userSummary`에 반영한다. `main` 푸시 시 GitHub Actions가 Docker 이미지를 빌드해 Docker Hub(`kyungho12/wimi-service-server`)로 푸시한다.

### 디렉터리 구조

```
.
├── build.gradle / settings.gradle / gradlew   # Gradle 빌드 (wrapper 9.3.0)
├── Dockerfile                                  # gradle:jdk17 빌드 → temurin:17-jre 실행, EXPOSE 8082
├── .github/workflows/workflow.yml              # main 푸시 시 Docker 이미지 빌드·푸시
├── public.pem                                  # JWT 검증용 공개키
├── .env                                        # 로컬 환경변수 (git 미추적, spring-dotenv로 로드)
└── src
    ├── main/java/com/example/service
    │   ├── ServiceApplication.java, HealthController.java
    │   ├── config/        # Security, JWT(jwt/), Kafka, S3, Swagger, Jackson, Async, Web, SolaApi
    │   ├── filter/        # JwtAuthFilter
    │   ├── common/        # response(CommonResponse, SliceResponse, SuccessCode), exception(GlobalExceptionHandler 등), entity(BaseTimeEntity)
    │   └── domain/        # 기능별 패키지 (Entity/Controller/Repository/Service/ServiceImpl/DTO)
    │       ├── group, groupMember, groupInvite, groupApplicaion
    │       ├── meeting, meetingDetail, meetingParticipant, meetingApplication
    │       ├── daily, dailyComment, dailyLike, dailyImage, dailyApplicaion
    │       ├── calendarEvent, foodSpot, travel(region/place/diary), trip
    │       ├── notification(application: 푸시 리스너), expo(Expo 푸시), sms, kakao
    │       ├── image, s3, log(ActivityLog), userSummary, kafka(UserEventConsumer)
    ├── main/resources
    │   ├── application.yaml          # 기본(배포/Docker) 프로필
    │   ├── application-local.yaml    # local 프로필
    │   └── db/migration/V1~V3__*.sql # Flyway 마이그레이션
    └── test/java/.../ServiceApplicationTests.java
```

> 패키지명 오타(`groupApplicaion`, `dailyApplicaion`, `daily/domain/evnet`, `S3Serivce`)는 기존 이름이므로 임의로 고치지 않는다.

### 연동 클라이언트 (앱)

- **모바일 앱(wimi)**: `/Users/yugyeongho/appTest` (Expo/React Native). 이 서버의 주 소비자
- 앱은 `src/lib/axios.ts`의 `apiClient`로 이 서버를, `authClient`로 별도 인증 서버를 호출한다. 401 응답 시 앱이 인증 서버에서 토큰을 재발급받아 재시도하므로 **인증 실패는 401로 응답**해야 한다
- 앱은 응답 본문을 `res.data.data`로 읽는다 → `CommonResponse { status, message, data }` 형태를 유지한다. 목록 페이징은 `SliceResponse` (`{ content, hasNext }`)
- `JwtAuthFilter`는 JWT `sub`를 userId로 넣으므로 컨트롤러에서 `@AuthenticationPrincipal String userId`로 받는다
- 대응 관계: 서버 `domain/<도메인>` ↔ 앱 `src/api/<도메인>`, `src/hooks/<도메인>` (예외: 서버 `travel/` ↔ 앱 `trip/`)
- **API 경로·필드명·multipart 여부를 바꾸면 앱 호출부도 함께 확인**하고 영향 범위를 보고한다. 새 API를 만들 때는 앱의 기존 호출 코드(`src/api/...`)를 먼저 확인해 맞춘다
- 앱의 여행 API URL은 `src/api/trip/endpoints.ts`(`TRIP_ENDPOINT`)에 모여 있다. 서버 경로를 정하기 전에 여기부터 확인한다
- 알려진 불일치(2026-12-17 기준):
  - 다이어리 **수정의 이미지 처리**: 앱은 기존 사진을 `mainImageUrl`(문자열)로, 새 사진을 `mainImage`(파일)로 보내고 **아무것도 보내지 않으면 삭제**로 본다. 서버(`DiaryUpdateRequestDTO`)는 미전송을 **유지**, `remove*Image=true`를 삭제로 처리한다 → 앱에서 사진을 지워도 서버에 남는다
  - 다이어리 **생성 응답**: 앱은 `res.data as { id }`로 읽지만 서버는 `CommonResponse.data.diaryId`로 반환한다

### 게이트웨이 라우팅

- `../../gateway/nginx.conf`(nginx, 호스트 `8080`)는 `/api/`, `/send`, `/verify`, Swagger 경로만 이 서버로 넘긴다 → **새 API 경로는 `/api/`로 시작**해야 한다 (`/travel/...`처럼 접두어가 없으면 게이트웨이에서 404)
- 로컬 디버깅 시 앱이 `http://<PC IP>:8082`로 서버에 직접 붙기도 한다. 이때도 경로는 `/api/...` 그대로다

### travel 도메인 (여행 다이어리)

- 패키지 `domain/travel/{region,place,diary}`. `domain/trip/`은 비어 있다(미사용)
- 엔티티 `Diary` ↔ 테이블 **`trip_diary`**, 템플릿 enum `Template`(SIMPLE/BASIC/DETAIL, 섹션 구성은 `hasSub()`/`hasThird()`). 클래스명과 테이블명 차이는 의도된 것이므로 바꾸지 않는다
- API 경로 규칙
  - 장소 단위: `/api/travel/{regionCode}/{placeCode}/diaries` — 목록(GET, `SliceResponse`), 생성(POST, multipart)
  - 다이어리 단위: `/api/travel/diaries/{diaryId}` — 상세(GET), 수정(PUT, multipart), 삭제(DELETE)
- 장소 조회는 지역·장소 조합과 노출 여부(`is_active`)까지 확인한다(`findActivePlace`, 없으면 `PlaceNotFoundException` 404)
- 다이어리 단위 API는 `findByIdAndCreatedBy`로 **본인 것만** 처리하고, 없거나 남의 것이면 둘 다 `DiaryNotFoundException`(404)로 응답한다(존재 여부 비노출)
- 템플릿에 없는 섹션(서브/서드)은 엔티티가 null로 비우고, 그 섹션의 이미지는 업로드하지 않는다

## 2. 기술 스택

| 구분 | 내용 |
|---|---|
| 언어 | Java 17 (Gradle toolchain) |
| 프레임워크 | Spring Boot 4.0.3 (webmvc, data-jpa, security, validation, devtools), Lombok |
| DB | PostgreSQL (JPA/Hibernate, `ddl-auto: none`) |
| 마이그레이션 | Flyway 11.3.4 (`classpath:db/migration`, baseline 1, local 프로필은 비활성) |
| 캐시 | Redis (spring-data-redis) |
| 메시지큐 | Kafka (spring-kafka, consumer group `service-server`, 토픽 `user.registered`) |
| 인증 | Spring Security + JWT(jjwt 0.12.6), RSA 공개키 검증 (`JwtAuthFilter`) |
| 스토리지 | AWS S3 (spring-cloud-starter-aws 2.2.6) |
| 외부 연동 | Solapi SMS, Twilio SDK, Kakao API, Expo 푸시 알림 |
| API 문서 | springdoc-openapi 2.8.0 — `/swagger-ui.html`, `/api-docs` |
| 설정 | spring-dotenv(`.env`) + 환경변수(`DB_HOST`, `DB_NAME`, `DB_USER`, `REDIS_HOST`, `CLOUD_AWS_*` 등) |
| 빌드/배포 | Gradle 9.3.0 wrapper, Docker 멀티스테이지, GitHub Actions → Docker Hub |

## 3. 빌드·실행·테스트

```bash
./gradlew build                 # 컴파일 + 테스트 + bootJar
./gradlew bootJar -x test       # Dockerfile과 동일한 방식(테스트 제외)
./gradlew test                  # JUnit 5 테스트
./gradlew bootRun --args='--spring.profiles.active=local'   # 로컬 실행 (Postgres localhost:5435, Kafka localhost:9092, Redis localhost:6379 필요)
docker build -t service-server .                            # 이미지 빌드
```

- 기본 프로필은 `DB_*` 환경변수와 Kafka `kafka:29092`(Docker 네트워크)를 전제로 한다.
- 현재 테스트는 `contextLoads` 1개뿐이며 DB·Kafka·Redis 연결이 필요할 수 있다.

### 로컬 실행 주의

- Postgres·Kafka·Redis는 상위 `docker-compose.yml`의 컨테이너(`postgres` 5435, `kafka` 9092, `redis` 6379)를 쓴다. Docker의 `service-server` 컨테이너가 떠 있으면 8082가 겹치므로 하나만 띄운다
- `application.yaml`의 AWS 키 플레이스홀더에 공백이 있어(`${ CLOUD_AWS_CREDENTIALS_ACCESS_KEY }`) `.env` 값과 매칭되지 않아 기동이 실패한다. 설정 파일은 고치지 말고, 실행 시 `CLOUD_AWS_CREDENTIALS_ACCESSKEY`·`CLOUD_AWS_CREDENTIALS_SECRETKEY` 환경변수로 넘겨 우회한다 (비밀값은 출력하지 않는다)
- local 프로필 multipart 한도는 요청당 10MB(기본 프로필은 파일 20MB/요청 50MB)
- 로컬 DB 확인: `docker exec -i postgres sh -c 'psql -U "$POSTGRES_USER" -d service_db'` (기본 DB `auth_db`가 아니라 `service_db`)

### API 검증·디버깅

- JWT는 인증 서버가 개인키로 서명하므로 이 저장소에서 만들 수 없다. 인증이 필요한 API의 실제 호출은 사용자가 준 테스트 토큰이나 사용자의 직접 확인으로만 검증한다
- 경로 등록 여부는 인증 없이 `GET /api-docs`(springdoc)로 확인할 수 있다
- **컨트롤러 전에 실패한 오류는 403으로 보인다.** `sendError`로 처리되는 404·405·415·업로드 크기 초과 등은 `/error`로 재전달되는데 `/error`가 `permitAll`에 없어 403(빈 본문)이 된다. 토큰이 없을 때도 401이 아니라 403이다(앱의 "인증 실패는 401" 전제와 다름). 403이 나오면 로그의 `요청 URI:`와 `Resolved [...]` 경고로 실제 원인을 확인한다
- `@Valid` 검증 실패는 메서드 본문 실행 전에 400으로 응답하므로 컨트롤러 브레이크포인트에 도달하지 않는다. `GlobalExceptionHandler`나 IntelliJ 예외 브레이크포인트로 잡는다

## 4. 작업 규칙

- **기존 설정·마이그레이션·환경변수를 임의로 변경하지 않는다.**
  - `application*.yaml`, `build.gradle`, `Dockerfile`, 워크플로, `.env`, `public.pem` 수정은 사용자 요청이 있을 때만.
  - 이미 적용된 Flyway 파일(`V1~V3`)은 절대 수정하지 않는다. 스키마 변경이 필요하면 새 버전(`V4__설명.sql` …)을 추가하되, 먼저 제안하고 승인 후 작성한다.
  - `region`, `place`, `trip_diary` 테이블은 Flyway가 아니라 **수동 DDL로 생성**되어 있다(마이그레이션 이력과 실제 스키마 불일치). 운영 배포 전에는 이 테이블들의 `V4` 마이그레이션(`IF NOT EXISTS`)이 필요하다. DDL은 PostgreSQL 문법, 기존 테이블 스타일(`bigint GENERATED BY DEFAULT AS IDENTITY`, `created_at`/`updated_at NOT NULL DEFAULT CURRENT_TIMESTAMP`, `COMMENT`)을 따른다
  - 설정 파일의 비밀값(키·비밀번호 등)을 출력·복사·커밋하지 않는다.
- **큰 구조 변경이나 여러 파일 수정 전에는 먼저 구현 계획(Plan)을 제안**하고 승인 후 진행한다 (변경 대상 파일, 접근 방식, 영향 범위 포함).
- 기존 컨벤션을 따른다: 도메인별 패키지, `Service` 인터페이스 + `ServiceImpl`, 응답은 `CommonResponse`/`SuccessCode`, 예외는 `common/exception` + `GlobalExceptionHandler`, 엔티티 시간 필드는 `BaseTimeEntity`.
  - `BaseTimeEntity`를 상속한 엔티티의 테이블에는 `created_at`·`updated_at` 컬럼이 반드시 있어야 한다(없으면 조회 시 오류)
  - `GlobalExceptionHandler`는 `IllegalArgumentException`(엔티티 도메인 검증)과 `MethodArgumentTypeMismatchException`을 전역으로 400 처리한다
- **multipart 요청**(이미지 업로드 API) 규칙
  - 컨트롤러: `consumes = MediaType.MULTIPART_FORM_DATA_VALUE` + `@Valid @ModelAttribute` (`@RequestBody` 아님)
  - DTO: `@Getter @Setter @NoArgsConstructor`(폼 필드는 setter로 바인딩), `LocalDate`에는 `@DateTimeFormat(iso = DateTimeFormat.ISO.DATE)`
  - enum을 대소문자 구분 없이 받으려면 `Converter<String, Enum>` `@Component`를 둔다(예: `TemplateConverter`, Spring Boot가 MVC에 자동 등록). JSON(`@RequestBody`)에는 적용되지 않는다
- **S3 이미지 정리**: 업로드는 트랜잭션 안에서 하고, 트랜잭션 결과에 맞춰 정리한다 — 롤백 시 이번 요청에서 새로 올린 이미지 삭제, 커밋 후 교체·삭제된 기존 이미지 삭제, S3 삭제 실패는 로그만 남긴다(`DiaryServiceImpl.registerS3Cleanup` 참고)
- **작업 후에는 수정한 파일 목록과 각 변경 이유를 요약**해서 보고한다. 빌드/테스트를 실행했다면 결과도 함께 적는다.
