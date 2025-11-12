package com.example.board.adapter.input.rest

import com.example.board.adapter.input.rest.dto.CreateBoardRequest
import com.example.board.adapter.input.rest.dto.UpdateBoardRequest
import com.example.board.adapter.input.rest.mapper.BoardDtoMapper
import com.example.board.common.extension.respondError
import com.example.board.domain.model.BoardId
import com.example.board.domain.model.Result
import com.example.board.domain.port.input.*
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

class BoardController(
    private val createBoardUseCase: CreateBoardUseCase,
    private val getBoardUseCase: GetBoardUseCase,
    private val listBoardsUseCase: ListBoardsUseCase,
    private val updateBoardUseCase: UpdateBoardUseCase,
    private val deleteBoardUseCase: DeleteBoardUseCase,
    private val mapper: BoardDtoMapper
) {
    fun Route.boardRoutes() {
        route("/api/boards") {
            post {
                val request = call.receive<CreateBoardRequest>()
                val command = mapper.toCommand(request)

                when (val result = createBoardUseCase.execute(command)) {
                    is Result.Success -> {
                        val response = mapper.toResponse(result.data)
                        call.respond(HttpStatusCode.Created, response)
                    }
                    is Result.Error -> call.respondError(result)
                }
            }

            get {
                val page = call.request.queryParameters["page"]?.toIntOrNull() ?: 1
                val size = call.request.queryParameters["size"]?.toIntOrNull() ?: 10
                val query = ListBoardsQuery(page, size)

                when (val result = listBoardsUseCase.execute(query)) {
                    is Result.Success -> {
                        val response = mapper.toListResponse(result.data)
                        call.respond(HttpStatusCode.OK, response)
                    }
                    is Result.Error -> call.respondError(result)
                }
            }

            get("/{id}") {
                val id = call.parameters["id"]?.toLongOrNull()?.let { BoardId(it) }
                    ?: return@get call.respond(HttpStatusCode.BadRequest, "Invalid ID")

                when (val result = getBoardUseCase.execute(id)) {
                    is Result.Success -> {
                        val response = mapper.toResponse(result.data)
                        call.respond(HttpStatusCode.OK, response)
                    }
                    is Result.Error -> call.respondError(result)
                }
            }

            put("/{id}") {
                val id = call.parameters["id"]?.toLongOrNull()?.let { BoardId(it) }
                    ?: return@put call.respond(HttpStatusCode.BadRequest, "Invalid ID")
                val request = call.receive<UpdateBoardRequest>()
                val command = mapper.toCommand(id, request)

                when (val result = updateBoardUseCase.execute(command)) {
                    is Result.Success -> {
                        val response = mapper.toResponse(result.data)
                        call.respond(HttpStatusCode.OK, response)
                    }
                    is Result.Error -> call.respondError(result)
                }
            }

            delete("/{id}") {
                val id = call.parameters["id"]?.toLongOrNull()?.let { BoardId(it) }
                    ?: return@delete call.respond(HttpStatusCode.BadRequest, "Invalid ID")

                when (val result = deleteBoardUseCase.delete(id)) {
                    is Result.Success -> call.respond(HttpStatusCode.NoContent)
                    is Result.Error -> call.respondError(result)
                }
            }
        }
    }
}
