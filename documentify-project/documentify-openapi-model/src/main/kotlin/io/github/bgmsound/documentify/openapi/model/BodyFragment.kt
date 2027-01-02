package io.github.bgmsound.documentify.openapi.model

data class BodyFragment(
    val contentType: String? = null,
    val schema: SchemaNode? = null,
    val example: String? = null
)
