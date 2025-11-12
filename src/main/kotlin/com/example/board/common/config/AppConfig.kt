package com.example.board.common.config

import com.example.board.adapter.output.persistence.config.DatabaseSettings
import io.ktor.server.application.*

fun Application.getDatabaseConfig(): DatabaseSettings {
    val config = environment.config
    return DatabaseSettings(
        host = config.propertyOrNull("database.host")?.getString()
            ?: System.getenv("DB_HOST") ?: "localhost",
        port = config.propertyOrNull("database.port")?.getString()?.toInt()
            ?: System.getenv("DB_PORT")?.toInt() ?: 3306,
        name = config.propertyOrNull("database.name")?.getString()
            ?: System.getenv("DB_NAME") ?: "board_db",
        user = config.propertyOrNull("database.user")?.getString()
            ?: System.getenv("DB_USER") ?: "root",
        password = config.propertyOrNull("database.password")?.getString()
            ?: System.getenv("DB_PASSWORD") ?: "password"
    )
}
