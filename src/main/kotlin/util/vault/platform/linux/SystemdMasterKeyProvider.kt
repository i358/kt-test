package util.vault.platform.linux

import util.vault.platform.MasterKeyProvider
import java.nio.file.Files
import java.nio.file.Paths

/**
 * Provides access to master keys supplied through systemd credentials.
 *
 * The provider resolves the credential directory using the
 * `CREDENTIALS_DIRECTORY` environment variable and reads the requested
 * credential as raw binary data.
 *
 * The credential must be made available to the service by systemd,
 * for example through `LoadCredential=` or `LoadCredentialEncrypted=`.
 *
 * @property credentialName Name of the credential file provided by systemd.
 * @since 1.0.0
 *
 * @see util.vault.platform.MasterKeyProvider
 */

class SystemdMasterKeyProvider(private val credentialName: String) : MasterKeyProvider {
    override fun getMasterKey(): ByteArray {
        val cd = System.getenv("CREDENTIALS_DIRECTORY")
        cd ?: throw IllegalStateException("CREDENTIALS_DIRECTORY environment is missing.")
        val dir = Paths.get(cd).toAbsolutePath().normalize()
        val name = Paths.get(credentialName)

        if (
            name.isAbsolute ||
            name.nameCount != 1 ||
            credentialName == "." ||
            credentialName == ".."
        ) {
            throw SecurityException("Invalid credential filename.")
        }

        val keyfile = dir.resolve(name).normalize()
        if (!keyfile.startsWith(dir)) {
            throw SecurityException("Credential path escapes the systemd credential directory.")
        }

        val key = Files.readAllBytes(keyfile)

        if(key.isEmpty()) throw IllegalStateException("Master key file is empty.")

        return key
    }
}