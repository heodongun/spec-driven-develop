package com.example.board.adapter.output.persistence

import com.example.board.adapter.output.persistence.config.DatabaseConfig
import com.example.board.adapter.output.persistence.entity.BoardEntity
import com.example.board.adapter.output.persistence.mapper.BoardEntityMapper
import com.example.board.domain.model.Board
import com.example.board.domain.model.BoardId
import com.example.board.domain.model.ErrorCode
import com.example.board.domain.model.Result
import com.example.board.domain.port.output.BoardRepository
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq

class BoardRepositoryAdapter : BoardRepository {
    private val mapper = BoardEntityMapper()

    override suspend fun save(board: Board): Result<Board> = DatabaseConfig.dbQuery {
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

    override suspend fun findById(id: BoardId): Result<Board?> = DatabaseConfig.dbQuery {
        try {
            val entity = BoardEntity
                .select { BoardEntity.id eq id.value }
                .singleOrNull()

            Result.Success(entity?.let { mapper.toDomain(it) })
        } catch (e: Exception) {
            Result.Error("게시글 조회 실패: ${e.message}", ErrorCode.DATABASE_ERROR)
        }
    }

    override suspend fun findAll(page: Int, size: Int): Result<List<Board>> = DatabaseConfig.dbQuery {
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

    override suspend fun count(): Result<Long> = DatabaseConfig.dbQuery {
        try {
            val count = BoardEntity.selectAll().count()
            Result.Success(count)
        } catch (e: Exception) {
            Result.Error("게시글 수 조회 실패: ${e.message}", ErrorCode.DATABASE_ERROR)
        }
    }

    override suspend fun update(board: Board): Result<Board> = DatabaseConfig.dbQuery {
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

    override suspend fun deleteById(id: BoardId): Result<Unit> = DatabaseConfig.dbQuery {
        try {
            val deletedCount = BoardEntity.deleteWhere { 
                BoardEntity.id eq id.value 
            }
            if (deletedCount > 0) {
                Result.Success(Unit)
            } else {
                Result.Error("게시글을 찾을 수 없습니다", ErrorCode.NOT_FOUND)
            }
        } catch (e: Exception) {
            Result.Error("게시글 삭제 실패: ${e.message}", ErrorCode.DATABASE_ERROR)
        }
    }
}
