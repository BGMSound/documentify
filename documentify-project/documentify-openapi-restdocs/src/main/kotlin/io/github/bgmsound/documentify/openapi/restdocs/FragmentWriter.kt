package io.github.bgmsound.documentify.openapi.restdocs

import io.github.bgmsound.documentify.openapi.model.FragmentJson
import io.github.bgmsound.documentify.openapi.model.FragmentSource
import io.github.bgmsound.documentify.openapi.model.OperationFragment
import org.apache.commons.logging.LogFactory
import java.io.File

internal object FragmentWriter {
    private val log = LogFactory.getLog(FragmentWriter::class.java)

    fun write(fragment: OperationFragment, outputDirectory: File) {
        val file = outputDirectory.resolve(fragment.operation.name).resolve(FragmentJson.FILE_NAME)
        warnIfOwnedByAnotherTest(file, fragment)
        file.parentFile.mkdirs()
        file.writeText(FragmentJson.write(fragment))
    }

    private fun warnIfOwnedByAnotherTest(file: File, fragment: OperationFragment) {
        val current = fragment.source
        val previous = readSource(file) ?: return
        if (previous == current) return
        log.warn(
            "Documentation '${fragment.operation.name}' from ${previous.testClass}.${previous.testMethod} " +
                "is overwritten by ${current.testClass}.${current.testMethod}. " +
                "Use a unique documentation name, or ignore this if the file is left over from an earlier run"
        )
    }

    private fun readSource(file: File): FragmentSource? {
        if (!file.exists()) return null
        return runCatching {
            FragmentJson.read(file.readText()).source
        }.getOrNull()
    }
}
