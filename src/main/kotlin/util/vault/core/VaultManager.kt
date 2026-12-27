package util.vault.core

import util.vault.crypto.EncryptionManager
import util.vault.platform.MasterKeyProvider

class VaultManager(
    private val vaultProvider: VaultProvider,
    private val masterKeyProvider: MasterKeyProvider,
    private val crypt: EncryptionManager
) {

    fun load(): ByteArray? {
        val protectedData = vaultProvider.read() ?: return null
        val masterKey = masterKeyProvider.getMasterKey()
        return crypt.decrypt(protectedData, masterKey)
    }

    fun save(data: ByteArray){
        val masterKey = masterKeyProvider.getMasterKey()
        val protectedData = crypt.encrypt(data, masterKey)
        vaultProvider.write(protectedData)
    }

}