package com.example.board.common.di

import com.example.board.adapter.input.rest.BoardController
import com.example.board.adapter.input.rest.mapper.BoardDtoMapper
import com.example.board.adapter.output.persistence.BoardRepositoryAdapter
import com.example.board.adapter.output.time.SystemTimeProvider
import com.example.board.domain.port.input.*
import com.example.board.domain.port.output.BoardRepository
import com.example.board.domain.port.output.TimeProvider
import com.example.board.domain.service.BoardService
import org.koin.dsl.module

val appModule = module {
    // Secondary Adapters (출력 어댑터)
    single<BoardRepository> { BoardRepositoryAdapter() }
    single<TimeProvider> { SystemTimeProvider() }

    // Domain Services (유스케이스 구현)
    single { BoardService(get(), get()) }
    single<CreateBoardUseCase> { get<BoardService>() }
    single<GetBoardUseCase> { get<BoardService>() }
    single<ListBoardsUseCase> { get<BoardService>() }
    single<UpdateBoardUseCase> { get<BoardService>() }
    single<DeleteBoardUseCase> { get<BoardService>() }

    // Mappers
    single { BoardDtoMapper() }

    // Primary Adapters (입력 어댑터)
    single {
        BoardController(
            createBoardUseCase = get(),
            getBoardUseCase = get(),
            listBoardsUseCase = get(),
            updateBoardUseCase = get(),
            deleteBoardUseCase = get(),
            mapper = get()
        )
    }
}
