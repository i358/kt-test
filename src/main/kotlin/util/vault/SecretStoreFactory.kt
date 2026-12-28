package util.vault

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import util.logger.LoggerInstance
import util.vault.core.VaultManager
import util.vault.crypto.AesGcmProvider
import util.vault.crypto.EncryptionManager
import util.vault.platform.MasterKeyProvider
import util.vault.platform.linux.SystemdMasterKeyProvider
import util.vault.platform.windows.DpapiMasterKeyInitializer
import util.vault.platform.windows.DpapiMasterKeyProvider
import util.vault.storage.FileVaultStorage
import java.nio.file.Files
import java.nio.file.Path

/**
 * Assembles a file-backed [SecretStore] using the current platform's master key provider.
 *
 * Windows uses a DPAPI-protected master key. Linux expects a supplied systemd credential.
 * Reuse the returned store for all accesses to the same vault within an application.
 *
 * @see SecretStore
 * @see VaultManager
 */
object SecretStoreFactory {

    private val logger = LoggerInstance("Vault / Factory")

    /**
     * Opens the store in [directory], creating its directory and Windows master key if needed.
     *
     * An existing vault is never given a newly generated master key. On Linux, the caller
     * must provision the systemd credential before using the store.
     *
     * @param directory Directory containing the encrypted vault and, on Windows, its protected key.
     * @param linuxCredentialName Name of the master key credential supplied by systemd.
     * @return A store configured with the platform-appropriate master key provider.
     * @throws UnsupportedOperationException If the current operating system is unsupported.
     * @throws IllegalStateException If a Windows master key is missing for an existing vault.
     */
    suspend fun openOrCreate(
        directory: Path,
        linuxCredentialName: String = "master.key"
    ): SecretStore = withContext(Dispatchers.IO) {
        val dir = directory.toAbsolutePath().normalize()
        val os = System.getProperty("os.name").orEmpty()

        if (!os.startsWith("Windows", ignoreCase = true) &&
            !os.equals("Linux", ignoreCase = true)
        ) {
            throw UnsupportedOperationException("Unsupported platform: $os")
        }

        Files.createDirectories(dir)
        val vaultFile = dir.resolve("vault.enc")
        val crypt = EncryptionManager(AesGcmProvider())

        val keyProvider = createMasterKeyProvider(
            os, dir, vaultFile, crypt, linuxCredentialName
        )

        logger.info("Vault configured for $os")
        SecretStore(VaultManager(FileVaultStorage(vaultFile), keyProvider, crypt))
    }

    private fun createMasterKeyProvider(
        os: String,
        directory: Path,
        vaultFile: Path,
        crypt: EncryptionManager,
        linuxCredentialName: String
    ): MasterKeyProvider = when {
        os.startsWith("Windows", ignoreCase = true) -> {
            val keyFile = directory.resolve("master.key")
            if (Files.notExists(keyFile)) {
                DpapiMasterKeyInitializer(keyFile, vaultFile, crypt).initialize()
                logger.info("DPAPI master key initialized")
            }
            DpapiMasterKeyProvider(keyFile)
        }
        os.equals("Linux", ignoreCase = true) -> {
            SystemdMasterKeyProvider(linuxCredentialName)
        }
        else -> throw UnsupportedOperationException("Unsupported platform: $os")
    }
}
