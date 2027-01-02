package io.github.bgmsound.documentify.sample.reactive.controller

import io.github.bgmsound.documentify.sample.reactive.dto.OrderStatus
import io.github.bgmsound.documentify.sample.reactive.dto.request.CreateOrderRequest
import io.github.bgmsound.documentify.sample.reactive.dto.response.OrderResponse
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.time.LocalDate
import java.time.LocalDateTime

@RestController
@RequestMapping("/orders")
class OrderController {
    @GetMapping("/{id}")
    fun getOrder(
        @PathVariable("id") id: Long,
        @RequestHeader("Authorization") authorization: String,
        @RequestHeader("X-Request-Id", required = false) requestId: String?
    ): ResponseEntity<OrderResponse> {
        return ResponseEntity.ok()
            .header("X-Trace-Id", requestId ?: "generated")
            .body(order(id, OrderStatus.PAID, null))
    }

    @PostMapping
    fun createOrder(@RequestBody request: CreateOrderRequest): ResponseEntity<OrderResponse> {
        return ResponseEntity.status(HttpStatus.CREATED).body(order(1, request.status, request.memo))
    }

    private fun order(id: Long, status: OrderStatus, memo: String?) = OrderResponse(
        id = id,
        status = status,
        orderedOn = LocalDate.of(2027, 1, 2),
        orderedAt = LocalDateTime.of(2027, 1, 2, 10, 30),
        labels = listOf("gift", "fragile"),
        memo = memo,
        internalCode = "internal"
    )
}
