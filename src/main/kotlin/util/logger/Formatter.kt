package util.logger

import java.time.format.DateTimeFormatter

private const val RESET = "\u001B[0m"

private const val WHITE = "\u001B[97m"
private const val GRAY = "\u001B[90m"
private const val BLUE = "\u001B[34m"
private const val GREEN = "\u001B[32m"
private const val YELLOW = "\u001B[33m"
private const val RED = "\u001B[31m"

class Formatter(val fmt: String = "HH:mm:ss"){
    private val dateFormatter = DateTimeFormatter.ofPattern(fmt)

    fun format(record: Record): String {
        val timestamp = record.timestamp.format(dateFormatter)

        val output = StringBuilder()

        val currentColor = getLevelColor(record.level)

        return with(output){
            append("$WHITE[$timestamp]$RESET")
            append(" $currentColor[${record.level}]$RESET")
            append(" $GRAY(${record.tag})$RESET")
            append(" -> ${record.message}")
            record.exception?.let {
                append("\n")
                append(it.stackTraceToString())
            }
            toString()
        }

    }
    private fun getLevelColor(level: Level): String {
        return when (level) {
            Level.TRACE -> GRAY
            Level.DEBUG -> BLUE
            Level.INFO -> GREEN
            Level.WARN -> YELLOW
            Level.ERROR -> RED
        }
    }
}