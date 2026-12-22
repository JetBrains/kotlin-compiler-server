package com.compiler.server

import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.client.TestRestTemplate
import org.springframework.boot.test.web.client.postForEntity
import org.springframework.http.HttpEntity
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import java.nio.file.Files
import java.nio.file.Path
import java.util.UUID
import kotlin.io.path.deleteIfExists
import kotlin.io.path.exists
import kotlin.test.assertEquals
import kotlin.test.assertFalse

/**
 * Requests must not be able to write files outside the per-request temp directory
 * or pass compiler arguments that bypass the whitelist (KTL-5483).
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class UnsafeRequestApiTest {

    @Autowired
    private lateinit var restTemplate: TestRestTemplate

    private val outsideFile: Path =
        Path.of(System.getProperty("java.io.tmpdir")).resolve("kcs-${UUID.randomUUID()}.txt").toAbsolutePath()

    @AfterEach
    fun cleanUp() {
        outsideFile.deleteIfExists()
    }

    private fun post(url: String, body: String): ResponseEntity<String> =
        restTemplate.postForEntity<String>(
            url,
            HttpEntity(body, HttpHeaders().apply { contentType = MediaType.APPLICATION_JSON }),
        )

    private fun filesJson(vararg names: String): String =
        names.joinToString(prefix = "[", postfix = "]") { """{"name":"${it.replace("\\", "\\\\")}","text":"fun main() {}"}""" }

    private fun traversalNames(): List<String> {
        val depth = Files.createTempDirectory("kcs-depth").also { it.toFile().deleteOnExit() }.nameCount + 8
        val relative = "../".repeat(depth) + outsideFile.toString().removePrefix("/")
        return listOf(outsideFile.toString(), relative)
    }

    @Test
    fun `run rejects file names outside the input directory`() {
        traversalNames().forEach { name ->
            val response = post("/api/compiler/run", """{"args":"","files":${filesJson("File.kt", name)}}""")
            assertEquals(HttpStatus.BAD_REQUEST, response.statusCode, name)
        }
        assertFalse(outsideFile.exists())
    }

    @Test
    fun `test rejects file names outside the input directory`() {
        traversalNames().forEach { name ->
            val response = post("/api/compiler/test", """{"args":"","files":${filesJson("File.kt", name)}}""")
            assertEquals(HttpStatus.BAD_REQUEST, response.statusCode, name)
        }
        assertFalse(outsideFile.exists())
    }

    @Test
    fun `translate js rejects file names outside the input directory`() {
        traversalNames().forEach { name ->
            val response = post("/api/compiler/translate/js", """{"args":"","files":${filesJson("File.kt", name)}}""")
            assertEquals(HttpStatus.BAD_REQUEST, response.statusCode, name)
        }
        assertFalse(outsideFile.exists())
    }

    @Test
    fun `translate wasm rejects file names outside the input directory`() {
        traversalNames().forEach { name ->
            val response = post("/api/compiler/translate/wasm", """{"args":"","files":${filesJson("File.kt", name)}}""")
            assertEquals(HttpStatus.BAD_REQUEST, response.statusCode, name)
        }
        assertFalse(outsideFile.exists())
    }

    @Test
    fun `translate compose wasm rejects file names outside the input directory`() {
        traversalNames().forEach { name ->
            val response =
                post("/api/compiler/translate/compose-wasm", """{"args":"","files":${filesJson("File.kt", name)}}""")
            assertEquals(HttpStatus.BAD_REQUEST, response.statusCode, name)
        }
        assertFalse(outsideFile.exists())
    }

    @Test
    fun `highlight rejects file names outside the input directory`() {
        traversalNames().forEach { name ->
            val response = post("/api/compiler/highlight", """{"confType":"java","files":${filesJson("File.kt", name)}}""")
            assertEquals(HttpStatus.BAD_REQUEST, response.statusCode, name)
        }
        assertFalse(outsideFile.exists())
    }

    @Test
    fun `deprecated translate rejects file names outside the input directory`() {
        traversalNames().forEach { name ->
            val response = post("/api/compiler/translate", """{"confType":"js","files":${filesJson("File.kt", name)}}""")
            assertEquals(HttpStatus.BAD_REQUEST, response.statusCode, name)
        }
        assertFalse(outsideFile.exists())
    }

    @Test
    fun `highlight rejects compiler arguments outside the whitelist`() {
        listOf(
            """{"nowarn":"-Werror"}""",
            """{"nowarn":"-Xplugin=/nonexistent/evil.jar"}""",
            """{"Xplugin":["/nonexistent/evil.jar"]}""",
        ).forEach { arguments ->
            val response = post(
                "/api/compiler/highlight",
                """{"confType":"java","files":${filesJson("File.kt")},"compilerArguments":[$arguments]}"""
            )
            assertEquals(HttpStatus.BAD_REQUEST, response.statusCode, arguments)
        }
    }

    @Test
    fun `highlight validates every compiler arguments phase against the project type`() {
        val response = post(
            "/api/compiler/highlight",
            """{"confType":"js","files":${filesJson("File.kt")},"compilerArguments":[{}, {"nowarn":"-Werror"}]}"""
        )
        assertEquals(HttpStatus.BAD_REQUEST, response.statusCode)
    }

    @Test
    fun `deprecated translate rejects compiler arguments outside the whitelist`() {
        val response = post(
            "/api/compiler/translate?compiler=js",
            """{"confType":"js","files":${filesJson("File.kt")},"compilerArguments":[{"nowarn":"-Werror"}]}"""
        )
        assertEquals(HttpStatus.BAD_REQUEST, response.statusCode)
    }

    @Test
    fun `highlight accepts whitelisted compiler arguments`() {
        val response = post(
            "/api/compiler/highlight",
            """{"confType":"java","files":${filesJson("File.kt")},"compilerArguments":[{"nowarn":true}]}"""
        )
        assertEquals(HttpStatus.OK, response.statusCode, response.body)
    }
}
