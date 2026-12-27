package util.vault.crypto

import org.junit.jupiter.api.Test
import util.logger.Level
import util.logger.LoggerInstance
import javax.crypto.AEADBadTagException
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class AesGcmProviderTest {

    @Test
    fun `encrypts decrypts and rejects tampered data`() {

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

}
