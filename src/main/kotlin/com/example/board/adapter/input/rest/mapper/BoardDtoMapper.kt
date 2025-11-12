package com.example.board.adapter.input.rest.mapper

import com.example.board.adapter.input.rest.dto.*
import com.example.board.domain.model.Board
import com.example.board.domain.model.BoardId
import com.example.board.domain.port.input.BoardPage
import com.example.board.domain.port.input.CreateBoardCommand
import com.example.board.domain.port.input.UpdateBoardCommand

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
