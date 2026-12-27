package util.logger

import java.time.LocalDateTime

data class Record(
    val message: Any?,
    val level: Level,
    val tag: String,
    val timestamp: LocalDateTime,
    val exception: Throwable? = null
)
