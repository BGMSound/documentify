package io.github.bgmsound.documentify.openapi.restdocs

internal object PathTemplate {
    private val ORIGIN = Regex("^[a-zA-Z][a-zA-Z0-9+.-]*://[^/?#]*")
    private val VARIABLE_PATTERN = Regex("""\{([^{}:/]+):(?:[^{}]|\{[^{}]*})*}""")

    fun normalize(urlTemplate: String): String {
        val path = urlTemplate
            .replace(ORIGIN, "")
            .replace(VARIABLE_PATTERN, "{$1}")
            .substringBefore('?')
            .substringBefore('#')
        return if (path.startsWith("/")) path else "/$path"
    }
}
