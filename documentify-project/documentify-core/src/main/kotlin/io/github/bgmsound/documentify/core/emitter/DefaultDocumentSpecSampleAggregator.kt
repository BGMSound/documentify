package io.github.bgmsound.documentify.core.emitter

import io.github.bgmsound.documentify.core.specification.element.SpecElement
import io.github.bgmsound.documentify.core.specification.element.field.Field

object DefaultDocumentSpecSampleAggregator : DocumentSpecSampleAggregator {
    override fun <T : SpecElement> aggregate(specElements: List<T>): Map<String, Any> {
        val fields = specElements.filterIsInstance<Field>()
        if (fields.size != specElements.size) {
            return specElements.associate { it.key to it.sample }
        }
        return aggregateFields(fields)
    }

    private fun aggregateFields(fields: List<Field>): Map<String, Any> {
        val assembled = assemble(collectEntries(fields))
        @Suppress("UNCHECKED_CAST")
        return assembled as? Map<String, Any> ?: mapOf("" to assembled)
    }

    private fun collectEntries(fields: List<Field>): List<Entry> {
        return fields.flatMap { field ->
            when {
                field.isIgnored() -> emptyList()
                field.hasSample() -> listOf(Entry(field.path, parsePath(field.path), field.sample))
                field.canHaveChild() -> collectEntries(field.childFields())
                else -> throw IllegalStateException(
                    "Field '${field.path}' must have a sample or child fields"
                )
            }
        }
    }

    private fun parsePath(path: String): List<PathSegment> {
        return SEGMENT.findAll(path).map { match ->
            val name = (match.groups["quoted"] ?: match.groups["plain"])!!.value
            PathSegment(name, parseArrayIndex(path, match.groups["brackets"]!!.value))
        }.toList()
    }

    private fun parseArrayIndex(path: String, brackets: String): Int? {
        if (brackets.isEmpty()) {
            return null
        }
        check("][" !in brackets) {
            "Field '$path' uses a multi-dimensional array path, which is not supported. " +
                "Give the array field a nested list sample and describe its elements with a child field '[]' instead"
        }
        return brackets.removeSurrounding("[", "]").ifEmpty { "0" }.toInt()
    }

    private fun assemble(entries: List<Entry>): Any {
        val values = entries.filter { it.segments.isEmpty() }
        return when {
            values.isEmpty() -> entries.groupBy { it.segments.first().name }.mapValues { assembleNode(it.value) }
            values.size == entries.size -> values.first().sample
            else -> throw conflict(entries, "a value and a parent of nested fields")
        }
    }

    private fun assembleNode(entries: List<Entry>): Any {
        return when (entries.count { it.segments.first().arrayIndex != null }) {
            0 -> assemble(entries.descend())
            entries.size -> assembleArray(entries)
            else -> throw conflict(entries, "an array and an object")
        }
    }

    private fun assembleArray(entries: List<Entry>): List<Any> {
        return entries
            .groupBy { it.segments.first().arrayIndex!! }
            .toSortedMap()
            .map { (_, elementEntries) -> assemble(elementEntries.descend()) }
    }

    private fun List<Entry>.descend(): List<Entry> = map { it.copy(segments = it.segments.drop(1)) }

    private fun conflict(entries: List<Entry>, kinds: String): IllegalStateException {
        val paths = entries.map { it.path }.distinct().joinToString { "'$it'" }
        return IllegalStateException("Conflicting field declarations $paths: declared as both $kinds")
    }

    private data class Entry(val path: String, val segments: List<PathSegment>, val sample: Any)
    private data class PathSegment(val name: String, val arrayIndex: Int?)

    private val SEGMENT = Regex("""(?:\['(?<quoted>[^']*)']|(?<plain>[^.\[\]]+))(?<brackets>(?:\[\d*])*)""")
}
