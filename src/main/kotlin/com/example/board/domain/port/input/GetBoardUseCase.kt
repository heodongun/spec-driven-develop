package com.example.board.domain.port.input

import com.example.board.domain.model.Board
import com.example.board.domain.model.BoardId
import com.example.board.domain.model.Result

interface GetBoardUseCase {
    suspend fun execute(id: BoardId): Result<Board>
}
