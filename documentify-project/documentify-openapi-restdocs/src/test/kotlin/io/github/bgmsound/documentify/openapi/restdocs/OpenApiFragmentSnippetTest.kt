package io.github.bgmsound.documentify.openapi.restdocs

import io.github.bgmsound.documentify.openapi.model.BodyFragment
import io.github.bgmsound.documentify.openapi.model.FragmentJson
import io.github.bgmsound.documentify.openapi.model.FragmentSource
import io.github.bgmsound.documentify.openapi.model.HeaderFragment
import io.github.bgmsound.documentify.openapi.model.OperationFragment
import io.github.bgmsound.documentify.openapi.model.ParameterFragment
import io.github.bgmsound.documentify.openapi.model.ParameterLocation
import io.github.bgmsound.documentify.openapi.model.ResponseFragment
import io.github.bgmsound.documentify.openapi.model.ValueSchema
import io.github.bgmsound.documentify.openapi.model.ValueType
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.junit.jupiter.api.io.TempDir
import org.springframework.boot.test.system.CapturedOutput
import org.springframework.boot.test.system.OutputCaptureExtension
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpMethod
import org.springframework.http.HttpStatus
import org.springframework.restdocs.RestDocumentationContext
import org.springframework.restdocs.generate.RestDocumentationGenerator
import org.springframework.restdocs.operation.Operation
import org.springframework.restdocs.operation.OperationRequestFactory
import org.springframework.restdocs.operation.OperationResponseFactory
import java.io.File
import java.net.URI

class OpenApiFragmentSnippetTest {

    @TempDir
    lateinit var outputDirectory: File

    private val string = ValueSchema(ValueType.STRING)

    private fun document(
        input: OperationInput = OperationInput(),
        name: String = "get-user",
        urlTemplate: String? = "/users/{id}",
        testMethod: String = "getUser",
        requestHeaders: Map<String, String> = emptyMap(),
        requestBody: String = "",
        responseHeaders: Map<String, String> = emptyMap(),
        responseBody: String = ""
    ) {
        val context = object : RestDocumentationContext {
            override fun getTestClass() = OpenApiFragmentSnippetTest::class.java
            override fun getTestMethodName() = testMethod
            override fun getStepCount() = 1
            override fun getOutputDirectory() = this@OpenApiFragmentSnippetTest.outputDirectory
        }
        val operation = object : Operation {
            override fun getAttributes(): Map<String, Any> = buildMap {
                put(RestDocumentationContext::class.java.name, context)
                urlTemplate?.let { put(RestDocumentationGenerator.ATTRIBUTE_NAME_URL_TEMPLATE, it) }
            }

            override fun getName() = name
            override fun getRequest() = OperationRequestFactory().create(
                URI("http://localhost/users/1"),
                HttpMethod.GET,
                requestBody.toByteArray(),
                requestHeaders.toHttpHeaders(),
                emptyList()
            )

            override fun getResponse() = OperationResponseFactory().create(
                HttpStatus.OK,
                responseHeaders.toHttpHeaders(),
                responseBody.toByteArray()
            )
        }
        OpenApiFragmentSnippet(input).document(operation)
    }

    private fun Map<String, String>.toHttpHeaders() = HttpHeaders().also { forEach(it::add) }

    private fun fragmentFile(name: String = "get-user") = outputDirectory.resolve("$name/openapi-fragment.json")

    private fun fragment(name: String = "get-user"): OperationFragment = FragmentJson.read(fragmentFile(name).readText())

    private fun header(name: String, example: String) =
        ParameterFragment(ParameterLocation.HEADER, name, true, string, "description", example)

    @Test
    fun `operation is described by the exchange and the input`() {
        document(OperationInput(summary = "", description = "d", tags = listOf("user")))

        val fragment = fragment()
        assertThat(fragment.source).isEqualTo(FragmentSource(javaClass.name, "getUser"))
        assertThat(fragment.operation.method).isEqualTo("GET")
        assertThat(fragment.operation.path).isEqualTo("/users/{id}")
        assertThat(fragment.operation.summary).isNull()
        assertThat(fragment.operation.description).isEqualTo("d")
        assertThat(fragment.operation.tags).containsExactly("user")
        assertThat(fragment.request.body).isNull()
        assertThat(fragment.responses).containsExactly(ResponseFragment(200, verified = true))
    }

    @Test
    fun `placeholders in the operation name are resolved`() {
        document(name = "users/{method-name}")

        assertThat(fragment("users/get-user").operation.name).isEqualTo("users/get-user")
    }

    @Test
    fun `missing url template is rejected`() {
        assertThatThrownBy { document(urlTemplate = null) }
            .isInstanceOf(IllegalStateException::class.java)
            .hasMessageContaining("has no URL template")
    }

    @Test
    fun `body is recorded without content type parameters`() {
        document(
            requestHeaders = mapOf("Content-Type" to "application/json"),
            requestBody = "{\"name\":\"a\"}",
            responseHeaders = mapOf("Content-Type" to "application/problem+json;charset=UTF-8"),
            responseBody = "{\"title\":\"한글\"}"
        )

        assertThat(fragment().request.body).isEqualTo(BodyFragment("application/json", example = "{\"name\":\"a\"}"))
        assertThat(fragment().responses.single().body)
            .isEqualTo(BodyFragment("application/problem+json", example = "{\"title\":\"한글\"}"))
    }

    @Test
    fun `binary body has no example`() {
        document(responseHeaders = mapOf("Content-Type" to "image/png"), responseBody = "binary")

        assertThat(fragment().responses.single().body).isEqualTo(BodyFragment("image/png"))
    }

    @Test
    fun `header examples come from the exchange`() {
        val input = OperationInput(
            parameters = listOf(header("X-Request-Id", "declared")),
            responseHeaders = listOf(HeaderFragment("X-Trace", true, string, "trace", "declared"))
        )
        document(
            input,
            requestHeaders = mapOf("X-Request-Id" to "actual"),
            responseHeaders = mapOf("X-Trace" to "actual")
        )

        assertThat(fragment().request.parameters.single().example).isEqualTo("actual")
        assertThat(fragment().responses.single().headers.single().example).isEqualTo("actual")
    }

    @Test
    fun `bearer token becomes an auth scheme and is never written`() {
        document(
            OperationInput(parameters = listOf(header("authorization", "Bearer secret"))),
            requestHeaders = mapOf("Authorization" to "Bearer secret")
        )

        assertThat(fragment().request.auth).containsExactly("bearer")
        assertThat(fragment().request.parameters).isEmpty()
        assertThat(fragmentFile().readText()).doesNotContain("secret")
    }

    @Test
    fun `masked authorization keeps the declared scheme`() {
        document(
            OperationInput(parameters = listOf(header("Authorization", "Basic secret"))),
            requestHeaders = mapOf("Authorization" to "***")
        )

        assertThat(fragment().request.auth).containsExactly("basic")
        assertThat(fragmentFile().readText()).doesNotContain("secret")
    }

    @Test
    fun `credentials without a known scheme stay a parameter without an example`() {
        val input = OperationInput(
            parameters = listOf(header("Authorization", "secret"), header("X-Auth", "Bearer secret"))
        )
        document(input, requestHeaders = mapOf("Authorization" to "secret", "X-Auth" to "Bearer secret"))

        assertThat(fragment().request.auth).isEmpty()
        assertThat(fragment().request.parameters.map { it.name }).containsExactly("Authorization", "X-Auth")
        assertThat(fragmentFile().readText()).doesNotContain("secret")
    }

    @Test
    fun `declared responses follow the verified response`() {
        val declared = ResponseFragment(404, verified = false)
        document(OperationInput(declaredResponses = listOf(declared)))

        assertThat(fragment().responses).containsExactly(ResponseFragment(200, verified = true), declared)
    }

    @Test
    fun `same input writes identical files`() {
        document(responseBody = "a")
        val first = fragmentFile().readText()
        document(responseBody = "a")

        assertThat(fragmentFile().readText()).isEqualTo(first)
    }

    @Test
    @ExtendWith(OutputCaptureExtension::class)
    fun `overwriting the fragment of another test is warned`(output: CapturedOutput) {
        document()
        document()
        assertThat(output.all).doesNotContain("is overwritten by")

        document(testMethod = "otherTest")
        assertThat(output.all).contains("is overwritten by").contains("otherTest")
    }
}
