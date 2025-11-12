# 설계 문서

## 개요

Kotlin과 Ktor를 활용한 RESTful API 게시판 시스템입니다. 코루틴 기반의 비동기 처리, Exposed ORM을 통한 타입 안전한 데이터베이스 접근, 그리고 Kotlin의 관용적 표현을 최대한 활용하여 학습 목적에 최적화된 구조로 설계합니다.

## 기술 스택

### 핵심 기술
- **Kotlin 1.9+**: JVM 기반 언어, 코루틴 지원
- **Ktor 2.3+**: 비동기 웹 프레임워크
- **Exposed 0.44+**: Kotlin DSL 기반 ORM
- **MySQL 8.0+**: 관계형 데이터베이스
- **HikariCP**: 커넥션 풀 관리

### 추가 라이브러리
- **kotlinx.serialization**: JSON 직렬화/역직렬화
- **Logback**: 로깅 프레임워크
- **kotlinx.datetime**: 날짜/시간 처리
- **Koin**: Kotlin 전용 경량 의존성 주입 프레임워크
- **Koin**: 경량 의존성 주입 프레임워크

### 인프라
- **Docker**: 애플리케이션 컨테이너화
- **Docker Compose**: MySQL과 애플리케이션 오케스트레이션
- **MySQL 8.0 Container**: 개발 환경 데이터베이스

## 아키텍처

### 헥사고날 아키텍처 (Ports and Adapters)

이 프로젝트는 헥사고날 아키텍처를 적용하여 비즈니스 로직을 외부 의존성으로부터 완전히 분리합니다.

```
                    ┌─────────────────────────────────┐
                    │      Primary Adapters           │
                    │   (Driving/Input Side)          │
                    │                                 │
                    │  ┌──────────────────────┐      │
                    │  │   REST API (Ktor)    │      │
                    │  │  BoardController.kt  │      │
                    │  └──────────┬───────────┘      │
                    └─────────────┼──────────────────┘
                                  │
                    ┌─────────────▼──────────────────┐
                    │      Primary Ports             │
                    │    (Input Ports)               │
                    │                                │
                    │  ┌──────────────────────┐     │
                    │  │  BoardUseCase.kt     │     │
                    │  │  (Interface)         │     │
                    │  └──────────────────────┘     │
                    └─────────────┬──────────────────┘
                                  │
        ┌─────────────────────────▼─────────────────────────┐
        │              Domain Core (Hexagon)                │
        │           Business Logic & Rules                  │
        │                                                    │
        │  ┌──────────────────────────────────────────┐    │
        │  │      BoardService.kt                     │    │
        │  │   (UseCase Implementation)               │    │
        │  │                                          │    │
        │  │  - 비즈니스 규칙                          │    │
        │  │  - 도메인 로직                            │    │
        │  │  - 외부 의존성 없음                       │    │
        │  └──────────────────────────────────────────┘    │
        │                                                    │
        │  ┌──────────────────────────────────────────┐    │
        │  │      Domain Models                       │    │
        │  │   Board.kt, Result.kt                    │    │
        │  └──────────────────────────────────────────┘    │
        └─────────────────────────┬──────────────────────────┘
                                  │
                    ┌─────────────▼──────────────────┐
                    │    Secondary Ports             │
                    │    (Output Ports)              │
                    │                                │
                    │  ┌──────────────────────┐     │
                    │  │ BoardRepository.kt   │     │
                    │  │   (Interface)        │     │
                    │  └──────────────────────┘     │
                    └─────────────┬──────────────────┘
                                  │
                    ┌─────────────▼──────────────────┐
                    │    Secondary Adapters          │
                    │  (Driven/Output Side)          │
                    │                                │
                    │  ┌──────────────────────┐     │
                    │  │  MySQL Adapter       │     │
                    │  │  (Exposed ORM)       │     │
                    │  │ BoardRepositoryImpl  │     │
                    │  └──────────────────────┘     │
                    └────────────────────────────────┘
```

### 헥사고날 아키텍처의 핵심 개념

1. **Domain Core (육각형 중심)**
   - 비즈니스 로직과 도메인 모델
   - 외부 프레임워크나 라이브러리에 의존하지 않음
   - 순수 Kotlin 코드

2. **Primary Ports (입력 포트)**
   - 애플리케이션이 외부에 제공하는 인터페이스
   - Use Case 인터페이스

3. **Primary Adapters (입력 어댑터)**
   - 외부에서 애플리케이션을 호출하는 방법
   - REST API, CLI, GUI 등

4. **Secondary Ports (출력 포트)**
   - 애플리케이션이 외부 시스템과 통신하기 위한 인터페이스
   - Repository, External API 인터페이스

5. **Secondary Adapters (출력 어댑터)**
   - 외부 시스템과의 실제 통신 구현
   - Database, Message Queue, External API 구현체

### 디렉토리 구조 (헥사고날 아키텍처)

```
src/main/kotlin/com/example/board/
├── Application.kt                          # 애플리케이션 진입점
│
├── domain/                                 # 도메인 코어 (육각형 중심)
│   ├── model/
│   │   ├── Board.kt                       # 게시글 도메인 모델 (엔티티)
│   │   ├── BoardId.kt                     # Value Object
│   │   └── Result.kt                      # 결과 타입 (sealed class)
│   │
│   ├── port/
│   │   ├── input/                         # Primary Ports (입력 포트)
│   │   │   ├── CreateBoardUseCase.kt     # 게시글 생성 유스케이스
│   │   │   ├── GetBoardUseCase.kt        # 게시글 조회 유스케이스
│   │   │   ├── UpdateBoardUseCase.kt     # 게시글 수정 유스케이스
│   │   │   ├── DeleteBoardUseCase.kt     # 게시글 삭제 유스케이스
│   │   │   └── ListBoardsUseCase.kt      # 게시글 목록 유스케이스
│   │   │
│   │   └── output/                        # Secondary Ports (출력 포트)
│   │       ├── BoardRepository.kt         # 저장소 인터페이스
│   │       └── TimeProvider.kt            # 시간 제공 인터페이스
│   │
│   └── service/                            # 도메인 서비스 (유스케이스 구현)
│       └── BoardService.kt                 # 비즈니스 로직 구현
│
├── adapter/                                # 어댑터 계층
│   ├── input/                             # Primary Adapters (입력 어댑터)
│   │   ├── rest/
│   │   │   ├── BoardController.kt        # REST API 컨트롤러
│   │   │   ├── dto/
│   │   │   │   ├── BoardRequest.kt       # 요청 DTO
│   │   │   │   └── BoardResponse.kt      # 응답 DTO
│   │   │   └── mapper/
│   │   │       └── BoardDtoMapper.kt     # DTO ↔ Domain 변환
│   │   │
│   │   └── config/
│   │       ├── RoutingConfig.kt          # 라우팅 설정
│   │       ├── SerializationConfig.kt    # 직렬화 설정
│   │       └── StatusPagesConfig.kt      # 에러 핸들링 설정
│   │
│   └── output/                            # Secondary Adapters (출력 어댑터)
│       ├── persistence/
│       │   ├── BoardRepositoryAdapter.kt  # Repository 구현체
│       │   ├── entity/
│       │   │   └── BoardEntity.kt        # DB 엔티티 (Exposed Table)
│       │   ├── mapper/
│       │   │   └── BoardEntityMapper.kt  # Entity ↔ Domain 변환
│       │   └── config/
│       │       └── DatabaseConfig.kt     # DB 연결 설정
│       │
│       └── time/
│           └── SystemTimeProvider.kt      # 시간 제공 구현체
│
└── common/                                 # 공통 유틸리티
    ├── di/
    │   └── AppModule.kt                   # Koin 모듈 정의
    ├── extension/
    │   └── KtorExtensions.kt              # Ktor 확장 함수
    └── config/
        └── AppConfig.kt                   # 애플리케이션 설정

src/main/resources/
├── application.conf                        # Ktor 설정
└── logback.xml                            # 로깅 설정

프로젝트 루트:
├── Dockerfile                             # 애플리케이션 이미지 정의
├── docker-compose.yml                     # MySQL + App 오케스트레이션
├── build.gradle.kts                       # Gradle Kotlin DSL 빌드 스크립트
└── settings.gradle.kts                    # 프로젝트 설정
```

### 의존성 방향

```
adapter.input (REST)  ──────►  domain.port.input (UseCase)
                                      │
                                      ▼
                              domain.service (구현)
                                      │
                                      ▼
                              domain.port.output (Repository)
                                      ▲
                                      │
adapter.output (MySQL) ───────────────┘
```

**핵심 규칙:**
- Domain은 Adapter를 알지 못함 (의존하지 않음)
- Adapter는 Domain의 Port(인터페이스)에 의존
- 모든 의존성은 Domain을 향함 (의존성 역전 원칙)

## 컴포넌트 및 인터페이스

### 1. 도메인 코어 (Domain Core)

#### Board (domain/model/Board.kt)
```kotlin
data class Board(
    val id: BoardId,
    val title: String,
    val content: String,
    val author: String,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime?
) {
    init {
        require(title.isNotBlank()) { "제목은 필수입니다" }
        require(content.isNotBlank()) { "내용은 필수입니다" }
        require(author.isNotBlank()) { "작성자는 필수입니다" }
    }
    
    fun update(title: String?, content: String?): Board {
        return copy(
            title = title ?: this.title,
            content = content ?: this.content,
            updatedAt = LocalDateTime.now()
        )
    }
}
```

#### BoardId (domain/model/BoardId.kt)
Value Object 패턴:
```kotlin
@JvmInline
value class BoardId(val value: Long) {
    init {
        require(value > 0) { "Board ID는 양수여야 합니다" }
    }
}
```

#### Result (domain/model/Result.kt)
Kotlin의 sealed class를 활용한 결과 타입:
```kotlin
sealed class Result<out T> {
    data class Success<T>(val data: T) : Result<T>()
    data class Error(val message: String, val code: ErrorCode) : Result<Nothing>()
    
    inline fun <R> map(transform: (T) -> R): Result<R> = when (this) {
        is Success -> Success(transform(data))
        is Error -> this
    }
    
    inline fun onSuccess(action: (T) -> Unit): Result<T> {
        if (this is Success) action(data)
        return this
    }
    
    inline fun onError(action: (Error) -> Unit): Result<T> {
        if (this is Error) action(this)
        return this
    }
}

enum class ErrorCode {
    NOT_FOUND,
    VALIDATION_ERROR,
    DATABASE_ERROR,
    INTERNAL_ERROR
}
```

### 2. Primary Ports (입력 포트 - Use Cases)

#### CreateBoardUseCase (domain/port/input/CreateBoardUseCase.kt)
```kotlin
interface CreateBoardUseCase {
    suspend fun execute(command: CreateBoardCommand): Result<Board>
}

data class CreateBoardCommand(
    val title: String,
    val content: String,
    val author: String
)
```

#### GetBoardUseCase (domain/port/input/GetBoardUseCase.kt)
```kotlin
interface GetBoardUseCase {
    suspend fun execute(id: BoardId): Result<Board>
}
```

#### ListBoardsUseCase (domain/port/input/ListBoardsUseCase.kt)
```kotlin
interface ListBoardsUseCase {
    suspend fun execute(query: ListBoardsQuery): Result<BoardPage>
}

data class ListBoardsQuery(
    val page: Int = 1,
    val size: Int = 10
)

data class BoardPage(
    val boards: List<Board>,
    val page: Int,
    val size: Int,
    val total: Long
)
```

#### UpdateBoardUseCase (domain/port/input/UpdateBoardUseCase.kt)
```kotlin
interface UpdateBoardUseCase {
    suspend fun execute(command: UpdateBoardCommand): Result<Board>
}

data class UpdateBoardCommand(
    val id: BoardId,
    val title: String?,
    val content: String?
)
```

#### DeleteBoardUseCase (domain/port/input/DeleteBoardUseCase.kt)
```kotlin
interface DeleteBoardUseCase {
    suspend fun execute(id: BoardId): Result<Unit>
}
```

**Kotlin 학습 포인트:**
- 인터페이스로 유스케이스 정의 (의존성 역전)
- data class로 Command/Query 객체 표현
- sealed class Result로 타입 안전한 결과 처리

### 3. Secondary Ports (출력 포트)

#### BoardRepository (domain/port/output/BoardRepository.kt)
```kotlin
interface BoardRepository {
    suspend fun save(board: Board): Result<Board>
    suspend fun findById(id: BoardId): Result<Board?>
    suspend fun findAll(page: Int, size: Int): Result<List<Board>>
    suspend fun count(): Result<Long>
    suspend fun update(board: Board): Result<Board>
    suspend fun deleteById(id: BoardId): Result<Unit>
}
```

#### TimeProvider (domain/port/output/TimeProvider.kt)
```kotlin
interface TimeProvider {
    fun now(): LocalDateTime
}
```

**Kotlin 학습 포인트:**
- 인터페이스로 외부 의존성 추상화
- suspend 함수로 비동기 처리
- Result 타입으로 실패 가능성 명시
- TimeProvider로 테스트 가능성 향상 (시간 모킹 가능)

### 4. 도메인 서비스 (Use Case 구현)

#### BoardService (domain/service/BoardService.kt)
```kotlin
class BoardService(
    private val repository: BoardRepository,
    private val timeProvider: TimeProvider
) : CreateBoardUseCase, 
    GetBoardUseCase, 
    ListBoardsUseCase, 
    UpdateBoardUseCase, 
    DeleteBoardUseCase {
    
    override suspend fun execute(command: CreateBoardCommand): Result<Board> {
        return try {
            val board = Board(
                id = BoardId(0), // 임시 ID, DB에서 생성됨
                title = command.title,
                content = command.content,
                author = command.author,
                createdAt = timeProvider.now(),
                updatedAt = null
            )
            repository.save(board)
        } catch (e: IllegalArgumentException) {
            Result.Error(e.message ?: "유효하지 않은 입력", ErrorCode.VALIDATION_ERROR)
        } catch (e: Exception) {
            Result.Error("게시글 생성 실패", ErrorCode.DATABASE_ERROR)
        }
    }
    
    override suspend fun execute(id: BoardId): Result<Board> {
        return repository.findById(id).map { board ->
            board ?: return Result.Error("게시글을 찾을 수 없습니다", ErrorCode.NOT_FOUND)
        }
    }
    
    override suspend fun execute(query: ListBoardsQuery): Result<BoardPage> {
        val boardsResult = repository.findAll(query.page, query.size)
        val countResult = repository.count()
        
        return when {
            boardsResult is Result.Success && countResult is Result.Success -> {
                Result.Success(
                    BoardPage(
                        boards = boardsResult.data,
                        page = query.page,
                        size = query.size,
                        total = countResult.data
                    )
                )
            }
            else -> Result.Error("게시글 목록 조회 실패", ErrorCode.DATABASE_ERROR)
        }
    }
    
    override suspend fun execute(command: UpdateBoardCommand): Result<Board> {
        return repository.findById(command.id).map { existingBoard ->
            existingBoard ?: return Result.Error("게시글을 찾을 수 없습니다", ErrorCode.NOT_FOUND)
            
            val updatedBoard = existingBoard.update(command.title, command.content)
            repository.update(updatedBoard)
        }.let { result ->
            when (result) {
                is Result.Success -> result.data
                is Result.Error -> result
            }
        }
    }
    
    override suspend fun execute(id: BoardId): Result<Unit> {
        return repository.deleteById(id)
    }
}
```

**Kotlin 학습 포인트:**
- 다중 인터페이스 구현 (모든 UseCase 구현)
- 의존성 주입 (생성자 주입)
- Result 타입의 map, flatMap 활용
- when 표현식으로 타입 안전한 분기 처리
- 도메인 모델의 비즈니스 로직 활용 (board.update)

### 5. Primary Adapter - REST API

#### BoardController (adapter/input/rest/BoardController.kt)
```kotlin
class BoardController(
    private val createBoardUseCase: CreateBoardUseCase,
    private val getBoardUseCase: GetBoardUseCase,
    private val listBoardsUseCase: ListBoardsUseCase,
    private val updateBoardUseCase: UpdateBoardUseCase,
    private val deleteBoardUseCase: DeleteBoardUseCase,
    private val mapper: BoardDtoMapper
) {
    fun Route.boardRoutes() {
        route("/api/boards") {
            post {
                val request = call.receive<CreateBoardRequest>()
                val command = mapper.toCommand(request)
                
                when (val result = createBoardUseCase.execute(command)) {
                    is Result.Success -> {
                        val response = mapper.toResponse(result.data)
                        call.respond(HttpStatusCode.Created, response)
                    }
                    is Result.Error -> call.respondError(result)
                }
            }
            
            get {
                val page = call.request.queryParameters["page"]?.toIntOrNull() ?: 1
                val size = call.request.queryParameters["size"]?.toIntOrNull() ?: 10
                val query = ListBoardsQuery(page, size)
                
                when (val result = listBoardsUseCase.execute(query)) {
                    is Result.Success -> {
                        val response = mapper.toListResponse(result.data)
                        call.respond(HttpStatusCode.OK, response)
                    }
                    is Result.Error -> call.respondError(result)
                }
            }
            
            get("/{id}") {
                val id = call.parameters["id"]?.toLongOrNull()?.let { BoardId(it) }
                    ?: return@get call.respond(HttpStatusCode.BadRequest, "Invalid ID")
                
                when (val result = getBoardUseCase.execute(id)) {
                    is Result.Success -> {
                        val response = mapper.toResponse(result.data)
                        call.respond(HttpStatusCode.OK, response)
                    }
                    is Result.Error -> call.respondError(result)
                }
            }
            
            put("/{id}") {
                val id = call.parameters["id"]?.toLongOrNull()?.let { BoardId(it) }
                    ?: return@put call.respond(HttpStatusCode.BadRequest, "Invalid ID")
                val request = call.receive<UpdateBoardRequest>()
                val command = mapper.toCommand(id, request)
                
                when (val result = updateBoardUseCase.execute(command)) {
                    is Result.Success -> {
                        val response = mapper.toResponse(result.data)
                        call.respond(HttpStatusCode.OK, response)
                    }
                    is Result.Error -> call.respondError(result)
                }
            }
            
            delete("/{id}") {
                val id = call.parameters["id"]?.toLongOrNull()?.let { BoardId(it) }
                    ?: return@delete call.respond(HttpStatusCode.BadRequest, "Invalid ID")
                
                when (val result = deleteBoardUseCase.execute(id)) {
                    is Result.Success -> call.respond(HttpStatusCode.NoContent)
                    is Result.Error -> call.respondError(result)
                }
            }
        }
    }
}
```

**Kotlin 학습 포인트:**
- 확장 함수로 라우팅 정의
- UseCase 인터페이스에만 의존 (구현체 모름)
- Mapper를 통한 계층 간 데이터 변환
- when 표현식으로 Result 처리

### 6. DTO (Data Transfer Objects)

#### BoardRequest (adapter/input/rest/dto/BoardRequest.kt)
```kotlin
@Serializable
data class CreateBoardRequest(
    val title: String,
    val content: String,
    val author: String
) {
    fun validate(): Result<Unit> = when {
        title.isBlank() -> Result.Error("제목은 필수입니다", ErrorCode.VALIDATION_ERROR)
        content.isBlank() -> Result.Error("내용은 필수입니다", ErrorCode.VALIDATION_ERROR)
        author.isBlank() -> Result.Error("작성자는 필수입니다", ErrorCode.VALIDATION_ERROR)
        else -> Result.Success(Unit)
    }
}

@Serializable
data class UpdateBoardRequest(
    val title: String?,
    val content: String?
)
```

#### BoardDtoMapper (adapter/input/rest/mapper/BoardDtoMapper.kt)
```kotlin
class BoardDtoMapper {
    fun toCommand(request: CreateBoardRequest): CreateBoardCommand {
        return CreateBoardCommand(
            title = request.title,
            content = request.content,
            author = request.author
        )
    }
    
    fun toCommand(id: BoardId, request: UpdateBoardRequest): UpdateBoardCommand {
        return UpdateBoardCommand(
            id = id,
            title = request.title,
            content = request.content
        )
    }
    
    fun toResponse(board: Board): BoardResponse {
        return BoardResponse(
            id = board.id.value,
            title = board.title,
            content = board.content,
            author = board.author,
            createdAt = board.createdAt.toString(),
            updatedAt = board.updatedAt?.toString()
        )
    }
    
    fun toListResponse(page: BoardPage): BoardListResponse {
        return BoardListResponse(
            boards = page.boards.map { toSummaryResponse(it) },
            page = page.page,
            size = page.size,
            total = page.total
        )
    }
    
    private fun toSummaryResponse(board: Board): BoardSummaryResponse {
        return BoardSummaryResponse(
            id = board.id.value,
            title = board.title,
            author = board.author,
            createdAt = board.createdAt.toString()
        )
    }
}
```

#### BoardResponse (adapter/input/rest/dto/BoardResponse.kt)
```kotlin
@Serializable
data class BoardResponse(
    val id: Long,
    val title: String,
    val content: String,
    val author: String,
    val createdAt: String,
    val updatedAt: String?
)

@Serializable
data class BoardListResponse(
    val boards: List<BoardSummaryResponse>,
    val page: Int,
    val size: Int,
    val total: Long
)

@Serializable
data class BoardSummaryResponse(
    val id: Long,
    val title: String,
    val author: String,
    val createdAt: String
)

@Serializable
data class ErrorResponse(
    val message: String,
    val code: String
)
```

**Kotlin 학습 포인트:**
- data class의 자동 생성 메서드 (copy, equals, hashCode, toString)
- @Serializable 어노테이션으로 JSON 직렬화
- 확장 함수를 통한 도메인 ↔ DTO 변환

### 7. Secondary Adapter - Persistence

#### BoardRepositoryAdapter (adapter/output/persistence/BoardRepositoryAdapter.kt)
```kotlin
class BoardRepositoryAdapter : BoardRepository {
    private val mapper = BoardEntityMapper()
    
    override suspend fun save(board: Board): Result<Board> = dbQuery {
        try {
            val id = BoardEntity.insert {
                it[title] = board.title
                it[content] = board.content
                it[author] = board.author
                it[createdAt] = board.createdAt
                it[updatedAt] = board.updatedAt
            } get BoardEntity.id
            
            Result.Success(board.copy(id = BoardId(id)))
        } catch (e: Exception) {
            Result.Error("게시글 저장 실패: ${e.message}", ErrorCode.DATABASE_ERROR)
        }
    }
    
    override suspend fun findById(id: BoardId): Result<Board?> = dbQuery {
        try {
            val entity = BoardEntity
                .select { BoardEntity.id eq id.value }
                .singleOrNull()
            
            Result.Success(entity?.let { mapper.toDomain(it) })
        } catch (e: Exception) {
            Result.Error("게시글 조회 실패: ${e.message}", ErrorCode.DATABASE_ERROR)
        }
    }
    
    override suspend fun findAll(page: Int, size: Int): Result<List<Board>> = dbQuery {
        try {
            val boards = BoardEntity
                .selectAll()
                .orderBy(BoardEntity.createdAt to SortOrder.DESC)
                .limit(size, offset = ((page - 1) * size).toLong())
                .map { mapper.toDomain(it) }
            
            Result.Success(boards)
        } catch (e: Exception) {
            Result.Error("게시글 목록 조회 실패: ${e.message}", ErrorCode.DATABASE_ERROR)
        }
    }
    
    override suspend fun count(): Result<Long> = dbQuery {
        try {
            val count = BoardEntity.selectAll().count()
            Result.Success(count)
        } catch (e: Exception) {
            Result.Error("게시글 수 조회 실패: ${e.message}", ErrorCode.DATABASE_ERROR)
        }
    }
    
    override suspend fun update(board: Board): Result<Board> = dbQuery {
        try {
            BoardEntity.update({ BoardEntity.id eq board.id.value }) {
                it[title] = board.title
                it[content] = board.content
                it[updatedAt] = board.updatedAt
            }
            Result.Success(board)
        } catch (e: Exception) {
            Result.Error("게시글 수정 실패: ${e.message}", ErrorCode.DATABASE_ERROR)
        }
    }
    
    override suspend fun deleteById(id: BoardId): Result<Unit> = dbQuery {
        try {
            BoardEntity.deleteWhere { BoardEntity.id eq id.value }
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error("게시글 삭제 실패: ${e.message}", ErrorCode.DATABASE_ERROR)
        }
    }
    
    private suspend fun <T> dbQuery(block: suspend () -> T): T =
        newSuspendedTransaction(Dispatchers.IO) { block() }
}
```

#### BoardEntity (adapter/output/persistence/entity/BoardEntity.kt)
```kotlin
object BoardEntity : Table("boards") {
    val id = long("id").autoIncrement()
    val title = varchar("title", 255)
    val content = text("content")
    val author = varchar("author", 100)
    val createdAt = datetime("created_at")
    val updatedAt = datetime("updated_at").nullable()
    
    override val primaryKey = PrimaryKey(id)
}
```

#### BoardEntityMapper (adapter/output/persistence/mapper/BoardEntityMapper.kt)
```kotlin
class BoardEntityMapper {
    fun toDomain(row: ResultRow): Board {
        return Board(
            id = BoardId(row[BoardEntity.id]),
            title = row[BoardEntity.title],
            content = row[BoardEntity.content],
            author = row[BoardEntity.author],
            createdAt = row[BoardEntity.createdAt],
            updatedAt = row[BoardEntity.updatedAt]
        )
    }
}
```

**Kotlin 학습 포인트:**
- Exposed DSL을 활용한 타입 안전한 쿼리
- 확장 함수 dbQuery로 트랜잭션 처리
- Mapper 패턴으로 Entity ↔ Domain 변환
- try-catch로 예외를 Result 타입으로 변환

## 데이터 모델

### ERD

```
┌─────────────────────────────────┐
│           boards                │
├─────────────────────────────────┤
│ id (PK)          BIGINT         │
│ title            VARCHAR(255)   │
│ content          TEXT           │
│ author           VARCHAR(100)   │
│ created_at       DATETIME       │
│ updated_at       DATETIME       │
└─────────────────────────────────┘
```

### 테이블 스키마

```sql
CREATE TABLE boards (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    content TEXT NOT NULL,
    author VARCHAR(100) NOT NULL,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NULL,
    INDEX idx_created_at (created_at DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```

## API 엔드포인트

### 1. 게시글 생성
```
POST /api/boards
Content-Type: application/json

Request:
{
    "title": "게시글 제목",
    "content": "게시글 내용",
    "author": "작성자"
}

Response: 201 Created
{
    "id": 1,
    "title": "게시글 제목",
    "content": "게시글 내용",
    "author": "작성자",
    "createdAt": "2025-11-11T10:00:00",
    "updatedAt": null
}
```

### 2. 게시글 목록 조회
```
GET /api/boards?page=1&size=10

Response: 200 OK
{
    "boards": [
        {
            "id": 1,
            "title": "게시글 제목",
            "author": "작성자",
            "createdAt": "2025-11-11T10:00:00"
        }
    ],
    "page": 1,
    "size": 10,
    "total": 1
}
```

### 3. 게시글 상세 조회
```
GET /api/boards/{id}

Response: 200 OK
{
    "id": 1,
    "title": "게시글 제목",
    "content": "게시글 내용",
    "author": "작성자",
    "createdAt": "2025-11-11T10:00:00",
    "updatedAt": null
}
```

### 4. 게시글 수정
```
PUT /api/boards/{id}
Content-Type: application/json

Request:
{
    "title": "수정된 제목",
    "content": "수정된 내용"
}

Response: 200 OK
{
    "id": 1,
    "title": "수정된 제목",
    "content": "수정된 내용",
    "author": "작성자",
    "createdAt": "2025-11-11T10:00:00",
    "updatedAt": "2025-11-11T11:00:00"
}
```

### 5. 게시글 삭제
```
DELETE /api/boards/{id}

Response: 204 No Content
```

## 에러 처리

### StatusPages 플러그인 활용

```kotlin
install(StatusPages) {
    exception<Throwable> { call, cause ->
        when (cause) {
            is IllegalArgumentException -> {
                call.respond(HttpStatusCode.BadRequest, 
                    ErrorResponse(cause.message ?: "잘못된 요청", "VALIDATION_ERROR"))
            }
            else -> {
                call.respond(HttpStatusCode.InternalServerError,
                    ErrorResponse("서버 오류가 발생했습니다", "INTERNAL_ERROR"))
            }
        }
    }
}
```

### 에러 응답 형식

```json
{
    "message": "게시글을 찾을 수 없습니다",
    "code": "NOT_FOUND"
}
```

## Docker 구성

### Dockerfile

```dockerfile
FROM gradle:8-jdk17 AS build
WORKDIR /app
COPY . .
RUN gradle buildFatJar --no-daemon

FROM openjdk:17-slim
WORKDIR /app
COPY --from=build /app/build/libs/*-all.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

### docker-compose.yml

```yaml
version: '3.8'

services:
  mysql:
    image: mysql:8.0
    container_name: board-mysql
    environment:
      MYSQL_ROOT_PASSWORD: rootpassword
      MYSQL_DATABASE: board_db
      MYSQL_USER: board_user
      MYSQL_PASSWORD: board_password
    ports:
      - "3306:3306"
    volumes:
      - mysql_data:/var/lib/mysql
    healthcheck:
      test: ["CMD", "mysqladmin", "ping", "-h", "localhost"]
      interval: 10s
      timeout: 5s
      retries: 5

  app:
    build: .
    container_name: board-app
    ports:
      - "8080:8080"
    environment:
      DB_HOST: mysql
      DB_PORT: 3306
      DB_NAME: board_db
      DB_USER: board_user
      DB_PASSWORD: board_password
    depends_on:
      mysql:
        condition: service_healthy

volumes:
  mysql_data:
```

### 실행 방법

```bash
# 전체 스택 실행
docker-compose up -d

# 로그 확인
docker-compose logs -f app

# 종료
docker-compose down

# 볼륨까지 삭제
docker-compose down -v
```

## Kotlin DSL 적극 활용

이 프로젝트는 Kotlin DSL을 최대한 활용하여 선언적이고 읽기 쉬운 코드를 작성합니다.

### 1. Gradle Kotlin DSL (build.gradle.kts)

```kotlin
plugins {
    kotlin("jvm") version "1.9.20"
    kotlin("plugin.serialization") version "1.9.20"
    id("io.ktor.plugin") version "2.3.6"
}

dependencies {
    // Ktor
    implementation("io.ktor:ktor-server-core")
    implementation("io.ktor:ktor-server-netty")
    implementation("io.ktor:ktor-server-content-negotiation")
    implementation("io.ktor:ktor-serialization-kotlinx-json")
    
    // Exposed DSL
    implementation("org.jetbrains.exposed:exposed-core:0.44.1")
    implementation("org.jetbrains.exposed:exposed-dao:0.44.1")
    implementation("org.jetbrains.exposed:exposed-jdbc:0.44.1")
    implementation("org.jetbrains.exposed:exposed-kotlin-datetime:0.44.1")
    
    // Koin DI
    implementation("io.insert-koin:koin-ktor:3.5.0")
    implementation("io.insert-koin:koin-logger-slf4j:3.5.0")
}

application {
    mainClass.set("com.example.ApplicationKt")
}

ktor {
    fatJar {
        archiveFileName.set("board-app-all.jar")
    }
}
```

### 2. Ktor 라우팅 DSL

```kotlin
fun Application.configureRouting(boardService: BoardService) {
    routing {
        route("/api") {
            route("/boards") {
                get {
                    val page = call.request.queryParameters["page"]?.toIntOrNull() ?: 1
                    val size = call.request.queryParameters["size"]?.toIntOrNull() ?: 10
                    
                    when (val result = boardService.getBoards(page, size)) {
                        is Result.Success -> call.respond(HttpStatusCode.OK, result.data)
                        is Result.Error -> call.respondError(result)
                    }
                }
                
                post {
                    val request = call.receive<CreateBoardRequest>()
                    when (val result = boardService.createBoard(request)) {
                        is Result.Success -> call.respond(HttpStatusCode.Created, result.data)
                        is Result.Error -> call.respondError(result)
                    }
                }
                
                route("/{id}") {
                    get {
                        val id = call.parameters["id"]?.toLongOrNull()
                            ?: return@get call.respond(HttpStatusCode.BadRequest, "Invalid ID")
                        
                        when (val result = boardService.getBoard(id)) {
                            is Result.Success -> call.respond(HttpStatusCode.OK, result.data)
                            is Result.Error -> call.respondError(result)
                        }
                    }
                    
                    put {
                        val id = call.parameters["id"]?.toLongOrNull()
                            ?: return@put call.respond(HttpStatusCode.BadRequest, "Invalid ID")
                        val request = call.receive<UpdateBoardRequest>()
                        
                        when (val result = boardService.updateBoard(id, request)) {
                            is Result.Success -> call.respond(HttpStatusCode.OK, result.data)
                            is Result.Error -> call.respondError(result)
                        }
                    }
                    
                    delete {
                        val id = call.parameters["id"]?.toLongOrNull()
                            ?: return@delete call.respond(HttpStatusCode.BadRequest, "Invalid ID")
                        
                        when (val result = boardService.deleteBoard(id)) {
                            is Result.Success -> call.respond(HttpStatusCode.NoContent)
                            is Result.Error -> call.respondError(result)
                        }
                    }
                }
            }
        }
    }
}

// 확장 함수로 에러 응답 처리
suspend fun ApplicationCall.respondError(error: Result.Error) {
    val status = when (error.code) {
        ErrorCode.NOT_FOUND -> HttpStatusCode.NotFound
        ErrorCode.VALIDATION_ERROR -> HttpStatusCode.BadRequest
        ErrorCode.DATABASE_ERROR -> HttpStatusCode.InternalServerError
        ErrorCode.INTERNAL_ERROR -> HttpStatusCode.InternalServerError
    }
    respond(status, ErrorResponse(error.message, error.code.name))
}
```

### 3. Exposed Query DSL

```kotlin
// 선언적 쿼리 작성
override suspend fun findAll(page: Int, size: Int): List<Board> = dbQuery {
    Boards
        .selectAll()
        .orderBy(Boards.createdAt to SortOrder.DESC)
        .limit(size, offset = ((page - 1) * size).toLong())
        .map { it.toBoard() }
}

// 조건부 쿼리
override suspend fun findByAuthor(author: String): List<Board> = dbQuery {
    Boards
        .select { Boards.author eq author }
        .orderBy(Boards.createdAt to SortOrder.DESC)
        .map { it.toBoard() }
}

// 업데이트 쿼리
override suspend fun update(id: Long, title: String?, content: String?): Board? = dbQuery {
    val updateCount = Boards.update({ Boards.id eq id }) {
        title?.let { value -> it[Boards.title] = value }
        content?.let { value -> it[Boards.content] = value }
        it[updatedAt] = LocalDateTime.now()
    }
    
    if (updateCount > 0) findById(id) else null
}
```

### 4. Ktor 플러그인 설정 DSL

```kotlin
fun Application.configurePlugins() {
    install(ContentNegotiation) {
        json(Json {
            prettyPrint = true
            isLenient = true
            ignoreUnknownKeys = true
        })
    }
    
    install(CallLogging) {
        level = Level.INFO
        filter { call -> call.request.path().startsWith("/api") }
        format { call ->
            val status = call.response.status()
            val httpMethod = call.request.httpMethod.value
            val path = call.request.path()
            "$httpMethod $path - $status"
        }
    }
    
    install(StatusPages) {
        exception<Throwable> { call, cause ->
            call.application.environment.log.error("Unhandled exception", cause)
            call.respond(
                HttpStatusCode.InternalServerError,
                ErrorResponse("서버 오류가 발생했습니다", "INTERNAL_ERROR")
            )
        }
    }
    
    install(CORS) {
        allowMethod(HttpMethod.Options)
        allowMethod(HttpMethod.Get)
        allowMethod(HttpMethod.Post)
        allowMethod(HttpMethod.Put)
        allowMethod(HttpMethod.Delete)
        allowHeader(HttpHeaders.ContentType)
        anyHost()
    }
}
```

### 5. 타입 안전한 설정 DSL

```kotlin
data class DatabaseConfig(
    val host: String,
    val port: Int,
    val name: String,
    val user: String,
    val password: String
) {
    val jdbcUrl: String
        get() = "jdbc:mysql://$host:$port/$name?useSSL=false&serverTimezone=UTC"
}

fun Application.getDatabaseConfig(): DatabaseConfig {
    val config = environment.config
    return DatabaseConfig(
        host = config.propertyOrNull("database.host")?.getString() ?: "localhost",
        port = config.propertyOrNull("database.port")?.getString()?.toInt() ?: 3306,
        name = config.propertyOrNull("database.name")?.getString() ?: "board_db",
        user = config.propertyOrNull("database.user")?.getString() ?: "root",
        password = config.propertyOrNull("database.password")?.getString() ?: "password"
    )
}
```

## Kotlin 관용적 코드 패턴

### 1. 확장 함수 활용

```kotlin
// 도메인 → DTO 변환
fun Board.toResponse(): BoardResponse = BoardResponse(
    id = id,
    title = title,
    content = content,
    author = author,
    createdAt = createdAt.toString(),
    updatedAt = updatedAt?.toString()
)

// ResultRow → 도메인 변환
fun ResultRow.toBoard(): Board = Board(
    id = this[Boards.id],
    title = this[Boards.title],
    content = this[Boards.content],
    author = this[Boards.author],
    createdAt = this[Boards.createdAt],
    updatedAt = this[Boards.updatedAt]
)
```

### 2. Scope 함수 활용

```kotlin
// let: null 체크와 변환
val board = repository.findById(id)?.let { it.toResponse() }
    ?: return Result.Error("게시글을 찾을 수 없습니다", ErrorCode.NOT_FOUND)

// apply: 객체 초기화
val response = BoardResponse(...).apply {
    logger.info("응답 생성: $this")
}

// run: 블록 실행 후 결과 반환
val result = run {
    val validated = request.validate()
    if (validated is Result.Error) return validated
    repository.create(request.title, request.content, request.author)
}
```

### 3. when 표현식

```kotlin
when (result) {
    is Result.Success -> call.respond(HttpStatusCode.OK, result.data.toResponse())
    is Result.Error -> {
        val status = when (result.code) {
            ErrorCode.NOT_FOUND -> HttpStatusCode.NotFound
            ErrorCode.VALIDATION_ERROR -> HttpStatusCode.BadRequest
            else -> HttpStatusCode.InternalServerError
        }
        call.respond(status, ErrorResponse(result.message, result.code.name))
    }
}
```

### 4. 코루틴 활용

```kotlin
// newSuspendedTransaction: Exposed와 코루틴 통합
suspend fun <T> dbQuery(block: suspend () -> T): T =
    newSuspendedTransaction(Dispatchers.IO) {
        block()
    }

// 사용 예시
override suspend fun findAll(page: Int, size: Int): List<Board> = dbQuery {
    Boards
        .selectAll()
        .orderBy(Boards.createdAt, SortOrder.DESC)
        .limit(size, offset = (page - 1) * size.toLong())
        .map { it.toBoard() }
}
```

## 데이터베이스 연결 설정

### HikariCP 설정

```kotlin
object DatabaseFactory {
    fun init() {
        val config = HikariConfig().apply {
            jdbcUrl = "jdbc:mysql://localhost:3306/board_db?useSSL=false&serverTimezone=UTC"
            driverClassName = "com.mysql.cj.jdbc.Driver"
            username = "root"
            password = "password"
            maximumPoolSize = 10
            isAutoCommit = false
            transactionIsolation = "TRANSACTION_REPEATABLE_READ"
            validate()
        }
        
        val dataSource = HikariDataSource(config)
        Database.connect(dataSource)
        
        transaction {
            SchemaUtils.create(Boards)
        }
    }
}
```

## 로깅 전략

### Logback 설정 (logback.xml)

```xml
<configuration>
    <appender name="STDOUT" class="ch.qos.logback.core.ConsoleAppender">
        <encoder>
            <pattern>%d{HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n</pattern>
        </encoder>
    </appender>
    
    <logger name="io.ktor" level="INFO"/>
    <logger name="Exposed" level="DEBUG"/>
    
    <root level="INFO">
        <appender-ref ref="STDOUT"/>
    </root>
</configuration>
```

### 로깅 포인트

- HTTP 요청/응답 (Ktor CallLogging 플러그인)
- 데이터베이스 쿼리 (Exposed addLogger)
- 비즈니스 로직 주요 지점
- 에러 발생 시점

## 테스트 전략

### 단위 테스트
- Repository 레이어: H2 인메모리 DB 사용
- Service 레이어: Repository Mock 사용
- DTO 유효성 검증 테스트

### 통합 테스트
- Ktor testApplication 활용
- 실제 MySQL 컨테이너 사용 (Testcontainers)
- 전체 API 엔드포인트 테스트

## 의존성 주입 (DI) - Koin 활용

### Koin 모듈 정의

#### AppModule.kt (common/di/AppModule.kt)
```kotlin
val appModule = module {
    // Secondary Adapters (출력 어댑터)
    single<BoardRepository> { BoardRepositoryAdapter() }
    single<TimeProvider> { SystemTimeProvider() }
    
    // Domain Services (유스케이스 구현)
    single<CreateBoardUseCase> { BoardService(get(), get()) }
    single<GetBoardUseCase> { get<BoardService>() }
    single<ListBoardsUseCase> { get<BoardService>() }
    single<UpdateBoardUseCase> { get<BoardService>() }
    single<DeleteBoardUseCase> { get<BoardService>() }
    single { BoardService(get(), get()) }
    
    // Mappers
    single { BoardDtoMapper() }
    
    // Primary Adapters (입력 어댑터)
    single { 
        BoardController(
            createBoardUseCase = get(),
            getBoardUseCase = get(),
            listBoardsUseCase = get(),
            updateBoardUseCase = get(),
            deleteBoardUseCase = get(),
            mapper = get()
        )
    }
}
```

### Application.kt
```kotlin
fun main() {
    embeddedServer(Netty, port = 8080, host = "0.0.0.0", module = Application::module)
        .start(wait = true)
}

fun Application.module() {
    // Koin 초기화
    install(Koin) {
        slf4jLogger()
        modules(appModule)
    }
    
    // Database 초기화
    DatabaseConfig.init(getDatabaseConfig())
    
    // 플러그인 설정
    configurePlugins()
    
    // 라우팅 설정
    routing {
        val boardController by inject<BoardController>()
        boardController.apply { boardRoutes() }
    }
}
```

### Koin DSL 활용 예시

#### 다양한 스코프 정의
```kotlin
val appModule = module {
    // Singleton: 앱 전체에서 하나의 인스턴스
    single<BoardRepository> { BoardRepositoryAdapter() }
    
    // Factory: 요청할 때마다 새 인스턴스 생성
    factory { BoardDtoMapper() }
    
    // Scoped: 특정 스코프 내에서만 유지
    scope<BoardController> {
        scoped { BoardService(get(), get()) }
    }
}
```

#### 생성자 주입
```kotlin
class BoardService(
    private val repository: BoardRepository,
    private val timeProvider: TimeProvider
) : CreateBoardUseCase, GetBoardUseCase, ListBoardsUseCase, 
    UpdateBoardUseCase, DeleteBoardUseCase {
    // Koin이 자동으로 의존성 주입
}
```

#### 프로퍼티 주입
```kotlin
class BoardController : KoinComponent {
    private val createBoardUseCase: CreateBoardUseCase by inject()
    private val getBoardUseCase: GetBoardUseCase by inject()
    private val mapper: BoardDtoMapper by inject()
    
    fun Route.boardRoutes() {
        // 사용
    }
}
```

#### Named 의존성
```kotlin
val appModule = module {
    single(named("production")) { ProductionTimeProvider() }
    single(named("test")) { MockTimeProvider() }
    
    single<BoardService> { 
        BoardService(
            repository = get(),
            timeProvider = get(named("production"))
        )
    }
}
```

### Koin 테스트 지원

```kotlin
class BoardServiceTest : KoinTest {
    @Before
    fun setup() {
        startKoin {
            modules(testModule)
        }
    }
    
    @After
    fun tearDown() {
        stopKoin()
    }
    
    @Test
    fun `게시글 생성 테스트`() {
        val service: BoardService by inject()
        // 테스트 코드
    }
}

val testModule = module {
    single<BoardRepository> { MockBoardRepository() }
    single<TimeProvider> { FixedTimeProvider() }
    single { BoardService(get(), get()) }
}
```

**Kotlin 학습 포인트:**
- Koin DSL로 선언적 의존성 정의
- by inject() 위임 프로퍼티로 지연 주입
- KoinComponent 인터페이스 활용
- module { } DSL 블록
- single, factory, scoped 스코프 차이
- named() 한정자로 같은 타입의 다른 구현체 구분
- 테스트에서 모듈 교체 (Mock 주입)

## 학습 문서 구성

프로젝트 완료 후 다음 문서들이 생성됩니다:

### 1. kotlin-patterns.md
프로젝트에서 사용된 Kotlin 관용적 패턴 정리:
- Data class와 copy 메서드
- Sealed class로 타입 안전한 상태 표현
- Value class로 타입 안전성 향상
- 확장 함수 활용
- Scope 함수 (let, apply, run, also, with)
- when 표현식
- Inline 함수와 reified 타입
- DSL 빌더 패턴

### 2. ktor-features.md
Ktor의 주요 기능과 사용법 정리:
- 라우팅 DSL
- Content Negotiation (JSON 직렬화)
- StatusPages (에러 핸들링)
- CallLogging (요청/응답 로깅)
- CORS 설정
- 플러그인 시스템
- 테스트 지원 (testApplication)

### 3. coroutines-guide.md
코루틴 사용 사례와 패턴:
- suspend 함수 기본
- Dispatchers (IO, Default, Main)
- newSuspendedTransaction (Exposed와 코루틴 통합)
- 구조화된 동시성
- 코루틴 스코프
- 예외 처리

### 4. exposed-orm.md
Exposed ORM 사용법과 팁:
- DSL vs DAO 스타일
- 테이블 정의
- CRUD 쿼리
- 조인과 관계
- 트랜잭션 관리
- 코루틴 통합

### 5. hexagonal-architecture.md
헥사고날 아키텍처 학습 내용:
- 포트와 어댑터 패턴 개념
- 의존성 역전 원칙 (DIP)
- 도메인 중심 설계
- 테스트 가능한 아키텍처
- 계층 간 데이터 변환 (Mapper 패턴)
- 실제 프로젝트 적용 사례
- 장단점 및 적용 시기

### 6. koin-di.md
Koin 의존성 주입 학습 내용:
- Koin DSL 기본 문법
- module { } 블록으로 의존성 정의
- single, factory, scoped 차이점
- by inject() 위임 프로퍼티
- get() 함수로 의존성 가져오기
- named() 한정자 사용법
- Ktor와 Koin 통합
- 테스트에서 Koin 활용 (Mock 주입)
- KoinComponent vs 생성자 주입
- 실제 프로젝트 적용 패턴

각 문서는 실제 코드 예시와 함께 "왜 이렇게 작성했는지"에 대한 설명을 포함합니다.
