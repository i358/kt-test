package util.vault.platform.windows

import com.sun.jna.platform.win32.Crypt32Util.cryptUnprotectData
import util.vault.platform.MasterKeyProvider
import java.nio.file.Files
import java.nio.file.Path


class DpApiProvider(private val keyfile: Path): MasterKeyProvider {
    override fun getMasterKey(): ByteArray {
        checkDpApiSupport()
        val protectedData = Files.readAllBytes(keyfile)
        if (protectedData.isEmpty()) {
            throw IllegalStateException("Protected master key file is empty.")
        }
        return cryptUnprotectData(protectedData)
    }
    private fun checkDpApiSupport() {
        val os = System.getProperty("os.name").orEmpty()
        if (!os.startsWith("Windows", ignoreCase = true)) {
            throw UnsupportedOperationException("DPAPI is only supported on Windows.")
        }
    }
}