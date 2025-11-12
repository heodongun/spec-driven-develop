package com.example.board.domain.model

import kotlinx.datetime.LocalDateTime

data class Board(
    val id: BoardId,
    val title: String,
    val content: String,
    val author: String,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime?
) {
    init {
        require(title.isNotBlank()) { "제목은 필수입니다" }
        require(content.isNotBlank()) { "내용은 필수입니다" }
        require(author.isNotBlank()) { "작성자는 필수입니다" }
    }
    
    fun update(title: String?, content: String?, updatedAt: LocalDateTime): Board {
        return copy(
            title = title ?: this.title,
            content = content ?: this.content,
            updatedAt = updatedAt
        )
    }
}
