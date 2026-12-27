package util.vault.crypto

import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

class AesGcmProvider : EncryptionProvider {

    private val secureRandom = SecureRandom()

    companion object {
        private const val KEY_SIZE_BYTES = 32
        private const val IV_SIZE_BYTES = 12
        private const val TAG_SIZE_BITS = 128
    }

    override fun encrypt(unprotectedData: ByteArray, key: ByteArray): ByteArray {
        require(key.size == KEY_SIZE_BYTES) {
            "AES-256 requires a 32-byte key."
        }
        val nonce = generateNonce()
        val secretKey = SecretKeySpec(key, "AES")
        val pSPec = GCMParameterSpec(TAG_SIZE_BITS, nonce)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")

        cipher.init(Cipher.ENCRYPT_MODE, secretKey, pSPec)
        val enc = cipher.doFinal(unprotectedData)
        return nonce + enc
    }

    override fun decrypt(protectedData: ByteArray, key: ByteArray): ByteArray {

        require(key.size == KEY_SIZE_BYTES) {
            "AES-256 requires a 32-byte key."
        }

        require(protectedData.size >= IV_SIZE_BYTES + TAG_SIZE_BITS / 8){
            "Encrypted data is too short."
        }

        val nonce = protectedData.copyOfRange(0, IV_SIZE_BYTES)
        val protected = protectedData.copyOfRange(IV_SIZE_BYTES, protectedData.size)
        val secretKey = SecretKeySpec(key, "AES")
        val pSpec = GCMParameterSpec(TAG_SIZE_BITS, nonce)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")

        cipher.init(Cipher.DECRYPT_MODE, secretKey, pSpec)

        return cipher.doFinal(protected)

    }

    private fun generateNonce(): ByteArray {
        val randomBytes: ByteArray = ByteArray(IV_SIZE_BYTES)
        secureRandom.nextBytes(randomBytes)
        return randomBytes
    }

    override val keySizeBytes: Int
        get() = KEY_SIZE_BYTES


}