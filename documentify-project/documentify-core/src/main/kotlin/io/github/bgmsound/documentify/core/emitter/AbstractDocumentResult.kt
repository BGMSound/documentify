package io.github.bgmsound.documentify.core.emitter

import io.github.bgmsound.documentify.core.specification.element.field.Field
import io.github.bgmsound.documentify.core.specification.schema.response.ResponseSpec
import org.hamcrest.Matcher
import org.hamcrest.Matchers

abstract class AbstractDocumentResult : DocumentResult {
    abstract fun expect(jsonPath: String, matcher: Matcher<*>)

    override fun validateWith(responseSpec: ResponseSpec) {
        responseSpec.fields.forEach { expectField(it) }
    }

    private fun expectField(field: Field) {
        when {
            field.isIgnored() -> return
            field.hasSample() -> expect(field.jsonPath(), field.sampleMatcher())
            else -> field.childFields().forEach { expectField(it) }
        }
    }

    private fun Field.jsonPath(): String = "$.$path".replace("[]", "[*]")

    private fun Field.sampleMatcher(): Matcher<*> = when {
        isArray() -> Matchers.containsInAnyOrder(sampleElements().map { equalityMatcher(it) })
        "[*]" in jsonPath() -> Matchers.hasItem(equalityMatcher(sample))
        else -> equalityMatcher(sample)
    }

    private fun Field.sampleElements(): List<*> {
        return sample as? List<*> ?: throw IllegalArgumentException("sample value type must be List")
    }

    private fun equalityMatcher(expected: Any?): Matcher<Any?> {
        return if (expected is Number) NumericEqualityMatcher(expected) else Matchers.equalTo(expected)
    }
}
