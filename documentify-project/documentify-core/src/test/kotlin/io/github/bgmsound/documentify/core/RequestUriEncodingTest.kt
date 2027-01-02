package io.github.bgmsound.documentify.core

import io.github.bgmsound.documentify.core.emitter.EmitterFactory
import io.github.bgmsound.documentify.core.environment.WebTestClientContextEnvironment.Companion.webTestClientEnvironment
import io.github.bgmsound.documentify.core.specification.schema.Method
import io.github.bgmsound.documentify.core.specification.schema.document.DocumentSpec
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import org.springframework.restdocs.ManualRestDocumentation
import org.springframework.test.web.reactive.server.WebTestClient
import org.springframework.test.web.reactive.server.WebTestClient.BodyContentSpec
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.nio.file.Path
import kotlin.io.path.readText

class RequestUriEncodingTest {

    @TempDir
    lateinit var outputDirectory: Path

    @RestController
    private class EchoController {
        @GetMapping("/echo/{id}")
        fun echo(@PathVariable("id") id: String, @RequestParam("q") q: String): Map<String, String> {
            return mapOf("id" to id, "q" to q)
        }
    }

    private fun document(value: String, baseUrl: String? = null): BodyContentSpec {
        val client = WebTestClient.bindToController(EchoController()).configureClient()
            .apply { baseUrl?.let { baseUrl(it) } }
            .build()
        val provider = ManualRestDocumentation(outputDirectory.toString())
        provider.beforeTest(javaClass, "encoding")
        val spec = DocumentSpec("echo").apply {
            requestLine(Method.GET, "/echo/{id}") {
                pathVariable("id", "id", value)
                queryParameter("q", "query", value)
            }
            responseBody {
                field("id", "id", value)
                field("q", "query", value)
            }
            alternativeResponse { status(404) }
        }
        val environment = webTestClientEnvironment(provider, client)
        val response = EmitterFactory.of(provider, spec, environment, PrintOption.OFF).emit()
        provider.afterTest()
        return response
    }

    private fun httpRequest(): String = outputDirectory.resolve("echo/http-request.adoc").readText()

    @ParameterizedTest
    @ValueSource(strings = ["a b&c", "a=b", "a+b", "100%", "%26", "a#b?c", "a/b", "한글"])
    fun `reserved characters reach the api unchanged`(value: String) {
        document(value)
            .jsonPath("$.id").isEqualTo(value)
            .jsonPath("$.q").isEqualTo(value)
    }

    @Test
    fun `default host is recorded`() {
        document("a&b")

        assertThat(httpRequest()).contains("GET /echo/a%26b?q=a%26b").contains("Host: localhost:8080")
    }

    @Test
    fun `configured base url is kept`() {
        document("a&b", baseUrl = "https://api.example.com")

        assertThat(httpRequest()).contains("q=a%26b").contains("Host: api.example.com")
    }
}
