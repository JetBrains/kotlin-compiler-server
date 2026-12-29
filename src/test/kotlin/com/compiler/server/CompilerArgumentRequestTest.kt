package com.compiler.server

import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.client.TestRestTemplate
import org.springframework.boot.test.web.client.postForEntity
import org.springframework.http.HttpStatus
import kotlin.test.assertEquals

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class CompilerArgumentRequestTest {
    @Autowired
    private lateinit var restTemplate: TestRestTemplate

    @Test
    fun `reject strings supplied for Boolean compiler arguments`() {
        val endpoints = mapOf(
            "/api/compiler/highlight" to "java",
            "/api/compiler/translate?compiler=js" to "js",
        )
        for ((url, confType) in endpoints) {
            for (arguments in listOf(mapOf("Werror" to "@/tmp/argfile.txt"), mapOf("no-stdlib" to "-Xplugin=/tmp/attacker.jar"))) {
                val request = mapOf(
                    "confType" to confType,
                    "files" to listOf(mapOf("name" to "File.kt", "text" to "fun main() {}")),
                    "compilerArguments" to listOf(arguments),
                )
                val response = restTemplate.postForEntity<String>(url, request)
                assertEquals(HttpStatus.BAD_REQUEST, response.statusCode, "$url: $arguments")
            }
        }
    }
}