package com.example.board.domain.port.input

import com.example.board.domain.model.Board
import com.example.board.domain.model.Result

interface CreateBoardUseCase {
    suspend fun execute(command: CreateBoardCommand): Result<Board>
}

data class CreateBoardCommand(
    val title: String,
    val content: String,
    val author: String
)
