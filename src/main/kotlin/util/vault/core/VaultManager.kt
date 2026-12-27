package util.vault.core

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import util.vault.crypto.EncryptionManager
import util.vault.platform.MasterKeyProvider

class VaultManager(
    private val vaultStorage: VaultStorage,
    private val masterKeyProvider: MasterKeyProvider,
    private val crypt: EncryptionManager
) {

    suspend fun load(): ByteArray? = withContext(Dispatchers.IO) {
        val protectedData = vaultStorage.read() ?: return@withContext null
        val masterKey = masterKeyProvider.getMasterKey()
        crypt.decrypt(protectedData, masterKey)
    }

    suspend fun save(data: ByteArray) = withContext(Dispatchers.IO) {
        val masterKey = masterKeyProvider.getMasterKey()
        val protectedData = crypt.encrypt(data, masterKey)
        vaultStorage.write(protectedData)
    }

}
