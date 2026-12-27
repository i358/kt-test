package util.vault.crypto

import java.security.SecureRandom

class EncryptionManager(private val provider: EncryptionProvider) {

    private val secureRandom = SecureRandom()

    fun encrypt(data: ByteArray, masterKey: ByteArray): ByteArray {
        return provider.encrypt(data, masterKey)
    }

    fun decrypt(data: ByteArray, masterKey: ByteArray): ByteArray {
        return provider.decrypt(data, masterKey)
    }

    fun generateMasterKey(): ByteArray {
        return ByteArray(provider.keySizeBytes).also {
            secureRandom.nextBytes(it)
        }
    }


}