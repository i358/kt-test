package util.vault

class CredentialCodec {
    fun encode(credential: Credential): String {
        with(credential) {
            val keyHex = key.toByteArray().toHexString()
            val keyValue = value.toByteArray().toHexString()
            return "$keyHex:$keyValue;$required"
        }
    }
}