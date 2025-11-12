package com.example.board.adapter.input.rest.dto

import kotlinx.serialization.Serializable

@Serializable
data class BoardResponse(
    val id: Long,
    val title: String,
    val content: String,
    val author: String,
    val createdAt: String,
    val updatedAt: String?
)

@Serializable
data class BoardListResponse(
    val boards: List<BoardSummaryResponse>,
    val page: Int,
    val size: Int,
    val total: Long
)

@Serializable
data class BoardSummaryResponse(
    val id: Long,
    val title: String,
    val author: String,
    val createdAt: String
)

@Serializable
data class ErrorResponse(
    val message: String,
    val code: String
)
