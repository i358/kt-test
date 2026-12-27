package util.vault.core

interface VaultStorage {

    fun read(): ByteArray?

    fun write(protectedData: ByteArray)

}