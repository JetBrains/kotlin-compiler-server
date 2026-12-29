package com.compiler.server.validation

import com.compiler.server.model.BooleanExtendedCompilerArgumentValue
import com.compiler.server.model.ExtendedCompilerArgument
import com.compiler.server.model.ListExtendedCompilerArgumentValue
import com.compiler.server.model.StringExtendedCompilerArgumentValue

/**
 * @param knownCompilerArguments The set of predefined compiler arguments that are
 * recognized and supported.
 */
abstract class AbstractCompilerArgumentsValidator(private val knownCompilerArguments: Set<ExtendedCompilerArgument>) {

    fun validateCompilerArguments(
        compilerArguments: Map<String, Any>,
    ): Boolean {
        return compilerArguments.all { [name, value] ->
            knownCompilerArguments.find { it.name == name }?.acceptsUserValue(value) == true
        }
    }
}

private val STRING_ARGUMENT_REGEX = Regex("[}{A-Za-z0-9+.,:=-]+")

internal fun ExtendedCompilerArgument.acceptsUserValue(value: Any?): Boolean {
    if (disabled) return false

    fun validString(text: String) = STRING_ARGUMENT_REGEX.matches(text) &&
            (name == "XXLanguage" || !text.startsWith('-'))

    return when (type) {
        is BooleanExtendedCompilerArgumentValue -> value is Boolean
        is StringExtendedCompilerArgumentValue -> value is String && validString(value)
        is ListExtendedCompilerArgumentValue -> value is List<*> && value.all { it is String && validString(it) }
    }
}