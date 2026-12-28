package util.vault

class VaultCodec(
    val version: Int = 1,
    private val credentialCodec: CredentialCodec = CredentialCodec()
) {

    init {
        require(version > 0)
    }

    fun encode(credentials: List<Credential>): String{
        require(credentials.distinctBy{it.key}.size == credentials.size){
            "Duplicate credential key"
        }
        return credentials.joinToString(
            "|",
            "v$version[",
            "]"
        ){credentialCodec.encode(it)}
    }

    fun decode(encoded: String): List<Credential>{
        val prefix = "v$version["
        require(encoded.startsWith(prefix) && encoded.endsWith("]")){
            "Malformed data"
        }

        val content = encoded.removePrefix(prefix).removeSuffix("]")

        if(content.isEmpty()) return emptyList()


        val credentials = content.split("|").map { credentialCodec.decode(it) }

        require(credentials.distinctBy{it.key}.size == credentials.size){
            "Duplicate credential key"
        }

        return credentials
    }

}