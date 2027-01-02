package io.github.bgmsound.documentify.openapi.model

import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonObjectBuilder
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

internal object FragmentJsonWriter {
    fun write(fragment: OperationFragment): JsonObject = buildJsonObject {
        put("formatVersion", FragmentJson.FORMAT_VERSION)
        put("source", writeSource(fragment.source))
        put("operation", writeMetadata(fragment.operation))
        put("request", writeRequest(fragment.request))
        put("responses", JsonArray(fragment.responses.map(::writeResponse)))
    }

    private fun writeSource(source: FragmentSource): JsonObject = buildJsonObject {
        put("testClass", source.testClass)
        put("testMethod", source.testMethod)
    }

    private fun writeMetadata(metadata: OperationMetadata): JsonObject = buildJsonObject {
        put("name", metadata.name)
        put("method", metadata.method)
        put("path", metadata.path)
        putIfPresent("summary", metadata.summary)
        putIfPresent("description", metadata.description)
        putStrings("tags", metadata.tags)
    }

    private fun writeRequest(request: RequestFragment): JsonObject = buildJsonObject {
        putStrings("auth", request.auth)
        putObjects("parameters", request.parameters.map(::writeParameter))
        request.body?.let { put("body", writeBody(it)) }
    }

    private fun writeParameter(parameter: ParameterFragment): JsonObject = buildJsonObject {
        put("in", parameter.location.value)
        put("name", parameter.name)
        putIfPresent("description", parameter.description)
        put("required", parameter.required)
        put("schema", writeSchema(parameter.schema))
        putIfPresent("example", parameter.example)
    }

    private fun writeResponse(response: ResponseFragment): JsonObject = buildJsonObject {
        put("status", response.status)
        put("verified", response.verified)
        putObjects("headers", response.headers.map(::writeHeader))
        response.body?.let { put("body", writeBody(it)) }
    }

    private fun writeHeader(header: HeaderFragment): JsonObject = buildJsonObject {
        put("name", header.name)
        putIfPresent("description", header.description)
        put("required", header.required)
        put("schema", writeSchema(header.schema))
        putIfPresent("example", header.example)
    }

    private fun writeBody(body: BodyFragment): JsonObject = buildJsonObject {
        putIfPresent("contentType", body.contentType)
        body.schema?.let { put("schema", writeSchema(it)) }
        putIfPresent("example", body.example)
    }

    private fun writeSchema(schema: SchemaNode): JsonObject = buildJsonObject {
        put("type", typeName(schema))
        putIfPresent("name", schema.name)
        putIfPresent("description", schema.description)
        schema.nullable?.let { put("nullable", it) }
        when (schema) {
            is ObjectSchema -> putObjects("properties", schema.properties.map(::writeProperty))
            is ArraySchema -> put("items", writeSchema(schema.items))
            is ValueSchema -> {
                putIfPresent("format", schema.format)
                putStrings("enum", schema.enumValues)
            }
        }
    }

    private fun typeName(schema: SchemaNode): String = when (schema) {
        is ObjectSchema -> SchemaTypeName.OBJECT
        is ArraySchema -> SchemaTypeName.ARRAY
        is ValueSchema -> schema.type.value
    }

    private fun writeProperty(property: SchemaProperty): JsonObject = buildJsonObject {
        put("name", property.name)
        if (property.optional) put("optional", true)
        put("schema", writeSchema(property.schema))
    }

    private fun JsonObjectBuilder.putIfPresent(key: String, value: String?) {
        if (value != null) put(key, value)
    }

    private fun JsonObjectBuilder.putStrings(key: String, values: List<String>) {
        if (values.isNotEmpty()) put(key, JsonArray(values.map(::JsonPrimitive)))
    }

    private fun JsonObjectBuilder.putObjects(key: String, values: List<JsonObject>) {
        if (values.isNotEmpty()) put(key, JsonArray(values))
    }
}
