package com.compiler.server.validation

import org.springframework.http.HttpStatus
import org.springframework.web.server.ResponseStatusException
import java.nio.file.Path

private val FORBIDDEN_FILE_NAME_CHARS = charArrayOf('/', '\\', '\u0000')

/**
 * A project file name must be a single, plain path segment: it is resolved against a
 * per-request temporary directory, so absolute paths, separators, and `.`/`..` would
 * let a request write outside that directory.
 *
 * The completions service has its own copy of this rule and of [resolveProjectFile]
 * (`completions/src/main/kotlin/completions/lsp/components/LspProject.kt`, `resolveDocumentPath`).
 * Keep both copies in sync.
 */
fun isValidProjectFileName(name: String): Boolean =
    name.isNotBlank() &&
            name != "." &&
            name != ".." &&
            name.none { it in FORBIDDEN_FILE_NAME_CHARS }

/**
 * Resolves [name] as a direct child of this directory.
 *
 * @throws IllegalArgumentException if [name] is not a valid project file name
 * or does not resolve to a direct child of this directory.
 */
fun Path.resolveProjectFile(name: String): Path {
    require(isValidProjectFileName(name)) { "Invalid project file name: '$name'" }
    val directory = normalize()
    val resolved = directory.resolve(name).normalize()
    require(resolved.parent == directory) { "Invalid project file name: '$name'" }
    return resolved
}

/**
 * @throws ResponseStatusException with [HttpStatus.BAD_REQUEST] if any name is not a valid project file name.
 */
fun ensureValidProjectFileNames(names: Iterable<String>) {
    if (!names.all(::isValidProjectFileName)) {
        throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid file name.")
    }
}
