package io.github.bgmsound.documentify.openapi.model

data class SchemaProperty(
    val name: String,
    val schema: SchemaNode,
    val optional: Boolean = false
)
