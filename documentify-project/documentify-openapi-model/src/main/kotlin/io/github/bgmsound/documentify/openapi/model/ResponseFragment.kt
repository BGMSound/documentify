package io.github.bgmsound.documentify.openapi.model

data class ResponseFragment(
    val status: Int,
    val verified: Boolean,
    val headers: List<HeaderFragment> = emptyList(),
    val body: BodyFragment? = null
)
