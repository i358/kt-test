package util.vault.storage

import util.vault.core.VaultProvider
import java.nio.file.Files
import java.nio.file.NoSuchFileException
import java.nio.file.Path
import java.nio.file.StandardCopyOption

class FileVaultProvider(private val vaultFile: Path): VaultProvider {

    override fun read(): ByteArray? {
        return try{
           Files.readAllBytes(vaultFile)
        }catch (e: NoSuchFileException){
            null
        }
    }

    override fun write(protectedData: ByteArray) {
        val dir = vaultFile.toAbsolutePath().parent
        val tmpFile = Files.createTempFile(dir,"enc.", ".tmp")
        try {
            Files.write(tmpFile, protectedData)

            Files.move(
                tmpFile,
                vaultFile,
                StandardCopyOption.ATOMIC_MOVE,
                StandardCopyOption.REPLACE_EXISTING
            )
        } finally {
            Files.deleteIfExists(tmpFile)
        }

    }

}