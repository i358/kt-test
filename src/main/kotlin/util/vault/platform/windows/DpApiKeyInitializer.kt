package util.vault.platform.windows

import util.checkDpApiSupport
import util.vault.crypto.EncryptionManager
import util.vault.storage.FileVaultProvider
import java.nio.file.Files
import java.nio.file.Path

class DpApiKeyInitializer(
    private val keyFile: Path,
    private val vaultFile: Path,
    private val crypt: EncryptionManager
) {
    fun initialize(){
        checkDpApiSupport()
        val fileProvider = FileVaultProvider(vaultFile)
        check(Files.notExists(vaultFile)) { "Cannot initialize a master key for an existing vault." }

        val masterKey = crypt.generateMasterKey()
        fileProvider.write(masterKey)
        masterKey.fill(0)
    }
}