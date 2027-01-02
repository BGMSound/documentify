package io.github.bgmsound.documentify.core

import io.github.bgmsound.documentify.core.emitter.EmitterFactory
import io.github.bgmsound.documentify.core.environment.WebTestClientContextEnvironment.Companion.webTestClientEnvironment
import io.github.bgmsound.documentify.core.specification.schema.Method
import io.github.bgmsound.documentify.core.specification.schema.document.DocumentSpec
import io.github.bgmsound.documentify.openapi.model.BodyFragment
import io.github.bgmsound.documentify.openapi.model.FragmentJson
import io.github.bgmsound.documentify.openapi.model.OperationFragment
import io.github.bgmsound.documentify.openapi.model.ParameterLocation
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.tuple
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import org.springframework.restdocs.ManualRestDocumentation
import org.springframework.test.web.reactive.server.WebTestClient
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController
import java.nio.file.Path
import java.time.LocalDate
import kotlin.io.path.exists
import kotlin.io.path.readText

class OpenApiFragmentDocumentTest {

    @TempDir
    lateinit var outputDirectory: Path

    @RestController
    private class SampleController {
        @GetMapping("/samples/{id}")
        fun get(): Map<String, Any> = mapOf("id" to 1)
    }

    private fun document(specCustomizer: DocumentSpec.() -> Unit): OperationFragment {
        val provider = ManualRestDocumentation(outputDirectory.toString())
        provider.beforeTest(javaClass, "fragment")
        val environment = webTestClientEnvironment(
            provider,
            WebTestClient.bindToController(SampleController()).build()
        )
        val spec = DocumentSpec("sample").apply {
            requestLine(Method.GET, "/samples/{id}") {
                pathVariable("id", "sample id", "1")
                optionalQueryParameter("q", "query", "a b&c")
            }
            responseBody { field("id", "id", 1) }
            specCustomizer()
        }
        EmitterFactory.of(provider, spec, environment, PrintOption.OFF).emit()
        provider.afterTest()
        return FragmentJson.read(outputDirectory.resolve("sample/openapi-fragment.json").readText())
    }

    @Test
    fun `information and parameters are recorded`() {
        val fragment = document {
            information {
                summary("summary")
                description("description")
                tags("a", "b")
            }
            requestHeaders { bearer("token", "secret") }
        }

        assertThat(fragment.operation.summary).isEqualTo("summary")
        assertThat(fragment.operation.description).isEqualTo("description")
        assertThat(fragment.operation.tags).containsExactly("a", "b")
        assertThat(fragment.operation.path).isEqualTo("/samples/{id}")
        assertThat(fragment.request.auth).containsExactly("bearer")
        assertThat(fragment.request.parameters)
            .extracting({ it.location }, { it.name }, { it.required }, { it.example })
            .containsExactly(
                tuple(ParameterLocation.PATH, "id", true, "1"),
                tuple(ParameterLocation.QUERY, "q", false, "a b&c")
            )
    }

    @Test
    fun `alternative responses are recorded from their declaration`() {
        val fragment = document {
            alternativeResponse {
                status(400)
                headers { header("Content-Type", "type", "application/problem+json;charset=UTF-8") }
                body { field("on", "on", LocalDate.of(2027, 1, 2)) }
            }
            alternativeResponse { status(404) }
        }

        assertThat(fragment.responses)
            .extracting({ it.status }, { it.verified }, { it.body?.contentType })
            .containsExactly(
                tuple(200, true, "application/json"),
                tuple(400, false, "application/problem+json"),
                tuple(404, false, null)
            )
        assertThat(fragment.responses[1].body)
            .isEqualTo(BodyFragment("application/problem+json", example = "{\"on\":\"2027-01-02\"}"))
        assertThat(outputDirectory.resolve("sample-case-1/openapi-fragment.json").exists()).isFalse()
    }

    @Test
    fun `epages resource is still written next to the fragment`() {
        document {}

        assertThat(outputDirectory.resolve("sample/resource.json").exists()).isTrue()
    }
}
