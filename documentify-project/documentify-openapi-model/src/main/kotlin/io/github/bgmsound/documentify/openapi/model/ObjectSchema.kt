package io.github.bgmsound.documentify.openapi.model

data class ObjectSchema(
    val properties: List<SchemaProperty> = emptyList(),
    override val name: String? = null,
    override val description: String? = null,
    override val nullable: Boolean? = null
) : SchemaNode
