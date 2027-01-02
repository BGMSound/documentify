package io.github.bgmsound.documentify.openapi.model

data class OperationMetadata(
    val name: String,
    val method: String,
    val path: String,
    val summary: String? = null,
    val description: String? = null,
    val tags: List<String> = emptyList()
)
