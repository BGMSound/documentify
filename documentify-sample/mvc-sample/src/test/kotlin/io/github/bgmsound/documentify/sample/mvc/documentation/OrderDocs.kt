package io.github.bgmsound.documentify.sample.mvc.documentation

import io.github.bgmsound.documentify.core.specification.element.field.DATETIME
import io.github.bgmsound.documentify.core.specification.element.field.ENUM
import io.github.bgmsound.documentify.core.specification.element.field.STRING
import io.github.bgmsound.documentify.core.specification.schema.Method
import io.github.bgmsound.documentify.mvc.Documentify
import io.github.bgmsound.documentify.sample.mvc.controller.OrderController
import io.github.bgmsound.documentify.sample.mvc.dto.OrderStatus
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Import
import org.springframework.http.HttpStatus
import org.springframework.restdocs.RestDocumentationContextProvider
import org.springframework.test.context.junit.jupiter.web.SpringJUnitWebConfig
import org.springframework.test.web.servlet.setup.MockMvcBuilders
import org.springframework.web.context.WebApplicationContext
import org.springframework.web.servlet.config.annotation.EnableWebMvc
import java.time.LocalDate
import java.time.LocalDateTime

@SpringJUnitWebConfig
class OrderDocs : Documentify by Documentify.new() {

    @Configuration
    @EnableWebMvc
    @Import(OrderController::class)
    class Config

    @BeforeEach
    fun setUp(provider: RestDocumentationContextProvider, context: WebApplicationContext) {
        mockMvc(provider, MockMvcBuilders.webAppContextSetup(context).build())
    }

    @Test
    fun getOrder() {
        documentation("get-order") {
            information {
                summary("Get an order")
                tag("order")
            }
            requestLine(Method.GET, "/orders/{id}") {
                pathVariable("id", "order id", "1")
            }
            requestHeaders {
                bearer("access token", "sample-token")
                optionalHeader("X-Request-Id", "request id", "request-1")
            }
            responseHeaders {
                header("X-Trace-Id", "trace id", "request-1")
            }
            responseBody("Order") {
                field("id", "order id", 1)
                field("status", "order status", "PAID") type ENUM(OrderStatus::class)
                field("orderedOn", "order date", LocalDate.of(2027, 1, 2))
                field("orderedAt", "order time") type DATETIME
                field("labels", "labels", listOf("gift", "fragile"))
                optionalField("memo", "memo") type STRING
                ignoreField("internalCode", "internal code", "internal")
            }
            alternativeResponse {
                status(404)
                headers { header("X-Trace-Id", "trace id", "request-1") }
                body("Error") {
                    field("code", "error code", "ORDER_NOT_FOUND")
                }
            }
            alternativeResponse { status(401) }
        }
    }

    @Test
    fun createOrder() {
        documentation("create-order") {
            information {
                summary("Create an order")
                tag("order")
            }
            requestLine(Method.POST, "/orders")
            requestBody("CreateOrder") {
                field("status", "order status", OrderStatus.PENDING)
                optionalField("memo", "memo", "leave at the door")
            }
            responseStatus(HttpStatus.CREATED)
            responseBody("Order") {
                field("id", "order id", 1)
                field("status", "order status", "PENDING") type ENUM(OrderStatus::class)
                field("orderedOn", "order date", LocalDate.of(2027, 1, 2))
                field("orderedAt", "order time", LocalDateTime.of(2027, 1, 2, 10, 30))
                field("labels", "labels", listOf("gift", "fragile"))
                optionalField("memo", "memo", "leave at the door")
                ignoreField("internalCode", "internal code", "internal")
            }
        }
    }
}
