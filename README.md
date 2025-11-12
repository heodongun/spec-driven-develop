# Kotlin + Ktor 게시판 프로젝트

Kotlin과 Ktor를 학습하기 위한 RESTful API 게시판 시스템입니다.

## 🎯 프로젝트 목적

- **Kotlin 관용적 패턴** 학습
- **Ktor 프레임워크** 이해
- **헥사고날 아키텍처** 적용
- **코루틴** 활용
- **Exposed ORM** 사용
- **Koin DI** 적용

## 🏗️ 기술 스택

### 핵심 기술
- **Kotlin 1.9+**: JVM 기반 언어, 코루틴 지원
- **Ktor 2.3+**: 비동기 웹 프레임워크
- **Exposed 0.44+**: Kotlin DSL 기반 ORM
- **MySQL 8.0+**: 관계형 데이터베이스
- **Koin 3.5+**: 경량 의존성 주입 프레임워크

### 인프라
- **Docker & Docker Compose**: 컨테이너화
- **HikariCP**: 커넥션 풀 관리

## 📁 프로젝트 구조 (헥사고날 아키텍처)

```
src/main/kotlin/com/example/board/
├── domain/                    # 도메인 코어
│   ├── model/                # 도메인 모델 (Board, BoardId, Result)
│   ├── port/
│   │   ├── input/           # Primary Ports (UseCase 인터페이스)
│   │   └── output/          # Secondary Ports (Repository 인터페이스)
│   └── service/             # UseCase 구현 (BoardService)
│
├── adapter/                  # 어댑터
│   ├── input/               # Primary Adapters
│   │   └── rest/           # REST API (BoardController, DTO)
│   └── output/              # Secondary Adapters
│       ├── persistence/     # 데이터베이스 (BoardRepositoryAdapter)
│       └── time/           # 시간 제공자 (SystemTimeProvider)
│
└── common/                   # 공통 유틸리티
    ├── di/                  # Koin 모듈
    ├── extension/           # Kotlin 확장 함수
    └── config/              # 설정
```

## 🚀 실행 방법

### Docker Compose 사용 (권장)

```bash
# 전체 스택 실행 (MySQL + 애플리케이션)
docker-compose up -d

# 로그 확인
docker-compose logs -f app

# 종료
docker-compose down

# 볼륨까지 삭제
docker-compose down -v
```

### 로컬 실행

```bash
# MySQL 실행 (Docker)
docker run -d \
  --name board-mysql \
  -e MYSQL_ROOT_PASSWORD=rootpassword \
  -e MYSQL_DATABASE=board_db \
  -e MYSQL_USER=board_user \
  -e MYSQL_PASSWORD=board_password \
  -p 3306:3306 \
  mysql:8.0

# 애플리케이션 실행
./gradlew run
```

## 📡 API 엔드포인트

### 게시글 생성
```bash
curl -X POST http://localhost:8080/api/boards \
  -H "Content-Type: application/json" \
  -d '{
    "title": "게시글 제목",
    "content": "게시글 내용",
    "author": "작성자"
  }'
```

### 게시글 목록 조회
```bash
curl http://localhost:8080/api/boards?page=1&size=10
```

### 게시글 상세 조회
```bash
curl http://localhost:8080/api/boards/1
```

### 게시글 수정
```bash
curl -X PUT http://localhost:8080/api/boards/1 \
  -H "Content-Type: application/json" \
  -d '{
    "title": "수정된 제목",
    "content": "수정된 내용"
  }'
```

### 게시글 삭제
```bash
curl -X DELETE http://localhost:8080/api/boards/1
```

## 📚 학습 문서

프로젝트에서 사용된 기술과 패턴을 정리한 학습 문서입니다.

- **[kotlin-patterns.md](docs/kotlin-patterns.md)**: Kotlin 관용적 패턴
  - Data class, Sealed class, Value class
  - 확장 함수, Scope 함수
  - when 표현식, inline 함수
  - DSL 빌더 패턴

- **[ktor-features.md](docs/ktor-features.md)**: Ktor 주요 기능
  - 라우팅 DSL
  - Content Negotiation
  - StatusPages (에러 핸들링)
  - CallLogging, CORS
  - 플러그인 시스템

- **[coroutines-guide.md](docs/coroutines-guide.md)**: 코루틴 가이드
  - suspend 함수
  - Dispatchers (IO, Default)
  - newSuspendedTransaction
  - 구조화된 동시성
  - 예외 처리

- **[exposed-orm.md](docs/exposed-orm.md)**: Exposed ORM
  - DSL API
  - 테이블 정의
  - CRUD 쿼리
  - 트랜잭션 관리
  - 코루틴 통합

- **[hexagonal-architecture.md](docs/hexagonal-architecture.md)**: 헥사고날 아키텍처
  - 포트와 어댑터 패턴
  - 의존성 역전 원칙 (DIP)
  - 도메인 중심 설계
  - 실제 적용 사례

- **[koin-di.md](docs/koin-di.md)**: Koin 의존성 주입
  - Koin DSL 문법
  - single, factory, scoped
  - by inject() 위임 프로퍼티
  - Ktor와 통합
  - 테스트에서 활용

## 🎓 주요 학습 포인트

### 1. Kotlin 관용적 코드
- **Data class**: 불변 객체, copy() 메서드
- **Sealed class**: 타입 안전한 Result 타입
- **Value class**: 타입 안전성 + 성능
- **확장 함수**: 기존 클래스 확장
- **when 표현식**: 타입 안전한 분기

### 2. Ktor 프레임워크
- **DSL 라우팅**: 선언적 API 정의
- **코루틴 통합**: 비동기 처리
- **플러그인 시스템**: 모듈화된 기능
- **Content Negotiation**: 자동 직렬화

### 3. 헥사고날 아키텍처
- **의존성 역전**: 모든 의존성이 Domain을 향함
- **포트와 어댑터**: 인터페이스로 외부 의존성 추상화
- **테스트 용이성**: Mock으로 쉬운 테스트
- **유연성**: 외부 의존성 교체 용이

### 4. 코루틴
- **suspend 함수**: 비동기 코드를 동기 코드처럼
- **Dispatchers**: 작업 유형별 스레드 풀
- **구조화된 동시성**: 안전한 생명주기 관리

### 5. Exposed ORM
- **DSL API**: SQL과 유사한 타입 안전한 쿼리
- **트랜잭션**: 자동 커밋/롤백
- **코루틴 통합**: newSuspendedTransaction

### 6. Koin DI
- **Kotlin DSL**: 선언적 의존성 정의
- **경량**: 리플렉션 없음
- **Ktor 통합**: by inject() 위임 프로퍼티

## 🧪 테스트

```bash
# 테스트 실행
./gradlew test

# 빌드
./gradlew build

# Fat JAR 생성
./gradlew buildFatJar
```

## 📝 라이선스

이 프로젝트는 학습 목적으로 작성되었습니다.

## 🤝 기여

학습 목적 프로젝트이므로 자유롭게 포크하여 사용하세요!
