package io.github.bgmsound.documentify.sample.mvc.documentation

import io.github.bgmsound.documentify.core.specification.schema.Method
import io.github.bgmsound.documentify.mvc.Documentify
import io.github.bgmsound.documentify.sample.mvc.controller.SampleController
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.http.HttpStatus
import org.springframework.restdocs.RestDocumentationContextProvider

class SampleDocs : Documentify by Documentify.new() {
    private val api = SampleController()

    @BeforeEach
    fun setUp(provider: RestDocumentationContextProvider) {
        standalone(provider) {
            controller(api)
        }
    }

    @Test
    fun sampleGetApi() {
        documentation("Sample Get API") {
            information {
                description("this is Sample API description")
                tag("flat")
            }
            requestLine(Method.GET, "/sample/{integerField}") {
                pathVariable("integerField", "integerField", "1")
                queryParameter("stringField", "stringField", "string")
            }
            responseBody {
                field("integerField", "integerField", 1)
                field("stringField", "stringField", "string")
            }
        }
    }

    @Test
    fun sampleGetApiWithReservedCharacters() {
        documentation("Sample Get API With Reserved Characters") {
            information {
                description("this is Sample API description")
                tag("flat")
            }
            requestLine(Method.GET, "/sample/{integerField}") {
                pathVariable("integerField", "integerField", "1")
                queryParameter("stringField", "stringField", "a=b&c+d")
            }
            responseBody {
                field("integerField", "integerField", 1)
                field("stringField", "stringField", "a=b&c+d")
            }
        }
    }

    @Test
    fun samplePostApi() {
        documentation("Sample Post API") {
            information {
                summary("Custom Sample Post API")
                description("this is Sample API description")
                tag("flat")
            }
            requestLine(Method.POST, "/sample")
            requestBody("Sample Post Request") {
                field("integerField", "integerField", 1)
                field("stringField", "stringField", "string")
            }
            responseStatus(HttpStatus.OK)
            responseBody {
                field("integerField", "integerField", 1)
                field("stringField", "stringField", "string")
            }
        }
    }

    @Test
    fun samplePatchApi() {
        documentation("Sample Patch API") {
            information {
                summary("Custom Sample Patch API")
                tag("flat")
            }
            request {
                line(Method.PATCH, "/sample")
                body("Sample Patch Request") {
                    field("integerField", "integerField", 1)
                    field("stringField", "stringField", "string")
                }
            }
            response {
                status(HttpStatus.OK)
                body("Sample Patch Response") {
                    field("integerField", "integerField", 1)
                    field("stringField", "stringField", "string")
                }
            }
        }
    }

    @Test
    fun sampleDeleteApi() {
        documentation("Sample Delete API") {
            information {
                tag("flat")
            }
            requestLine(Method.DELETE, "/sample/{id}") {
                pathVariable("id", "id", "id")
            }
        }
    }
}