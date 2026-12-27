package util.vault.core

interface VaultProvider {

    fun read(): ByteArray?

    fun write(protectedData: ByteArray)

}