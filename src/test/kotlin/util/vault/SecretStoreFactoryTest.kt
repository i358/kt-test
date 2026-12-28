package util.vault

import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.condition.EnabledOnOs
import org.junit.jupiter.api.condition.OS
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Files
import java.nio.file.Path
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

@EnabledOnOs(OS.WINDOWS)
class SecretStoreFactoryTest {

    @Test
    fun `creates and reopens a Windows vault`(@TempDir dir: Path) = runBlocking<Unit> {
        val first = SecretStoreFactory.openOrCreate(dir)
        first.set(Credential("demo", "test data", true))

        assertTrue(Files.isRegularFile(dir.resolve("master.key")))
        assertTrue(Files.isRegularFile(dir.resolve("vault.enc")))
        val reopened = SecretStoreFactory.openOrCreate(dir)

        assertEquals("test data", reopened.get("demo"))
    }

    @Test
    fun `does not initialize a missing key for an existing vault`(@TempDir dir: Path) = runBlocking<Unit> {
        val vaultFile = dir.resolve("vault.enc")
        Files.write(vaultFile, byteArrayOf(1))

        assertFailsWith<IllegalStateException> {
            SecretStoreFactory.openOrCreate(dir)
        }

        assertTrue(Files.notExists(dir.resolve("master.key")))
    }
}
