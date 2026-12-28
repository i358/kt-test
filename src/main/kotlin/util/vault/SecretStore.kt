package util.vault

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import util.vault.core.VaultManager

class SecretStore(
    private val vaultManager: VaultManager,
    private val vaultCodec: VaultCodec = VaultCodec()
) {
    private val mutex = Mutex()
    private suspend fun readCredentials(): Map<String, Credential> {
        val data = vaultManager.load() ?: return emptyMap()
        val decoded = vaultCodec.decode(
            data.decodeToString(throwOnInvalidSequence = true)
        )

        return decoded.associateBy { it.key }
    }

    suspend fun get(key: String): String? {
        return readCredentials()[key]?.value
    }

    suspend fun set(credential: Credential) {
        mutex.withLock {
            val records = readCredentials().toMutableMap()
            records[credential.key] = credential
            val list = records.values.toList()
            writeCredentials(list)
        }
    }

    suspend fun remove(key: String): Boolean = mutex.withLock {
        val records = readCredentials().toMutableMap()
        records.remove(key) ?: return@withLock false
        val list = records.values.toList()
        writeCredentials(list)
        true
    }

    private suspend fun writeCredentials(list: List<Credential>) {
        val encoded = vaultCodec.encode(list).toByteArray()
        vaultManager.save(encoded)
    }


}