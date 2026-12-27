import util.logger.*

fun main(){
    Logger.level = Level.DEBUG
    val logger = LoggerInstance()
    logger.info("hi")
}