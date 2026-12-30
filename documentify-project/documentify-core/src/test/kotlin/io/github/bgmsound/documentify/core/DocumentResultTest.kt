package io.github.bgmsound.documentify.core

import io.github.bgmsound.documentify.core.emitter.AbstractDocumentResult
import io.github.bgmsound.documentify.core.specification.schema.response.ResponseSpec
import org.assertj.core.api.Assertions.assertThat
import org.hamcrest.Matcher
import org.junit.jupiter.api.Test
import java.math.BigDecimal

class DocumentResultTest {

    private class CapturingDocumentResult : AbstractDocumentResult() {
        val captured = mutableListOf<Pair<String, Matcher<*>>>()
        override fun expect(jsonPath: String, matcher: Matcher<*>) {
            captured += jsonPath to matcher
        }
    }

    private fun expectationsFor(spec: ResponseSpec.() -> Unit): List<Pair<String, Matcher<*>>> {
        val response = ResponseSpec().apply(spec)
        val result = CapturingDocumentResult()
        result.validateWith(response)
        return result.captured
    }

    private fun matcherFor(spec: ResponseSpec.() -> Unit): Matcher<*> = expectationsFor(spec).single().second

    @Test
    fun `numeric matcher treats integer long and big decimal as equal`() {
        val matcher = matcherFor { body { field("amount", "amount", 1L) } }

        assertThat(matcher.matches(1)).isTrue()
        assertThat(matcher.matches(1L)).isTrue()
        assertThat(matcher.matches(BigDecimal.ONE)).isTrue()
        assertThat(matcher.matches(1.0)).isTrue()
        assertThat(matcher.matches(2)).isFalse()
    }

    @Test
    fun `non numeric value uses strict equality`() {
        val matcher = matcherFor { body { field("name", "name", "John") } }

        assertThat(matcher.matches("John")).isTrue()
        assertThat(matcher.matches("Jane")).isFalse()
    }

    @Test
    fun `field inside an array matches when any element has the value`() {
        val (jsonPath, matcher) = expectationsFor {
            body {
                arrayField("items", "items") {
                    field("id", "id", 7L)
                }
            }
        }.single()

        assertThat(jsonPath).isEqualTo("$.items[*].id")
        assertThat(matcher.matches(listOf(3, 7))).isTrue()
        assertThat(matcher.matches(listOf(3))).isFalse()
        assertThat(matcher.matches(emptyList<Int>())).isFalse()
    }

    @Test
    fun `flat and nested array notation produce the same json path`() {
        val nested = expectationsFor { body { arrayField("items", "items") { field("id", "id", 7) } } }
        val flat = expectationsFor { body { field("items[].id", "id", 7) } }

        assertThat(flat.map { it.first }).isEqualTo(nested.map { it.first })
    }

    @Test
    fun `list sample matches the whole array regardless of order`() {
        val (jsonPath, matcher) = expectationsFor {
            body { field("tags", "tags", listOf("NEW", "VIP")) }
        }.single()

        assertThat(jsonPath).isEqualTo("$.tags")
        assertThat(matcher.matches(listOf("NEW", "VIP"))).isTrue()
        assertThat(matcher.matches(listOf("VIP", "NEW"))).isTrue()
        assertThat(matcher.matches(listOf("NEW"))).isFalse()
        assertThat(matcher.matches(listOf("NEW", "VIP", "HOT"))).isFalse()
    }

    @Test
    fun `list sample compares numeric elements by value`() {
        val matcher = matcherFor { body { field("ids", "ids", listOf(1L, 2L)) } }

        assertThat(matcher.matches(listOf(2, 1))).isTrue()
        assertThat(matcher.matches(listOf(1, 3))).isFalse()
    }

    @Test
    fun `scalar sample declared on array elements matches when any element has the value`() {
        val (jsonPath, matcher) = expectationsFor { body { field("tags[]", "tag", "NEW") } }.single()

        assertThat(jsonPath).isEqualTo("$.tags[*]")
        assertThat(matcher.matches(listOf("VIP", "NEW"))).isTrue()
        assertThat(matcher.matches(listOf("VIP"))).isFalse()
    }

    @Test
    fun `children are not expected when the parent has a sample`() {
        val (jsonPath, matcher) = expectationsFor {
            body {
                field("user", "user", mapOf("name" to "John")) {
                    field("name", "name", "Jane")
                }
            }
        }.single()

        assertThat(jsonPath).isEqualTo("$.user")
        assertThat(matcher.matches(mapOf("name" to "John"))).isTrue()
        assertThat(matcher.matches(mapOf("name" to "Jane"))).isFalse()
    }
}
