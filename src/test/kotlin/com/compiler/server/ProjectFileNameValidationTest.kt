package com.compiler.server

import com.compiler.server.compiler.components.writeToIoFiles
import com.compiler.server.model.ProjectFile
import com.compiler.server.validation.isValidProjectFileName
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

    @ParameterizedTest
    @ValueSource(strings = ["File.kt", "test.kt", "File1.kt", "My File.kt", "Файл.kt", "..File.kt", "File..kt"])
    fun `valid project file names are accepted`(name: String) {
        assertTrue(isValidProjectFileName(name), name)
    }

    @ParameterizedTest
    @ValueSource(
        strings = [
            "", " ", ".", "..",
            "../File.kt", "../../tmp/File.kt", "/tmp/File.kt",
            "dir/File.kt", "dir\\File.kt", "..\\File.kt", "C:\\tmp\\File.kt",
            "File.kt\u0000.txt",
        ]
    )
    fun `invalid project file names are rejected`(name: String) {
        assertFalse(isValidProjectFileName(name), name)
    }

    @Test
    fun `resolveProjectFile returns a direct child of the directory`(@TempDir dir: Path) {
        assertEquals(dir.normalize().resolve("File.kt"), dir.resolveProjectFile("File.kt"))
    }

    @Test
    fun `writeToIoFiles writes valid files into the input directory`(@TempDir dir: Path) {
        val inputDir = dir.resolve("input").createDirectories()

        val written = listOf(ProjectFile(text = "fun main() {}", name = "File.kt")).writeToIoFiles(inputDir)

        assertEquals(listOf(inputDir.resolve("File.kt")), written)
        assertEquals("fun main() {}", inputDir.resolve("File.kt").readText())
    }

    @Test
    fun `writeToIoFiles writes nothing when any name escapes the input directory`(@TempDir dir: Path) {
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
