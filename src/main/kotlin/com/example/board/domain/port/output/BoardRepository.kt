package com.example.board.domain.port.output

import com.example.board.domain.model.Board
import com.example.board.domain.model.BoardId
import com.example.board.domain.model.Result

interface BoardRepository {
    suspend fun save(board: Board): Result<Board>
    suspend fun findById(id: BoardId): Result<Board?>
    suspend fun findAll(page: Int, size: Int): Result<List<Board>>
    suspend fun count(): Result<Long>
    suspend fun update(board: Board): Result<Board>
    suspend fun deleteById(id: BoardId): Result<Unit>
}
