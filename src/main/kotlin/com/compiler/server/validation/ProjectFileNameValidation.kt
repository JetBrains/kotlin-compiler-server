package com.compiler.server.validation

import java.nio.file.Path

/**
 * Resolves the project file [name] against this per-request temporary directory and
 * ensures the result stays inside it, so a request cannot write outside that directory.
 *
 * The check is lexical ([Path.normalize]); it relies on the directory being freshly
 * created for the request, so it contains no symlinks a request could follow.
 *
 * The completions service has its own copy of this rule
 * (`completions/src/main/kotlin/completions/lsp/components/LspProject.kt`, `resolveDocumentPath`).
 * Keep both copies in sync.
 *
 * @throws IllegalArgumentException if [name] is blank, absolute, or does not resolve
 * to a path strictly inside this directory.
 */
fun Path.resolveProjectFile(name: String): Path {
    val directory = toAbsolutePath().normalize()
    val relativePath = Path.of(name)
    val resolved = directory.resolve(relativePath).normalize()
    require(
        name.isNotBlank() &&
                relativePath.root == null &&
                resolved != directory &&
                resolved.startsWith(directory)
    ) { "Invalid project file name: '$name'" }
    return resolved
}
