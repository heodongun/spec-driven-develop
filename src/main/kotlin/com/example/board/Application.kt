package com.example.board

import com.example.board.adapter.input.config.configurePlugins
import com.example.board.adapter.input.rest.BoardController
import com.example.board.adapter.output.persistence.config.DatabaseConfig
import com.example.board.common.config.getDatabaseConfig
import com.example.board.common.di.appModule
import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.routing.*
import org.koin.ktor.ext.inject
import org.koin.ktor.plugin.Koin
import org.koin.logger.slf4jLogger

fun main() {
    embeddedServer(Netty, port = 8080, host = "0.0.0.0", module = Application::module)
        .start(wait = true)
}

fun Application.module() {
    // Koin 초기화
    install(Koin) {
        slf4jLogger()
        modules(appModule)
    }

    // Database 초기화
    DatabaseConfig.init(getDatabaseConfig())

    // 플러그인 설정
    configurePlugins()

    // 라우팅 설정
    routing {
        val boardController by inject<BoardController>()
        boardController.apply { boardRoutes() }
    }
}
