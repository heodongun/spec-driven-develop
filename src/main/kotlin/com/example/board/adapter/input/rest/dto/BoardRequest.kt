package com.example.board.adapter.input.rest.dto

import com.example.board.domain.model.ErrorCode
import com.example.board.domain.model.Result
import kotlinx.serialization.Serializable

@Serializable
data class CreateBoardRequest(
    val title: String,
    val content: String,
    val author: String
) {
    fun validate(): Result<Unit> = when {
        title.isBlank() -> Result.Error("제목은 필수입니다", ErrorCode.VALIDATION_ERROR)
        content.isBlank() -> Result.Error("내용은 필수입니다", ErrorCode.VALIDATION_ERROR)
        author.isBlank() -> Result.Error("작성자는 필수입니다", ErrorCode.VALIDATION_ERROR)
        else -> Result.Success(Unit)
    }
}

@Serializable
data class UpdateBoardRequest(
    val title: String?,
    val content: String?
)
