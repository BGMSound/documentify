package io.github.bgmsound.documentify.openapi.model

data class ArraySchema(
    val items: SchemaNode,
    override val name: String? = null,
    override val description: String? = null,
    override val nullable: Boolean? = null
) : SchemaNode
