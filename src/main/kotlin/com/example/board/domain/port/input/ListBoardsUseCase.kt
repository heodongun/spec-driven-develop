package com.example.board.domain.port.input

import com.example.board.domain.model.Board
import com.example.board.domain.model.Result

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
