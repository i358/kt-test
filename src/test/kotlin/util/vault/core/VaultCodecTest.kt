package util.vault.core

import org.junit.jupiter.api.Test
import util.vault.Credential
import util.vault.VaultCodec
import kotlin.test.assertEquals

class VaultCodecTest {

    @Test
    fun `encodes and decodes multiple credentials`() {
        val codec = VaultCodec()
        val credentials = listOf(
            Credential("token", "abcabc", true),
            Credential("db.password", "password:;|", false)
        )

        val decoded = codec.decode(codec.encode(credentials))

        println(decoded.joinToString("\n") { "${it.key}:${it.value}" })

        assertEquals(credentials.size, decoded.size)
        credentials.zip(decoded).forEach { (expected, actual) ->
            assertEquals(expected.key, actual.key)
            assertEquals(expected.value, actual.value)
            assertEquals(expected.required, actual.required)
        }
    }

}