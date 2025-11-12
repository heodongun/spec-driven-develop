package com.example.board.domain.port.input

import com.example.board.domain.model.BoardId
import com.example.board.domain.model.Result

interface DeleteBoardUseCase {
    suspend fun delete(id: BoardId): Result<Unit>
}
