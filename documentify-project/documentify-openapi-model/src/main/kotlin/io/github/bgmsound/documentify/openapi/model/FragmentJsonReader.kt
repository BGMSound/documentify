package io.github.bgmsound.documentify.openapi.model

import io.github.bgmsound.documentify.openapi.model.FragmentJson.FORMAT_VERSION
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.boolean
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

internal object FragmentJsonReader {
    fun read(root: JsonObject): OperationFragment {
        requireSupportedVersion(root.required("formatVersion").jsonPrimitive.int)
        return OperationFragment(
            source = readSource(root.requiredObject("source")),
            operation = readMetadata(root.requiredObject("operation")),
            request = readRequest(root.requiredObject("request")),
            responses = root.objects("responses").map(::readResponse)
        )
    }

    private fun requireSupportedVersion(formatVersion: Int) {
        require(formatVersion <= FORMAT_VERSION) {
            "OpenAPI fragment format version $formatVersion is newer than the supported version $FORMAT_VERSION. " +
                "Use the same version for the Documentify library and the Documentify Gradle plugin"
        }
    }

    private fun readSource(json: JsonObject): FragmentSource = FragmentSource(
        testClass = json.requiredString("testClass"),
        testMethod = json.requiredString("testMethod")
    )

    private fun readMetadata(json: JsonObject): OperationMetadata = OperationMetadata(
        name = json.requiredString("name"),
        method = json.requiredString("method"),
        path = json.requiredString("path"),
        summary = json.string("summary"),
        description = json.string("description"),
        tags = json.strings("tags")
    )

    private fun readRequest(json: JsonObject): RequestFragment = RequestFragment(
        auth = json.strings("auth"),
        parameters = json.objects("parameters").map(::readParameter),
        body = json["body"]?.jsonObject?.let(::readBody)
    )

    private fun readParameter(json: JsonObject): ParameterFragment = ParameterFragment(
        location = readLocation(json.requiredString("in")),
        name = json.requiredString("name"),
        required = json.required("required").jsonPrimitive.boolean,
        schema = readSchema(json.requiredObject("schema")),
        description = json.string("description"),
        example = json.string("example")
    )

    private fun readLocation(value: String): ParameterLocation {
        return requireNotNull(ParameterLocation.entries.find { it.value == value }) {
            "Unknown parameter location '$value' in OpenAPI fragment"
        }
    }

    private fun readResponse(json: JsonObject): ResponseFragment = ResponseFragment(
        status = json.required("status").jsonPrimitive.int,
        verified = json.required("verified").jsonPrimitive.boolean,
        headers = json.objects("headers").map(::readHeader),
        body = json["body"]?.jsonObject?.let(::readBody)
    )

    private fun readHeader(json: JsonObject): HeaderFragment = HeaderFragment(
        name = json.requiredString("name"),
        required = json.required("required").jsonPrimitive.boolean,
        schema = readSchema(json.requiredObject("schema")),
        description = json.string("description"),
        example = json.string("example")
    )

    private fun readBody(json: JsonObject): BodyFragment = BodyFragment(
        contentType = json.string("contentType"),
        schema = json["schema"]?.jsonObject?.let(::readSchema),
        example = json.string("example")
    )

    private fun readSchema(json: JsonObject): SchemaNode {
        val name = json.string("name")
        val description = json.string("description")
        val nullable = json["nullable"]?.jsonPrimitive?.boolean
        return when (val type = json.requiredString("type")) {
            SchemaTypeName.OBJECT -> ObjectSchema(
                properties = json.objects("properties").map(::readProperty),
                name = name,
                description = description,
                nullable = nullable
            )
            SchemaTypeName.ARRAY -> ArraySchema(
                items = readSchema(json.requiredObject("items")),
                name = name,
                description = description,
                nullable = nullable
            )
            else -> ValueSchema(
                type = readValueType(type),
                format = json.string("format"),
                enumValues = json.strings("enum"),
                name = name,
                description = description,
                nullable = nullable
            )
        }
    }

    private fun readValueType(value: String): ValueType {
        return requireNotNull(ValueType.entries.find { it.value == value }) {
            "Unknown schema type '$value' in OpenAPI fragment"
        }
    }

    private fun readProperty(json: JsonObject): SchemaProperty = SchemaProperty(
        name = json.requiredString("name"),
        schema = readSchema(json.requiredObject("schema")),
        optional = json["optional"]?.jsonPrimitive?.boolean ?: false
    )

    private fun JsonObject.required(key: String): JsonElement {
        return requireNotNull(get(key)) { "OpenAPI fragment is missing the required key '$key'" }
    }

    private fun JsonObject.requiredObject(key: String): JsonObject = required(key).jsonObject

    private fun JsonObject.requiredString(key: String): String = required(key).jsonPrimitive.content

    private fun JsonObject.string(key: String): String? = get(key)?.jsonPrimitive?.content

    private fun JsonObject.strings(key: String): List<String> {
        return get(key)?.jsonArray?.map { it.jsonPrimitive.content }.orEmpty()
    }

    private fun JsonObject.objects(key: String): List<JsonObject> {
        return get(key)?.jsonArray?.map { it.jsonObject }.orEmpty()
    }
}
