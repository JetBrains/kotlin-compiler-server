package com.compiler.server

import com.compiler.server.base.BaseExecutorTest
import org.junit.jupiter.api.Test

class KotlinFeatureSince250 : BaseExecutorTest() {

    @Test
    fun `Support Unicode code points`() {
        run(
            // language=kotlin
            code = """
                import kotlin.text.unicode.*

                fun main(args: Array<String>) {
                    val validCodePoint = CodePoint(0x1F60B)
                    println(validCodePoint)
                }
            """.trimIndent(),
            contains = "\uD83D\uDE0B"
        )
    }
}