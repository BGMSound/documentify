package io.github.bgmsound.documentify.core.emitter

import org.hamcrest.BaseMatcher
import org.hamcrest.Description
import java.math.BigDecimal

internal class NumericEqualityMatcher(
    private val expected: Number
) : BaseMatcher<Any?>() {
    private val expectedDecimal = BigDecimal(expected.toString())

    override fun matches(actual: Any?): Boolean {
        val actualDecimal = (actual as? Number)?.toString()?.toBigDecimalOrNull() ?: return false
        return actualDecimal.compareTo(expectedDecimal) == 0
    }

    override fun describeTo(description: Description) {
        description.appendText("a number numerically equal to ").appendValue(expected)
    }
}
