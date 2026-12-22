package com.compiler.server

import com.compiler.server.compiler.components.writeToIoFiles
import com.compiler.server.model.ProjectFile
import com.compiler.server.validation.resolveProjectFile
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import java.nio.file.Path
import kotlin.io.path.createDirectories
import kotlin.io.path.exists
import kotlin.io.path.listDirectoryEntries
import kotlin.io.path.readText
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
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

    @Test
    fun `writeToIoFiles writes valid files into the input directory`() {
        val inputDir = dir.resolve("input").createDirectories()

        val written = listOf(
            ProjectFile(text = "fun main() {}", name = "File.kt"),
            ProjectFile(text = "fun foo() {}", name = "./Other.kt"),
        ).writeToIoFiles(inputDir)

        assertEquals(listOf(inputDir.resolve("File.kt"), inputDir.resolve("Other.kt")), written)
        assertEquals("fun main() {}", inputDir.resolve("File.kt").readText())
        assertEquals("fun foo() {}", inputDir.resolve("Other.kt").readText())
    }

    @Test
    fun `writeToIoFiles writes nothing when any name escapes the input directory`() {
        val inputDir = dir.resolve("input").createDirectories()
        val outside = dir.resolve("outside.txt")

        assertFailsWith<IllegalArgumentException> {
            listOf(
                ProjectFile(text = "fun main() {}", name = "File.kt"),
                ProjectFile(text = "pwned", name = "../outside.txt"),
            ).writeToIoFiles(inputDir)
        }
        assertFailsWith<IllegalArgumentException> {
            listOf(ProjectFile(text = "pwned", name = outside.toString())).writeToIoFiles(inputDir)
        }

        assertFalse(outside.exists())
        assertTrue(inputDir.listDirectoryEntries().isEmpty())
    }
}
