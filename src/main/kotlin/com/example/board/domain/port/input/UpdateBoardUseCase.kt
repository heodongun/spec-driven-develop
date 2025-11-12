package com.example.board.domain.port.input

import com.example.board.domain.model.Board
import com.example.board.domain.model.BoardId
import com.example.board.domain.model.Result

interface UpdateBoardUseCase {
    suspend fun execute(command: UpdateBoardCommand): Result<Board>
}

data class UpdateBoardCommand(
    val id: BoardId,
    val title: String?,
    val content: String?
)
