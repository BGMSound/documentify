package io.github.bgmsound.documentify.openapi.restdocs

internal object AuthScheme {
    private val SUPPORTED = listOf("bearer", "basic")

    fun of(headerValue: String?): String? {
        return SUPPORTED.find {
            headerValue?.startsWith("$it ", ignoreCase = true) == true
        }
    }
}
