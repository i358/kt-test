package util.vault

import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

class CredentialCodecTest {
    @Test
    fun `normal credential encode to decode`() {
        val codec = CredentialCodec()
        val res = codec.encode(Credential("test", "value", false))
        val decodedRes = codec.decode(res)

        println(res)
        println(decodedRes)

        assertEquals("value", decodedRes.value)
        assertEquals("test", decodedRes.key)
        assertEquals(false, decodedRes.required)
    }

    @Test
    fun `encode to decode test for turkish letters`(){

    }

    @Test
    fun `malformed throw exception test`(){

    }
}