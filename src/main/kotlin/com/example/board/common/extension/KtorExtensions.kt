package com.example.board.common.extension

import com.example.board.adapter.input.rest.dto.ErrorResponse
import com.example.board.domain.model.ErrorCode
import com.example.board.domain.model.Result
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.response.*

suspend fun ApplicationCall.respondError(error: Result.Error) {
    val status = when (error.code) {
        ErrorCode.NOT_FOUND -> HttpStatusCode.NotFound
        ErrorCode.VALIDATION_ERROR -> HttpStatusCode.BadRequest
        ErrorCode.DATABASE_ERROR -> HttpStatusCode.InternalServerError
        ErrorCode.INTERNAL_ERROR -> HttpStatusCode.InternalServerError
    }
    respond(status, ErrorResponse(error.message, error.code.name))
}
