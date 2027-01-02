package io.github.bgmsound.documentify.sample.mvc.dto.request

import io.github.bgmsound.documentify.sample.mvc.dto.OrderStatus

data class CreateOrderRequest(
    val status: OrderStatus,
    val memo: String?
)
