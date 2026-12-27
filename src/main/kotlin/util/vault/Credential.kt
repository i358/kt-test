package util.vault

class Credential(
    val key: String,
    val value: String,
    val required: Boolean = false,
    val version: Int? = 1
) {

}