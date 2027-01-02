package io.github.bgmsound.documentify.openapi.model

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonObject

object FragmentJson {
    const val FILE_NAME = "openapi-fragment.json"
    const val FORMAT_VERSION = 1

    private val json = Json { prettyPrint = true }

    fun write(fragment: OperationFragment): String {
        return json.encodeToString(JsonObject.serializer(), FragmentJsonWriter.write(fragment))
    }

    fun read(text: String): OperationFragment {
        return FragmentJsonReader.read(json.parseToJsonElement(text).jsonObject)
    }
}
