package util.vault.crypto

interface EncryptionProvider {
    val keySizeBytes: Int
    fun encrypt(unprotectedData: ByteArray, key: ByteArray): ByteArray
    fun decrypt(protectedData: ByteArray, key: ByteArray): ByteArray
}