package util.vault.crypto

import java.security.SecureRandom

class EncryptionManager(private val provider: EncryptionProvider) {

    private val secureRandom = SecureRandom()

    fun encrypt(data: ByteArray, masterkey: ByteArray): ByteArray {
        return provider.encrypt(data, masterkey)
    }

    fun decrypt(data: ByteArray, masterkey: ByteArray): ByteArray {
        return provider.decrypt(data, masterkey)
    }

    fun generateMasterKey(): ByteArray {
        return ByteArray(provider.keySizeBytes).also {
            secureRandom.nextBytes(it)
        }
    }


}