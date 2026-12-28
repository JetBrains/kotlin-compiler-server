package lsp

import completions.dto.api.ProjectFile
import completions.lsp.components.LspProject
import org.junit.jupiter.api.Test
import java.nio.file.Path
import java.util.UUID
import kotlin.io.path.exists
import kotlin.io.path.toPath
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull

class LspProjectTest {

    @Test
    fun `project files are written inside the project root`() {
        val project = LspProject(files = listOf(ProjectFile(text = "fun main() {}", name = "File.kt")))
        try {
            val path = assertNotNull(project.getDocumentUri("File.kt")).let { java.net.URI(it).toPath() }
            assertEquals("File.kt", path.fileName.toString())
            assertEquals("fun main() {}", path.toFile().readText())
        } finally {
            project.tearDown()
        }
    }

    @Test
    fun `non-normalized names inside the project root are accepted`() {
        val project = LspProject(files = listOf(ProjectFile(text = "fun main() {}", name = "./File.kt")))
        try {
            val path = assertNotNull(project.getDocumentUri("./File.kt")).let { java.net.URI(it).toPath() }
            assertEquals("File.kt", path.fileName.toString())
            assertEquals("fun main() {}", path.toFile().readText())
        } finally {
            project.tearDown()
        }
    }

    @Test
    fun `project files outside the project root are rejected`() {
        val outside = Path.of(System.getProperty("java.io.tmpdir"))
            .resolve("kcs-lsp-${UUID.randomUUID()}.txt").toAbsolutePath()
        listOf(
            outside.toString(),
            "../${outside.fileName}",
            "../../${outside.fileName}",
            "dir/../../${outside.fileName}",
            "..",
            ".",
            "",
        )
            .forEach { name ->
                assertFailsWith<IllegalArgumentException>(name) {
                    LspProject(files = listOf(ProjectFile(text = "pwned", name = name)))
                }
            }
        assertFalse(outside.exists())
    }
}
