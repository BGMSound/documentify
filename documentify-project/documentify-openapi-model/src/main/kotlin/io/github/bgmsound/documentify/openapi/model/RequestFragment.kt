package io.github.bgmsound.documentify.openapi.model

data class RequestFragment(
    val auth: List<String> = emptyList(),
    val parameters: List<ParameterFragment> = emptyList(),
    val body: BodyFragment? = null
)
