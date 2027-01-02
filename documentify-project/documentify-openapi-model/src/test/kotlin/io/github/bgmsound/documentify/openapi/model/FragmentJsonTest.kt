package io.github.bgmsound.documentify.openapi.model

import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Test

class FragmentJsonTest {
    private val string = ValueSchema(ValueType.STRING)

    private val minimal = OperationFragment(
        source = FragmentSource("UserDocs", "getUser"),
        operation = OperationMetadata("get-user", "GET", "/users/{id}"),
        request = RequestFragment(),
        responses = listOf(ResponseFragment(status = 204, verified = true))
    )

    @Test
    fun `every property survives a round trip`() {
        val schema = ObjectSchema(
            name = "User",
            properties = listOf(
                SchemaProperty("role", ValueSchema(ValueType.STRING, enumValues = listOf("ADMIN", "USER"))),
                SchemaProperty("birth", ValueSchema(ValueType.STRING, format = "date", nullable = true), optional = true),
                SchemaProperty("tags", ArraySchema(string, description = "tags")),
                SchemaProperty("extra", ValueSchema(ValueType.ANY))
            )
        )
        val fragment = minimal.copy(
            operation = minimal.operation.copy(summary = "s", description = "d", tags = listOf("user")),
            request = RequestFragment(
                auth = listOf("bearer"),
                parameters = ParameterLocation.entries.map { ParameterFragment(it, "p", true, string, "d", "1") },
                body = BodyFragment("application/json", schema, "{}")
            ),
            responses = listOf(
                ResponseFragment(
                    status = 200,
                    verified = true,
                    headers = listOf(HeaderFragment("X-Trace", false, string, "d", "abc")),
                    body = BodyFragment("application/json", schema, "{\"role\":\"ADMIN\"}")
                ),
                ResponseFragment(status = 404, verified = false)
            )
        )

        assertThat(FragmentJson.read(FragmentJson.write(fragment))).isEqualTo(fragment)
    }

    @Test
    fun `absent values are omitted and key order is fixed`() {
        assertThat(FragmentJson.write(minimal)).isEqualTo(
            """
            {
                "formatVersion": 1,
                "source": {
                    "testClass": "UserDocs",
                    "testMethod": "getUser"
                },
                "operation": {
                    "name": "get-user",
                    "method": "GET",
                    "path": "/users/{id}"
                },
                "request": {},
                "responses": [
                    {
                        "status": 204,
                        "verified": true
                    }
                ]
            }
            """.trimIndent()
        )
    }

    @Test
    fun `unknown keys are ignored`() {
        val text = FragmentJson.write(minimal).replaceFirst("{", "{ \"future\": [1],")

        assertThat(FragmentJson.read(text)).isEqualTo(minimal)
    }

    @Test
    fun `newer format version is rejected`() {
        val text = FragmentJson.write(minimal).replace("\"formatVersion\": 1", "\"formatVersion\": 2")

        assertThatThrownBy { FragmentJson.read(text) }
            .isInstanceOf(IllegalArgumentException::class.java)
            .hasMessageContaining("format version 2")
            .hasMessageContaining("same version")
    }

    @Test
    fun `missing required key is named in the error`() {
        val text = FragmentJson.write(minimal).replace("\"path\"", "\"other\"")

        assertThatThrownBy { FragmentJson.read(text) }.hasMessageContaining("'path'")
    }
}
