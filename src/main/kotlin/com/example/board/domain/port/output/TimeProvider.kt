package com.example.board.domain.port.output

import kotlinx.datetime.LocalDateTime

interface TimeProvider {
    fun now(): LocalDateTime
}
