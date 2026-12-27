package util.vault.core

import util.vault.crypto.EncryptionManager
import util.vault.platform.MasterKeyProvider

class VaultManager(
    private val vaultStorage: VaultStorage,
    private val masterKeyProvider: MasterKeyProvider,
    private val crypt: EncryptionManager
) {

    fun load(): ByteArray? {
        val protectedData = vaultStorage.read() ?: return null
        val masterKey = masterKeyProvider.getMasterKey()
        return crypt.decrypt(protectedData, masterKey)
    }

    fun save(data: ByteArray){
        val masterKey = masterKeyProvider.getMasterKey()
        val protectedData = crypt.encrypt(data, masterKey)
        vaultStorage.write(protectedData)
    }

}