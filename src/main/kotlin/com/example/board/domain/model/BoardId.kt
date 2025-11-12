package com.example.board.domain.model

@JvmInline
value class BoardId(val value: Long) {
    init {
        require(value >= 0) { "Board ID는 0 이상이어야 합니다" }
    }
}
