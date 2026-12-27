package util.vault.crypto

import org.junit.jupiter.api.Test
import util.logger.LoggerInstance

class EncryptionManagerTest {

    @Test
    fun `generates master key`(){
        val logger = LoggerInstance("Vault/Master Key")
        val mkp = EncryptionManager(AesGcmProvider())
        val mkey = mkp.generateMasterKey().toHexString()
        logger.debug("""
            Master key generated
            0x$mkey
        """.trimIndent())
    }

}
