import org.junit.jupiter.api.Test
import util.logger.Level
import util.logger.LoggerInstance
import util.vault.crypto.AesGcmProvider
import util.vault.crypto.EncryptionManager
import kotlin.test.assertEquals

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
        try {
            crypt.decrypt(corrupted, key)
        } catch (e: Exception) {
            logger.error("Error while decrypting corrupted data: ", exception = e)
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

}

