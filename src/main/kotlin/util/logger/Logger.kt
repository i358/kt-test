package util.logger

import util.logger.Level.*
import java.time.LocalDateTime


object Logger {
    var level: Level = TRACE
    private val formatter = Formatter()

    internal fun log(
        message: Any?,
        level: Level,
        tag: String,
        exception: Throwable? = null,
        specifiedLevel: Level? = null
    ){
        val effectiveLevel: Level = specifiedLevel ?: this.level
        if (level.priority < effectiveLevel.priority) return
        val record = Record(
            message,
            level,
            tag,
            timestamp = LocalDateTime.now(),
            exception
        )

        println(formatter.format(record))
    }

}