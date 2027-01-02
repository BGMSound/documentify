package io.github.bgmsound.documentify.openapi.restdocs

import org.springframework.restdocs.RestDocumentationContext
import org.springframework.restdocs.operation.Operation
import org.springframework.restdocs.snippet.Snippet

class OpenApiFragmentSnippet(
    input: OperationInput
) : Snippet {
    private val fragmentFactory = OperationFragmentFactory(input)

    override fun document(operation: Operation) {
        val context = contextOf(operation)
        val fragment = fragmentFactory.create(operation, context)
        FragmentWriter.write(fragment, context.outputDirectory)
    }

    private fun contextOf(operation: Operation): RestDocumentationContext {
        val context = operation.attributes[RestDocumentationContext::class.java.name]
        return checkNotNull(context as? RestDocumentationContext) {
            "Operation '${operation.name}' has no RestDocumentationContext"
        }
    }
}
