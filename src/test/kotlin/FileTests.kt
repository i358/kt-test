import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import util.vault.storage.FileVaultProvider
import java.nio.file.Path
import kotlin.test.assertContentEquals
import kotlin.test.assertNull

class FileTests {

    @Test
    fun `returns null when vault does not exist`(@TempDir dir: Path){
        val provider = FileVaultProvider(dir.resolve("vault.enc"))

        assertNull(provider.read())
    }

    @Test
    fun `writes and reads vault data`(@TempDir dir: Path){
        val provider = FileVaultProvider(dir.resolve("vault.enc"))
        val data = "test data".toByteArray()

        provider.write(data)

        assertContentEquals(data, provider.read())
    }

    @Test
    fun `replaces existing vault data`(@TempDir dir: Path){
        val provider = FileVaultProvider(dir.resolve("vault.enc"))
        val oldData = "old data".toByteArray()
        val newData = "new data".toByteArray()

        provider.write(oldData)
        provider.write(newData)

        assertContentEquals(newData, provider.read())
    }

}