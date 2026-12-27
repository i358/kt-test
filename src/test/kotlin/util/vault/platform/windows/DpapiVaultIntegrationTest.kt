package util.vault.platform.windows

import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import util.logger.LoggerInstance
import util.vault.core.VaultManager
import util.vault.crypto.AesGcmProvider
import util.vault.crypto.EncryptionManager
import util.vault.storage.FileVaultStorage
import java.nio.file.Path
import kotlin.test.assertContentEquals

class DpapiVaultIntegrationTest {

    @Test
    fun `loads saved vault with a new DPAPI provider`(@TempDir masterKeyDir: Path, @TempDir vaultFileDir: Path) =
        runBlocking<Unit> {
            val logger = LoggerInstance("Crypto / Vault")
            val crypt = EncryptionManager(AesGcmProvider())
            DpapiMasterKeyInitializer(
                masterKeyDir.resolve("master.key"),
                vaultFileDir.resolve("vault.enc"),
                crypt
            )
                .initialize()

            val dpapi = DpapiMasterKeyProvider(masterKeyDir.resolve("master.key"))

            val fileProvider = FileVaultStorage(vaultFileDir.resolve("vault.enc"))

            val vault = VaultManager(fileProvider, dpapi, crypt)
            val data = "hello crypto! you can't read this. It's Schrodinger's hash.".toByteArray()

            vault.save(data)

            val newDpApi = DpapiMasterKeyProvider(masterKeyDir.resolve("master.key"))
            val newVault = VaultManager(fileProvider, newDpApi, crypt)

            logger.debug(data.decodeToString())
            logger.debug(vault.load()?.decodeToString())
            logger.debug(newVault.load()?.decodeToString())

            assertContentEquals(data, newVault.load())


        }

}
