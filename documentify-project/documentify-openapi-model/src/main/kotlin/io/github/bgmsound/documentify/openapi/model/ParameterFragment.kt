package io.github.bgmsound.documentify.openapi.model

data class ParameterFragment(
    val location: ParameterLocation,
    val name: String,
    val required: Boolean,
    val schema: SchemaNode,
    val description: String? = null,
    val example: String? = null
)
