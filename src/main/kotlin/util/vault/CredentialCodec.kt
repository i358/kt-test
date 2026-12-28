package util.vault

class CredentialCodec {
    fun encode(credential: Credential): String {
        with(credential) {
            require(key.isNotEmpty() && value.isNotEmpty()){
                "Key and value have not be empty"
            }
            val keyHex = key.toByteArray().toHexString()
            val keyValue = value.toByteArray().toHexString()
            return "$keyHex:$keyValue;$required"
        }
    }
    fun decode(encoded: String): Credential {
        val (keyHex, remainder) = encoded.split(':').also {
            require(it.size == 2) { "Malformed credential" }
        }

        val (valueHex, required) = remainder.split(';').also {
            require(it.size == 2) { "Malformed credential" }
        }

        require(keyHex.isNotEmpty() && valueHex.isNotEmpty()) {
            "Key and value must not be empty"
        }

        return Credential(
            key = keyHex.hexToByteArray().decodeToString(throwOnInvalidSequence = true),
            value = valueHex.hexToByteArray().decodeToString(throwOnInvalidSequence = true),
            required = required.toBooleanStrict()
        )
    }
}