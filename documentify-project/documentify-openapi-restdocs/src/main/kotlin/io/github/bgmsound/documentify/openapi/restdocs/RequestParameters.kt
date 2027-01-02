package io.github.bgmsound.documentify.openapi.restdocs

import io.github.bgmsound.documentify.openapi.model.ParameterFragment
import io.github.bgmsound.documentify.openapi.model.ParameterLocation
import org.springframework.http.HttpHeaders

internal class RequestParameters(
    private val declared: List<ParameterFragment>,
    private val headers: HttpHeaders
) {
    val authScheme: String? = AuthScheme.of(headers.getFirst(HttpHeaders.AUTHORIZATION))
        ?: AuthScheme.of(declared.find(::isAuthorization)?.example)

    fun toFragments(): List<ParameterFragment> {
        return declared
            .filterNot(::isCoveredByAuthScheme)
            .map { if (it.location == ParameterLocation.HEADER) withActualExample(it) else it }
    }

    private fun isCoveredByAuthScheme(parameter: ParameterFragment): Boolean {
        return authScheme != null && isAuthorization(parameter)
    }

    private fun withActualExample(header: ParameterFragment): ParameterFragment {
        val value = headers.getFirst(header.name)
        val isCredential = isAuthorization(header) || AuthScheme.of(value) != null
        return header.copy(example = if (isCredential) null else value)
    }

    private fun isAuthorization(parameter: ParameterFragment): Boolean {
        return parameter.location == ParameterLocation.HEADER &&
            parameter.name.equals(HttpHeaders.AUTHORIZATION, ignoreCase = true)
    }
}
