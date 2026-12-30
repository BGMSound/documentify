package io.github.bgmsound.documentify.core

import io.github.bgmsound.documentify.core.emitter.NumericEqualityMatcher
import org.assertj.core.api.Assertions.assertThat
import org.hamcrest.StringDescription
import org.junit.jupiter.api.Test
import java.math.BigDecimal

class NumericEqualityMatcherTest {

    @Test
    fun `scale and number type do not affect equality`() {
        val matcher = NumericEqualityMatcher(BigDecimal("1.0"))

        assertThat(matcher.matches(1)).isTrue()
        assertThat(matcher.matches(1L)).isTrue()
        assertThat(matcher.matches(1.0)).isTrue()
        assertThat(matcher.matches(BigDecimal("1.00"))).isTrue()
        assertThat(matcher.matches(1.1)).isFalse()
    }

    @Test
    fun `non numeric and non finite values do not match`() {
        val matcher = NumericEqualityMatcher(1L)

        assertThat(matcher.matches(null)).isFalse()
        assertThat(matcher.matches("1")).isFalse()
        assertThat(matcher.matches(Double.NaN)).isFalse()
        assertThat(matcher.matches(Double.POSITIVE_INFINITY)).isFalse()
    }

    @Test
    fun `description shows the expected number`() {
        assertThat(StringDescription.toString(NumericEqualityMatcher(1L)))
            .isEqualTo("a number numerically equal to <1L>")
    }
}
