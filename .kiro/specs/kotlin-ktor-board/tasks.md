# 구현 계획

- [x] 1. 프로젝트 초기 설정 및 빌드 구성
  - Gradle Kotlin DSL로 build.gradle.kts 작성
  - 필요한 의존성 추가 (Ktor, Exposed, Koin, MySQL, HikariCP)
  - settings.gradle.kts 설정
  - 프로젝트 패키지 구조 생성 (domain, adapter, common)
  - _요구사항: 8.1, 8.2_

- [x] 2. 도메인 코어 구현
  - [x] 2.1 도메인 모델 작성
    - BoardId value class 구현 (타입 안전성)
    - Board 엔티티 구현 (data class, 유효성 검증, update 메서드)
    - Result sealed class 구현 (Success, Error, map/onSuccess/onError 확장)
    - ErrorCode enum 정의
    - _요구사항: 8.1, 8.3, 8.5_
  
  - [x] 2.2 Primary Ports (입력 포트) 인터페이스 정의
    - CreateBoardUseCase 인터페이스 및 CreateBoardCommand 작성
    - GetBoardUseCase 인터페이스 작성
    - ListBoardsUseCase 인터페이스 및 ListBoardsQuery, BoardPage 작성
    - UpdateBoardUseCase 인터페이스 및 UpdateBoardCommand 작성
    - DeleteBoardUseCase 인터페이스 작성
    - _요구사항: 1.1, 2.1, 3.1, 4.1, 5.1_
  
  - [x] 2.3 Secondary Ports (출력 포트) 인터페이스 정의
    - BoardRepository 인터페이스 작성 (save, findById, findAll, count, update, deleteById)
    - TimeProvider 인터페이스 작성
    - _요구사항: 6.1, 6.2_
  
  - [x] 2.4 도메인 서비스 구현 (UseCase 구현체)
    - BoardService 클래스 작성 (모든 UseCase 인터페이스 구현)
    - 게시글 생성 로직 (유효성 검증, 도메인 모델 생성)
    - 게시글 조회 로직 (단건, 목록, 페이지네이션)
    - 게시글 수정 로직 (도메인 모델의 update 메서드 활용)
    - 게시글 삭제 로직
    - Result 타입으로 성공/실패 처리
    - _요구사항: 1.1, 1.2, 2.1, 2.2, 3.1, 3.2, 4.1, 4.2, 5.1, 5.2_

- [x] 3. Secondary Adapter - Persistence 구현
  - [x] 3.1 데이터베이스 엔티티 및 설정
    - BoardEntity (Exposed Table) 정의
    - DatabaseConfig 클래스 작성 (HikariCP 설정)
    - dbQuery 확장 함수 작성 (newSuspendedTransaction 활용)
    - _요구사항: 6.1, 6.2, 6.3, 8.4_
  
  - [x] 3.2 Repository Adapter 구현
    - BoardRepositoryAdapter 클래스 작성 (BoardRepository 인터페이스 구현)
    - Exposed DSL로 CRUD 쿼리 작성 (insert, select, update, delete)
    - BoardEntityMapper 작성 (ResultRow → Board 변환)
    - 예외를 Result 타입으로 변환
    - _요구사항: 1.1, 2.1, 3.1, 4.1, 5.1, 6.1, 6.2, 8.4_
  
  - [x] 3.3 TimeProvider 구현
    - SystemTimeProvider 클래스 작성 (LocalDateTime.now() 반환)
    - _요구사항: 1.4, 4.2_

- [x] 4. Primary Adapter - REST API 구현
  - [x] 4.1 DTO 및 Mapper 작성
    - CreateBoardRequest, UpdateBoardRequest 작성 (@Serializable)
    - BoardResponse, BoardListResponse, BoardSummaryResponse 작성
    - ErrorResponse 작성
    - BoardDtoMapper 작성 (Request → Command, Domain → Response 변환)
    - _요구사항: 1.1, 1.2, 2.1, 2.2, 3.1, 3.3, 4.1, 4.4, 7.2_
  
  - [x] 4.2 REST Controller 구현
    - BoardController 클래스 작성 (모든 UseCase 의존성 주입)
    - POST /api/boards 엔드포인트 (게시글 생성)
    - GET /api/boards 엔드포인트 (목록 조회, 페이지네이션)
    - GET /api/boards/{id} 엔드포인트 (상세 조회)
    - PUT /api/boards/{id} 엔드포인트 (수정)
    - DELETE /api/boards/{id} 엔드포인트 (삭제)
    - Result 타입에 따른 HTTP 상태 코드 응답
    - _요구사항: 1.1, 1.2, 1.3, 2.1, 2.2, 2.3, 2.4, 3.1, 3.2, 3.3, 4.1, 4.3, 4.4, 5.1, 5.2, 5.3, 7.1_

- [x] 5. Koin 의존성 주입 설정
  - [x] 5.1 Koin 모듈 정의
    - AppModule.kt 작성 (module { } DSL 사용)
    - Secondary Adapters 빈 등록 (BoardRepositoryAdapter, SystemTimeProvider)
    - Domain Services 빈 등록 (BoardService, 모든 UseCase 인터페이스)
    - Mappers 빈 등록 (BoardDtoMapper)
    - Primary Adapters 빈 등록 (BoardController)
    - single, factory 스코프 적절히 사용
    - _요구사항: 8.1, 8.2_

- [x] 6. Ktor 애플리케이션 설정
  - [x] 6.1 플러그인 설정
    - ContentNegotiation 플러그인 (kotlinx.serialization JSON)
    - CallLogging 플러그인 (요청/응답 로깅)
    - StatusPages 플러그인 (전역 예외 처리)
    - CORS 플러그인 설정
    - _요구사항: 7.1, 7.2, 7.3, 7.4_
  
  - [x] 6.2 Application.kt 작성
    - main 함수 작성 (embeddedServer 설정)
    - Koin 초기화 (install(Koin))
    - DatabaseConfig 초기화
    - 플러그인 설정 호출
    - 라우팅 설정 (BoardController 주입 및 라우트 등록)
    - _요구사항: 6.1, 6.4, 7.4_
  
  - [x] 6.3 설정 파일 작성
    - application.conf 작성 (Ktor 설정, 데이터베이스 설정)
    - logback.xml 작성 (로깅 설정)
    - _요구사항: 7.4_

- [x] 7. Kotlin 확장 함수 및 유틸리티
  - ApplicationCall.respondError 확장 함수 (ErrorCode → HttpStatusCode 매핑)
  - Application.getDatabaseConfig 확장 함수 (환경 변수 또는 설정 파일에서 DB 설정 읽기)
  - _요구사항: 7.1, 7.2, 8.2_

- [x] 8. Docker 및 인프라 설정
  - [x] 8.1 Dockerfile 작성
    - 멀티 스테이지 빌드 (Gradle 빌드 → JRE 실행)
    - Fat JAR 생성 및 실행
    - _요구사항: 6.1_
  
  - [x] 8.2 docker-compose.yml 작성
    - MySQL 서비스 정의 (환경 변수, 볼륨, 헬스체크)
    - 애플리케이션 서비스 정의 (빌드, 포트, 환경 변수, depends_on)
    - _요구사항: 6.1, 6.2, 6.3_

- [x] 9. 학습 문서 작성
  - [x] 9.1 kotlin-patterns.md 작성
    - Data class, Sealed class, Value class 설명
    - 확장 함수, Scope 함수 사용 예시
    - when 표현식, inline 함수 설명
    - DSL 빌더 패턴 정리
    - 프로젝트에서 사용된 실제 코드 예시 포함
    - _요구사항: 8.1, 8.2, 8.3, 8.5_
  
  - [x] 9.2 ktor-features.md 작성
    - 라우팅 DSL 설명 및 예시
    - Content Negotiation, StatusPages, CallLogging 설명
    - 플러그인 시스템 설명
    - 프로젝트에서 사용된 실제 코드 예시 포함
    - _요구사항: 7.1, 7.4, 8.2_
  
  - [x] 9.3 coroutines-guide.md 작성
    - suspend 함수 기본 개념
    - Dispatchers 설명 (IO, Default)
    - newSuspendedTransaction 사용법
    - 프로젝트에서 사용된 실제 코드 예시 포함
    - _요구사항: 8.4_
  
  - [x] 9.4 exposed-orm.md 작성
    - Exposed DSL 기본 문법
    - 테이블 정의, CRUD 쿼리 작성법
    - 트랜잭션 관리 및 코루틴 통합
    - 프로젝트에서 사용된 실제 코드 예시 포함
    - _요구사항: 8.4_
  
  - [x] 9.5 hexagonal-architecture.md 작성
    - 포트와 어댑터 패턴 개념 설명
    - 의존성 역전 원칙 (DIP) 설명
    - 도메인 중심 설계의 장점
    - 프로젝트 구조 및 의존성 방향 다이어그램
    - 실제 프로젝트 적용 사례 및 코드 예시
    - 장단점 및 적용 시기
    - _요구사항: 8.1_
  
  - [x] 9.6 koin-di.md 작성
    - Koin DSL 기본 문법 (module, single, factory, scoped)
    - by inject() 위임 프로퍼티 설명
    - get() 함수, named() 한정자 사용법
    - Ktor와 Koin 통합 방법
    - 테스트에서 Koin 활용 (Mock 주입)
    - 프로젝트에서 사용된 실제 코드 예시 포함
    - _요구사항: 8.1, 8.2_

- [x] 10. 프로젝트 실행 및 검증
  - docker-compose up으로 전체 스택 실행
  - API 엔드포인트 테스트 (curl 또는 Postman)
  - 게시글 생성, 조회, 수정, 삭제 기능 검증
  - 로그 확인 (요청/응답, 데이터베이스 쿼리)
  - _요구사항: 1.1, 1.2, 2.1, 3.1, 4.1, 5.1, 6.1, 7.4_
