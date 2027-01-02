package io.github.bgmsound.documentify.core.emitter

import org.springframework.test.web.reactive.server.WebTestClient
import org.springframework.web.reactive.function.client.ClientRequest
import org.springframework.web.reactive.function.client.ClientResponse
import org.springframework.web.reactive.function.client.ExchangeFilterFunction
import org.springframework.web.reactive.function.client.ExchangeFunction
import org.springframework.web.util.UriComponentsBuilder
import reactor.core.publisher.Mono

internal object DefaultHostFilter : ExchangeFilterFunction {
    override fun filter(request: ClientRequest, next: ExchangeFunction): Mono<ClientResponse> {
        if (!request.url().host.isNullOrEmpty()) {
            return next.exchange(request)
        }
        val url = UriComponentsBuilder.fromUri(request.url())
            .scheme("http")
            .host("localhost")
            .port(8080)
            .build(true)
            .toUri()
        return next.exchange(ClientRequest.from(request).url(url).build())
    }

    fun applyTo(webTestClient: WebTestClient): WebTestClient {
        return webTestClient.mutate().filters { it.add(0, this) }.build()
    }
}
