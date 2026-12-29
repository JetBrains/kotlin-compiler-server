package com.compiler.server

import com.compiler.server.model.ExtendedCompilerArgument
import com.compiler.server.utils.CompilerArgumentsUtil
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

@SpringBootTest
class CompilerArgumentsUtilTest {
    @Autowired
    private lateinit var compilerArgumentsUtil: CompilerArgumentsUtil

    @Autowired
    private lateinit var jvmCompilerArguments: Set<ExtendedCompilerArgument>

    @Test
    fun conversionChecksDeclaredArgumentType() {
        fun convert(value: Any) = compilerArgumentsUtil.convertCompilerArgumentsToCompilationString(
            jvmCompilerArguments, emptyMap(), mapOf("Werror" to value)
        )
        assertEquals(listOf("-Werror"), convert(true))
        assertFailsWith<IllegalArgumentException> { convert("true") }
        assertFailsWith<IllegalArgumentException> { convert(listOf("true")) }
    }
}