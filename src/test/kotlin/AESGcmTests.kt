import util.logger.LoggerInstance
import util.vault.crypto.AesGcmProvider

fun main() {

    val logger = LoggerInstance("Vault/AES")

    val crypt = AesGcmProvider()

    val key = "0123456789ABCDEF0123456789ABCDEF".toByteArray(
        Charsets.UTF_8
    )

    val protected = crypt.encrypt("aes gcm instance test".toByteArray(), key)
    val unprotected = crypt.decrypt(protected, key)

    logger.info(
        """
        Protected: ${protected.toHexString()}
        Unprotected: ${unprotected.decodeToString()}
    """.trimIndent()
    )

}

