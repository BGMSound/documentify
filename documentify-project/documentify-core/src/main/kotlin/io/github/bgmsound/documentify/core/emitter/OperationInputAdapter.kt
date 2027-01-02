package io.github.bgmsound.documentify.core.emitter

import io.github.bgmsound.documentify.core.specification.element.SpecElement
import io.github.bgmsound.documentify.core.specification.element.header.Header
import io.github.bgmsound.documentify.core.specification.element.parameter.Parameter
import io.github.bgmsound.documentify.core.specification.schema.document.DocumentSpec
import io.github.bgmsound.documentify.core.specification.schema.request.RequestSpec
import io.github.bgmsound.documentify.core.specification.schema.response.ResponseSpec
import io.github.bgmsound.documentify.openapi.model.BodyFragment
import io.github.bgmsound.documentify.openapi.model.HeaderFragment
import io.github.bgmsound.documentify.openapi.model.ParameterFragment
import io.github.bgmsound.documentify.openapi.model.ParameterLocation
import io.github.bgmsound.documentify.openapi.model.ResponseFragment
import io.github.bgmsound.documentify.openapi.model.ValueSchema
import io.github.bgmsound.documentify.openapi.model.ValueType
import io.github.bgmsound.documentify.openapi.restdocs.OperationInput
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType

internal class OperationInputAdapter(
    private val sampleAggregator: DocumentSpecSampleAggregator
) {
    fun adapt(documentSpec: DocumentSpec): OperationInput = OperationInput(
        summary = documentSpec.resource.summary,
        description = documentSpec.resource.description,
        tags = documentSpec.tags,
        parameters = parametersOf(documentSpec.request),
        responseHeaders = documentSpec.response.headers.map(::responseHeader),
        declaredResponses = documentSpec.otherResponses.map(::declaredResponse)
    )

    private fun parametersOf(request: RequestSpec): List<ParameterFragment> = buildList {
        addAll(documentedParameters(ParameterLocation.PATH, request.pathVariables))
        addAll(documentedParameters(ParameterLocation.QUERY, request.queryParameters))
        addAll(request.headers.map(::headerParameter))
    }

    private fun documentedParameters(
        location: ParameterLocation,
        parameters: List<Parameter>
    ): List<ParameterFragment> {
        return parameters
            .filterNot { it.build().isIgnored }
            .map { parameter(location, it) }
    }

    private fun parameter(location: ParameterLocation, parameter: Parameter): ParameterFragment = ParameterFragment(
        location = location,
        name = parameter.key,
        required = !parameter.build().isOptional,
        schema = ValueSchema(ValueType.STRING),
        description = parameter.description,
        example = parameter.sampleText()
    )

    private fun headerParameter(header: Header): ParameterFragment = ParameterFragment(
        location = ParameterLocation.HEADER,
        name = header.key,
        required = !header.build().isOptional,
        schema = ValueSchema(ValueType.STRING),
        description = header.description,
        example = header.sampleText()
    )

    private fun responseHeader(header: Header): HeaderFragment = HeaderFragment(
        name = header.key,
        required = !header.build().isOptional,
        schema = ValueSchema(ValueType.STRING),
        description = header.description,
        example = header.sampleText()
    )

    private fun declaredResponse(response: ResponseSpec): ResponseFragment = ResponseFragment(
        status = response.statusCode,
        verified = false,
        headers = response.headers.map(::responseHeader),
        body = declaredBody(response)
    )

    private fun declaredBody(response: ResponseSpec): BodyFragment? {
        if (response.fields.isEmpty()) return null
        return BodyFragment(
            contentType = declaredContentType(response),
            example = SpecElement.OBJECT_MAPPER.writeValueAsString(sampleAggregator.aggregate(response.fields))
        )
    }

    private fun declaredContentType(response: ResponseSpec): String {
        val declared = response.headers.find { it.key.equals(HttpHeaders.CONTENT_TYPE, ignoreCase = true) }
        val mediaType = declared?.sampleText()?.let(MediaType::parseMediaType) ?: MediaType.APPLICATION_JSON
        return "${mediaType.type}/${mediaType.subtype}"
    }

    private fun SpecElement.sampleText(): String? = if (hasSample()) sample.toString() else null
}
