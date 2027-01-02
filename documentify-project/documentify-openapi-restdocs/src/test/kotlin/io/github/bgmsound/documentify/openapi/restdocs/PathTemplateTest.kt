package io.github.bgmsound.documentify.openapi.restdocs

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource

class PathTemplateTest {

    @ParameterizedTest
    @CsvSource(
        delimiter = '|',
        value = [
            "/users/{id}|/users/{id}",
            "/users/{id}?name={documentifyQuery0}|/users/{id}",
            "/users/{id:[0-9]{3}}/posts|/users/{id}/posts",
            "/users/{id:a?b}/posts?x=1|/users/{id}/posts",
            "/users/{id:a:b}|/users/{id}",
            "/users:batch/{id}|/users:batch/{id}",
            "http://localhost:8080/users/{id}|/users/{id}",
            "http://localhost:8080|/",
            "users/{id}|/users/{id}"
        ]
    )
    fun `template is reduced to its path`(template: String, expected: String) {
        assertThat(PathTemplate.normalize(template)).isEqualTo(expected)
    }
}
