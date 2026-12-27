package util.vault

class CredentialCodec {
    fun encode(credential: Credential): String {
        val keyHex = credential.key.toByteArray().toHexString()
        val keyValue = credential.key.toByteArray().toHexString()
        return "$keyHex:$keyValue"
    }
}