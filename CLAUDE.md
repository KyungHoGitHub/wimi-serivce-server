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
- 알려진 불일치(2026-12 기준): 앱 `src/api/trip/diary/diary.ts`의 다이어리 생성(`POST /travel/{region}/{city}/diaries`, multipart)·수정(`PUT /diaries/{id}`)에 대응하는 서버 API가 없다. `DiaryController`는 `@RequestMapping("/api") + @PostMapping()`에 `@RequestBody`로 받고 미구현 상태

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

## 4. 작업 규칙

- **기존 설정·마이그레이션·환경변수를 임의로 변경하지 않는다.**
  - `application*.yaml`, `build.gradle`, `Dockerfile`, 워크플로, `.env`, `public.pem` 수정은 사용자 요청이 있을 때만.
  - 이미 적용된 Flyway 파일(`V1~V3`)은 절대 수정하지 않는다. 스키마 변경이 필요하면 새 버전(`V4__설명.sql` …)을 추가하되, 먼저 제안하고 승인 후 작성한다.
  - 설정 파일의 비밀값(키·비밀번호 등)을 출력·복사·커밋하지 않는다.
- **큰 구조 변경이나 여러 파일 수정 전에는 먼저 구현 계획(Plan)을 제안**하고 승인 후 진행한다 (변경 대상 파일, 접근 방식, 영향 범위 포함).
- 기존 컨벤션을 따른다: 도메인별 패키지, `Service` 인터페이스 + `ServiceImpl`, 응답은 `CommonResponse`/`SuccessCode`, 예외는 `common/exception` + `GlobalExceptionHandler`, 엔티티 시간 필드는 `BaseTimeEntity`.
- **작업 후에는 수정한 파일 목록과 각 변경 이유를 요약**해서 보고한다. 빌드/테스트를 실행했다면 결과도 함께 적는다.
