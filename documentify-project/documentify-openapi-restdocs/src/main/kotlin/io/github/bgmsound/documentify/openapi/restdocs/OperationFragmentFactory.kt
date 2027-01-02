package io.github.bgmsound.documentify.openapi.restdocs

import io.github.bgmsound.documentify.openapi.model.BodyFragment
import io.github.bgmsound.documentify.openapi.model.FragmentSource
import io.github.bgmsound.documentify.openapi.model.OperationFragment
import io.github.bgmsound.documentify.openapi.model.OperationMetadata
import io.github.bgmsound.documentify.openapi.model.RequestFragment
import io.github.bgmsound.documentify.openapi.model.ResponseFragment
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.restdocs.RestDocumentationContext
import org.springframework.restdocs.generate.RestDocumentationGenerator
import org.springframework.restdocs.operation.Operation
import org.springframework.restdocs.operation.OperationRequest
import org.springframework.restdocs.operation.OperationResponse
import org.springframework.restdocs.snippet.RestDocumentationContextPlaceholderResolver
import org.springframework.util.PropertyPlaceholderHelper

internal class OperationFragmentFactory(
    private val input: OperationInput
) {
    fun create(operation: Operation, context: RestDocumentationContext): OperationFragment = OperationFragment(
        source = FragmentSource(context.testClass.name, context.testMethodName),
        operation = metadata(operation, context),
        request = request(operation.request),
        responses = listOf(verifiedResponse(operation.response)) + input.declaredResponses
    )

    private fun metadata(operation: Operation, context: RestDocumentationContext): OperationMetadata {
        return OperationMetadata(
            name = resolveName(operation, context),
            method = operation.request.method.name(),
            path = PathTemplate.normalize(urlTemplateOf(operation)),
            summary = input.summary?.ifBlank { null },
            description = input.description?.ifBlank { null },
            tags = input.tags
        )
    }

    private fun resolveName(operation: Operation, context: RestDocumentationContext): String {
        return PLACEHOLDERS.replacePlaceholders(operation.name, RestDocumentationContextPlaceholderResolver(context))
    }

    private fun urlTemplateOf(operation: Operation): String {
        val urlTemplate = operation.attributes[RestDocumentationGenerator.ATTRIBUTE_NAME_URL_TEMPLATE]
        return checkNotNull(urlTemplate as? String) {
            "Operation '${operation.name}' has no URL template. Pass the URI as a template string with variables, " +
                "such as uri(\"/users/{id}\", 1)"
        }
    }

    private fun request(request: OperationRequest): RequestFragment {
        val parameters = RequestParameters(input.parameters, request.headers)
        return RequestFragment(
            auth = listOfNotNull(parameters.authScheme),
            parameters = parameters.toFragments(),
            body = body(request.headers, request.content, request.contentAsString)
        )
    }

    private fun verifiedResponse(response: OperationResponse): ResponseFragment = ResponseFragment(
        status = response.status.value(),
        verified = true,
        headers = input.responseHeaders.map { it.copy(example = response.headers.getFirst(it.name)) },
        body = body(response.headers, response.content, response.contentAsString)
    )

    private fun body(headers: HttpHeaders, content: ByteArray, text: String): BodyFragment? {
        if (content.isEmpty()) return null
        val contentType = headers.contentType
        return BodyFragment(
            contentType = contentType?.let { "${it.type}/${it.subtype}" },
            example = if (contentType == null || isText(contentType)) text else null
        )
    }

    private fun isText(contentType: MediaType): Boolean {
        return contentType.type == "text" || TEXT_SUBTYPE.containsMatchIn(contentType.subtype)
    }

    private companion object {
        val PLACEHOLDERS = PropertyPlaceholderHelper("{", "}")
        val TEXT_SUBTYPE = Regex("""(^|\+|-)(json|xml|yaml|ndjson|x-www-form-urlencoded|graphql|javascript)$""")
    }
}
