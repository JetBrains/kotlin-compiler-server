package com.compiler.server

import com.compiler.server.validation.resolveProjectFile
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import java.nio.file.Path
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class ProjectFileNameValidationTest {

    @TempDir
    lateinit var dir: Path

    @ParameterizedTest
    @ValueSource(
        strings = [
            "File.kt", "My File.kt", "Файл.kt", "..File.kt", "File..kt",
            "./File.kt", "dir/File.kt", "dir/../File.kt",
        ]
    )
    fun `names inside the directory are resolved`(name: String) {
        val root = dir.toAbsolutePath().normalize()
        val resolved = dir.resolveProjectFile(name)
        assertEquals(root.resolve(name).normalize(), resolved, name)
        assertTrue(resolved.startsWith(root) && resolved != root, name)
    }

    @ParameterizedTest
    @ValueSource(
        strings = [
            "", " ", ".", "..", "./", "dir/..",
            "../File.kt", "../../tmp/File.kt", "dir/../../File.kt", "/tmp/File.kt",
            "File.kt\u0000.txt",
        ]
    )
    fun `names outside the directory are rejected`(name: String) {
        assertFailsWith<IllegalArgumentException>(name) { dir.resolveProjectFile(name) }
    }

    @Test
    fun `absolute path is rejected`() {
        val absolute = dir.toAbsolutePath().resolve("File.kt").toString()
        assertFailsWith<IllegalArgumentException> { dir.resolveProjectFile(absolute) }
    }
}
