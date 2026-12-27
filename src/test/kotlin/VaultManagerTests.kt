import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import util.logger.LoggerInstance
import util.vault.core.VaultManager
import util.vault.crypto.AesGcmProvider
import util.vault.crypto.EncryptionManager
import util.vault.platform.MasterKeyProvider
import util.vault.storage.FileVaultProvider
import java.nio.file.Path
import kotlin.test.assertContentEquals

class VaultManagerTests {

    val logger = LoggerInstance("Vault / File Provider")

    @Test
    fun `test with pseudo master key`(@TempDir dir: Path){
        val crypt = EncryptionManager(AesGcmProvider())
        val testKey = crypt.generateMasterKey()

        val keyProvider = object : MasterKeyProvider{
            override fun getMasterKey(): ByteArray = testKey.copyOf()
        }

        val fileProvider = FileVaultProvider(dir.resolve("vault.enc"))

        val vault = VaultManager(fileProvider, keyProvider, crypt)
        vault.save(testKey)

        logger.debug(testKey.toHexString())
        logger.debug(vault.load()?.toHexString())

        assertContentEquals(testKey, vault.load())

    }

}