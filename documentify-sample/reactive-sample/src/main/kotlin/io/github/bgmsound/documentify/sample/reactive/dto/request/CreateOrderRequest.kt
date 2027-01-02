package io.github.bgmsound.documentify.sample.reactive.dto.request

import io.github.bgmsound.documentify.sample.reactive.dto.OrderStatus

data class CreateOrderRequest(
    val status: OrderStatus,
    val memo: String?
)
