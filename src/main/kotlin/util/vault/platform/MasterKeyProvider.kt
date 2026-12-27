package util.vault.platform

interface MasterKeyProvider {

    fun getMasterKey(): ByteArray

}