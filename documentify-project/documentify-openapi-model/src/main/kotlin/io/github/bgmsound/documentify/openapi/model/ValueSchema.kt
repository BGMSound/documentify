package io.github.bgmsound.documentify.openapi.model

data class ValueSchema(
    val type: ValueType,
    val format: String? = null,
    val enumValues: List<String> = emptyList(),
    override val name: String? = null,
    override val description: String? = null,
    override val nullable: Boolean? = null
) : SchemaNode
