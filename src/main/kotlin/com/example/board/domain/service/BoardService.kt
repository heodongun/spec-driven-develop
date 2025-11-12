package com.example.board.domain.service

import com.example.board.domain.model.*
import com.example.board.domain.port.input.*
import com.example.board.domain.port.output.BoardRepository
import com.example.board.domain.port.output.TimeProvider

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
            Result.Error("게시글 생성 실패: ${e.message}", ErrorCode.DATABASE_ERROR)
        }
    }

    override suspend fun execute(id: BoardId): Result<Board> {
        return when (val result = repository.findById(id)) {
            is Result.Success -> {
                result.data?.let { Result.Success(it) }
                    ?: Result.Error("게시글을 찾을 수 없습니다", ErrorCode.NOT_FOUND)
            }
            is Result.Error -> result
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
            boardsResult is Result.Error -> boardsResult
            countResult is Result.Error -> countResult
            else -> Result.Error("게시글 목록 조회 실패", ErrorCode.DATABASE_ERROR)
        }
    }

    override suspend fun execute(command: UpdateBoardCommand): Result<Board> {
        return when (val findResult = repository.findById(command.id)) {
            is Result.Success -> {
                val existingBoard = findResult.data
                    ?: return Result.Error("게시글을 찾을 수 없습니다", ErrorCode.NOT_FOUND)

                val updatedBoard = existingBoard.update(
                    title = command.title,
                    content = command.content,
                    updatedAt = timeProvider.now()
                )
                repository.update(updatedBoard)
            }
            is Result.Error -> findResult
        }
    }
    
    override suspend fun delete(id: BoardId): Result<Unit> {
        return repository.deleteById(id)
    }

}
