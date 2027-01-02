package io.github.bgmsound.documentify.sample.mvc.dto.response

import io.github.bgmsound.documentify.sample.mvc.dto.OrderStatus
import java.time.LocalDate
import java.time.LocalDateTime

data class OrderResponse(
    val id: Long,
    val status: OrderStatus,
    val orderedOn: LocalDate,
    val orderedAt: LocalDateTime,
    val labels: List<String>,
    val memo: String?,
    val internalCode: String
)
