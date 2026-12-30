package io.github.bgmsound.documentify.core

import io.github.bgmsound.documentify.core.emitter.EmitterFactory
import io.github.bgmsound.documentify.core.environment.WebTestClientContextEnvironment.Companion.webTestClientEnvironment
import io.github.bgmsound.documentify.core.specification.schema.Method
import io.github.bgmsound.documentify.core.specification.schema.document.DocumentSpec
import io.github.bgmsound.documentify.core.specification.schema.response.ResponseSpec
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import org.springframework.restdocs.ManualRestDocumentation
import org.springframework.test.web.reactive.server.WebTestClient
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController
import tools.jackson.databind.JsonNode
import tools.jackson.databind.json.JsonMapper
import java.nio.file.Path
import kotlin.io.path.readText

class AlternativeResponseDocumentTest {

    @TempDir
    lateinit var outputDirectory: Path

    @RestController
    private class SampleController {
        @GetMapping("/sample")
        fun get(): Map<String, Any> = mapOf("id" to 1)
    }

    private fun document(alternativeResponse: ResponseSpec.() -> Unit) {
        val provider = ManualRestDocumentation(outputDirectory.toString())
        provider.beforeTest(javaClass, "alternativeResponse")
        val environment = webTestClientEnvironment(
            provider,
            WebTestClient.bindToController(SampleController()).build()
        )
        val spec = DocumentSpec("sample").apply {
            requestLine(Method.GET, "/sample")
            responseBody { field("id", "id", 1) }
            alternativeResponse(alternativeResponse)
        }
        EmitterFactory.of(provider, spec, environment, PrintOption.OFF).emit()
        provider.afterTest()
    }

    private fun recordedResponse(): String = outputDirectory.resolve("sample-case-1/http-response.adoc").readText()

    private fun recordedResource(): JsonNode {
        val resource = outputDirectory.resolve("sample-case-1/resource.json").readText()
        return JsonMapper.builder().build().readTree(resource).get("response")
    }

    @Test
    fun `declared headers are recorded with their samples`() {
        document {
            status(429)
            headers { header("Retry-After", "seconds to wait", "30") }
            body { field("code", "code", "TOO_MANY_REQUESTS") }
        }

        assertThat(recordedResponse()).contains("Retry-After: 30")
        assertThat(recordedResource().get("headers").get(0).get("name").stringValue()).isEqualTo("Retry-After")
    }

    @Test
    fun `declared content type replaces the default`() {
        document {
            status(400)
            headers { header("Content-Type", "content type", "application/problem+json") }
            body { field("title", "title", "Bad Request") }
        }

        assertThat(recordedResponse())
            .contains("Content-Type: application/problem+json")
            .contains("\"title\" : \"Bad Request\"")
        assertThat(recordedResource().get("contentType").stringValue()).isEqualTo("application/problem+json")
    }

    @Test
    fun `response without fields is recorded without a body`() {
        document { status(404) }

        assertThat(recordedResponse())
            .contains("404 Not Found")
            .doesNotContain("{")
            .doesNotContain("Content-Type")
    }

    @Test
    fun `response with fields keeps the default content type`() {
        document {
            status(400)
            body { field("code", "code", 1) }
        }

        assertThat(recordedResponse())
            .contains("Content-Type: application/json")
            .contains("\"code\" : 1")
    }
}
