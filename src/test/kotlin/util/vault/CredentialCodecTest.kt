package util.vault

import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class CredentialCodecTest {
    @Test
    fun `normal credential encode to decode`() {
        val codec = CredentialCodec()
        val res = codec.encode(Credential("test", "lorem ipsum dot", false))
        val decodedRes = codec.decode(res)

        println(res)
        with(decodedRes){
            val l = arrayListOf(key, value, required, version)
            println(l)
        }

        assertEquals("lorem ipsum dot", decodedRes.value)
        assertEquals("test", decodedRes.key)
        assertEquals(false, decodedRes.required)
    }

    @Test
    fun `encode to decode test for turkish letters`(){
        val codec = CredentialCodec()
        val res = codec.encode(Credential("test", "ştıçğüöç", false))
        val decodedRes = codec.decode(res)

        println(res)
        with(decodedRes){
            val l = arrayListOf(key, value, required, version)
            println(l)
        }

        assertEquals("ştıçğüöç", decodedRes.value)
        assertEquals("test", decodedRes.key)
        assertEquals(false, decodedRes.required)
    }

    @Test
    fun `rejects malformed credentials`() {
        val codec = CredentialCodec()

        assertFailsWith<IllegalArgumentException> {
            codec.decode("61:62;maybe")
        }

        assertFailsWith<IllegalArgumentException> {
            codec.decode("61:62;true:extra")
        }
    }
}