package io.github.bgmsound.documentify.openapi.restdocs

import io.github.bgmsound.documentify.openapi.model.HeaderFragment
import io.github.bgmsound.documentify.openapi.model.ParameterFragment
import io.github.bgmsound.documentify.openapi.model.ResponseFragment

class OperationInput(
    val summary: String? = null,
    val description: String? = null,
    val tags: List<String> = emptyList(),
    val parameters: List<ParameterFragment> = emptyList(),
    val responseHeaders: List<HeaderFragment> = emptyList(),
    val declaredResponses: List<ResponseFragment> = emptyList()
)
