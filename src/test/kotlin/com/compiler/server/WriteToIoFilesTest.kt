package com.compiler.server

import com.compiler.server.compiler.KotlinFile
import com.compiler.server.compiler.components.writeToIoFiles
import component.KotlinEnvironment
import org.jetbrains.kotlin.psi.KtFile
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import java.nio.file.Path
import kotlin.io.path.createDirectories
import kotlin.io.path.exists
import kotlin.io.path.listDirectoryEntries
import kotlin.io.path.readText
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@SpringBootTest
class WriteToIoFilesTest {

    @Autowired
    private lateinit var kotlinEnvironment: KotlinEnvironment

    private fun ktFiles(vararg files: Pair<String, String>): List<KtFile> =
        kotlinEnvironment.environment { environment ->
            files.map { (name, text) -> KotlinFile.from(environment.project, name, text).kotlinFile }
        }

    @Test
    fun `writeToIoFiles writes valid files into the input directory`(@TempDir dir: Path) {
        val inputDir = dir.resolve("input").createDirectories()

        val written = ktFiles("File.kt" to "fun main() {}", "./Other.kt" to "fun foo() {}").writeToIoFiles(inputDir)

        assertEquals(listOf(inputDir.resolve("File.kt"), inputDir.resolve("Other.kt")), written)
        assertEquals("fun main() {}", inputDir.resolve("File.kt").readText())
        assertEquals("fun foo() {}", inputDir.resolve("Other.kt").readText())
    }

    @Test
    fun `writeToIoFiles writes nothing when any name escapes the input directory`(@TempDir dir: Path) {
        val inputDir = dir.resolve("input").createDirectories()
        val outside = dir.resolve("outside.txt")

        assertFailsWith<IllegalArgumentException> {
            ktFiles("File.kt" to "fun main() {}", "../outside.txt" to "pwned").writeToIoFiles(inputDir)
        }
        assertFailsWith<IllegalArgumentException> {
            ktFiles(outside.toString() to "pwned").writeToIoFiles(inputDir)
        }

        assertFalse(outside.exists())
        assertTrue(inputDir.listDirectoryEntries().isEmpty())
    }
}
