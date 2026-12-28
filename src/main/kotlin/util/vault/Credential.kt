package util.vault

data class Credential(
    val key: String,
    val value: String,
    val required: Boolean = false,
    val version: Int? = 1
) {

}