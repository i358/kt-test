import kotlinx.coroutines.runBlocking
import util.logger.Level
import util.logger.Logger
import util.logger.LoggerInstance
import util.vault.Credential
import util.vault.SecretStoreFactory
import java.nio.file.Path

fun main() = runBlocking<Unit> {
    Logger.level = Level.DEBUG
    val logger = LoggerInstance("Vault / Demo")
    val dir = Path.of(System.getProperty("user.home"), ".kt-test", "vault-demo")
    val store = SecretStoreFactory.openOrCreate(dir)

    if (store.get("demo.token") == null) {
        store.set(Credential("demo.token", "hello vault", true))
        logger.info("Demo credential created")
    }

    check(store.get("demo.token") == "hello vault")
    logger.info("Vault verification successful")
}
