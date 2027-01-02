package io.github.bgmsound.documentify.openapi.model

enum class ValueType(val value: String) {
    STRING("string"),
    NUMBER("number"),
    BOOLEAN("boolean"),
    NULL("null"),
    ANY("any")
}
