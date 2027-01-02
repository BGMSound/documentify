package io.github.bgmsound.documentify.openapi.model

enum class ParameterLocation(val value: String) {
    PATH("path"),
    QUERY("query"),
    HEADER("header"),
    COOKIE("cookie")
}
