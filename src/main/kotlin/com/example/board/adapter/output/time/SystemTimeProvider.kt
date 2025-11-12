package com.example.board.adapter.output.time

import com.example.board.domain.port.output.TimeProvider
import kotlinx.datetime.Clock
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

class SystemTimeProvider : TimeProvider {
    override fun now(): LocalDateTime {
        return Clock.System.now().toLocalDateTime(TimeZone.UTC)
    }
}
