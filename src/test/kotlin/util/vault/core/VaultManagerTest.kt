package util.vault.core

import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import util.logger.LoggerInstance
import util.vault.crypto.AesGcmProvider
import util.vault.crypto.EncryptionManager
import util.vault.platform.MasterKeyProvider
import util.vault.storage.FileVaultStorage
import java.nio.file.Path
import kotlin.test.assertContentEquals

class VaultManagerTest {

    val logger = LoggerInstance("Vault / File Provider")

    @Test
    fun `saves and loads vault with an in-memory master key provider`(@TempDir dir: Path) = runBlocking<Unit>{
        val crypt = EncryptionManager(AesGcmProvider())
        val testKey = crypt.generateMasterKey()
        val testData = "bye bye, world!".toByteArray()

        val keyProvider = object : MasterKeyProvider{
            override fun getMasterKey(): ByteArray = testKey.copyOf()
        }

        val fileProvider = FileVaultStorage(dir.resolve("vault.enc"))

        val vault = VaultManager(fileProvider, keyProvider, crypt)
        vault.save(testData)
        logger.debug("Master key -> ${testKey.toHexString()}")
        logger.debug(testData.decodeToString())
        logger.debug(vault.load()?.decodeToString())

        assertContentEquals(testData, vault.load())

    }

}