package util.vault.platform.windows

import com.sun.jna.platform.win32.Crypt32Util
import util.checkDpApiSupport
import util.vault.crypto.EncryptionManager
import util.vault.storage.FileVaultStorage
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardOpenOption

class DpapiMasterKeyInitializer(
    private val keyFile: Path,
    private val vaultFile: Path,
    private val crypt: EncryptionManager
) {
    fun initialize(){
        checkDpApiSupport()
        check(Files.notExists(vaultFile)) { "Cannot initialize a master key for an existing vault." }

        val masterKey = crypt.generateMasterKey()

        try {
            val protectedKey = Crypt32Util.cryptProtectData(masterKey)
            Files.write(keyFile, protectedKey,
                StandardOpenOption.CREATE_NEW,
                StandardOpenOption.WRITE
                )
        } finally {
            masterKey.fill(0)
        }

    }
}