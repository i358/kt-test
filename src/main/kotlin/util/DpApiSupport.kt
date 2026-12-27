package util


fun checkDpApiSupport() {
    val os = System.getProperty("os.name").orEmpty()
    if (!os.startsWith("Windows", ignoreCase = true)) {
        throw UnsupportedOperationException("DPAPI is only supported on Windows.")
    }
}