import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import util.logger.Level
import util.logger.LoggerInstance
import util.vault.core.VaultManager
import util.vault.crypto.AesGcmProvider
import util.vault.crypto.EncryptionManager
import util.vault.platform.windows.DpApiKeyInitializer
import util.vault.platform.windows.DpApiProvider
import util.vault.storage.FileVaultProvider
import java.nio.file.Path
import javax.crypto.AEADBadTagException
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class CryptoTests {

    @Test
    fun `aes gcm crypt decrypt test`() {

        val logger = LoggerInstance("Vault/AES")
        logger.level = Level.DEBUG
        val crypt = AesGcmProvider()

        val plaintext = "aes gcm instance test"

        val key = "0123456789ABCDEF0123456789ABCDEF".toByteArray(
            Charsets.UTF_8
        )

        val protected = crypt.encrypt(plaintext.toByteArray(), key)
        val unprotected = crypt.decrypt(protected, key)

        logger.debug(
            """
        AES GCM Instance Test
        Protected: 0x${protected.toHexString()}
        Unprotected: ${unprotected.decodeToString()}
    """.trimIndent()
        )

        assertEquals(plaintext, unprotected.decodeToString())

        /////////////////////////// corrupted data decryption test

        val corrupted = protected.copyOf()
        corrupted[corrupted.lastIndex] =
            (corrupted.last().toInt() xor 1).toByte()
        assertFailsWith<AEADBadTagException> {
            crypt.decrypt(corrupted, key)
        }

    }

    @Test
    fun `master key create and retrieve test`(){
        val logger = LoggerInstance("Vault/Master Key")
        val mkp = EncryptionManager(AesGcmProvider())
        val mkey = mkp.generateMasterKey().toHexString()
        logger.debug("""
            Master key generated
            0x$mkey
        """.trimIndent())
    }

    @Test
    fun `DPAPI Crypt Test`(@TempDir masterKeyDir: Path, @TempDir vaultFileDir: Path){
        val logger = LoggerInstance("Crypto / Vault")
        val crypt = EncryptionManager(AesGcmProvider())
        DpApiKeyInitializer(
            masterKeyDir.resolve("master.key"),
            vaultFileDir.resolve("vault.enc"),
            crypt
        )
            .initialize()

        val dpapi = DpApiProvider(masterKeyDir.resolve("master.key"))

        val fileProvider = FileVaultProvider(vaultFileDir.resolve("vault.enc"))

        val vault = VaultManager(fileProvider, dpapi, crypt)
        val data = "hello crypto! you can't read this. It's Schrodinger's hash.".toByteArray()

        vault.save(data)

        val newDpApi = DpApiProvider(masterKeyDir.resolve("master.key"))
        val newVault = VaultManager(fileProvider, newDpApi, crypt)

        logger.debug(data.decodeToString())
        logger.debug(vault.load()?.decodeToString())
        logger.debug(newVault.load()?.decodeToString())

        assertContentEquals(data, newVault.load())


    }

}

