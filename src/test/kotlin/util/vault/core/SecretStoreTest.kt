package util.vault.core

import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import util.vault.Credential
import util.vault.SecretStore
import util.vault.crypto.AesGcmProvider
import util.vault.crypto.EncryptionManager
import util.vault.platform.MasterKeyProvider
import util.vault.storage.FileVaultStorage
import java.nio.file.Path
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SecretStoreTest {

    @Test
    fun test(@TempDir dir: Path) = runBlocking {
        val crypt = EncryptionManager(AesGcmProvider())
        val testKey = crypt.generateMasterKey()
        val fileProvider = FileVaultStorage(dir.resolve("vault.enc"))
        val keyProvider = object : MasterKeyProvider{
            override fun getMasterKey(): ByteArray = testKey.copyOf()
        }

        val vault = VaultManager(fileProvider, keyProvider, crypt)

        val store = SecretStore(vault)
        store.set(Credential("token", "abc", true))
        coroutineScope {
            for (i in 1..10) {
                launch {
                    store.set(Credential("key.$i", "value.$i", true))
                }
            }
        }

        for (i in 1..10) {
            assertEquals("value.$i", store.get("key.$i"))
        }
        store.set(Credential("database.password", "123", false))
        val token = store.get("token")
        val password = store.get("database.password")


        assertEquals("abc", token)
        assertEquals("123", password)

        store.set(Credential("token", "124"))
        assertEquals("124", store.get("token"))
        assertTrue { store.remove("database.password") }

        assertNull(store.get("database.password"))
        assertFalse { store.remove("database.password") }
    }
}