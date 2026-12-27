package util.logger

import util.logger.Level.*
import util.logger.Logger.log

class LoggerInstance(val tag: String = "Root", var level: Level? = null) {
    fun trace(message: Any?) = log(message, TRACE, tag, specifiedLevel = level)
    fun debug(message: Any?) = log(message, DEBUG, tag, specifiedLevel = level)
    fun info(message: Any?) = log(message, INFO, tag, specifiedLevel = level)
    fun warn(message: Any?) = log(message, WARN, tag, specifiedLevel = level)
    fun error(message: Any?, exception: Throwable? = null) = log(message, ERROR, tag, exception, specifiedLevel = level)
}