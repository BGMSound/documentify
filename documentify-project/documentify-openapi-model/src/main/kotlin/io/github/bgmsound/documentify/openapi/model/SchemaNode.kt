package io.github.bgmsound.documentify.openapi.model

sealed interface SchemaNode {
    val name: String?
    val description: String?
    val nullable: Boolean?
}
