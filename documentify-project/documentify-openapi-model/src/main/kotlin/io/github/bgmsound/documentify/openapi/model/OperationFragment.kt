package io.github.bgmsound.documentify.openapi.model

data class OperationFragment(
    val source: FragmentSource,
    val operation: OperationMetadata,
    val request: RequestFragment,
    val responses: List<ResponseFragment>
)
