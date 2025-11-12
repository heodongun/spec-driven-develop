package com.example.board.adapter.output.persistence.mapper

import com.example.board.adapter.output.persistence.entity.BoardEntity
import com.example.board.domain.model.Board
import com.example.board.domain.model.BoardId
import org.jetbrains.exposed.sql.ResultRow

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
