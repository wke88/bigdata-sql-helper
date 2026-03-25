package com.github.bigdatasql.annotator

import org.antlr.v4.runtime.BaseErrorListener
import org.antlr.v4.runtime.RecognitionException
import org.antlr.v4.runtime.Recognizer
import org.antlr.v4.runtime.Token

/**
 * ANTLR4 error listener that collects syntax errors with character offsets.
 * Used by BigDataSqlExternalAnnotator to report errors in the IDE.
 */
class AntlrErrorListener(private val text: String) : BaseErrorListener() {

    val errors = mutableListOf<ParseError>()

    override fun syntaxError(
        recognizer: Recognizer<*, *>?,
        offendingSymbol: Any?,
        line: Int,
        charPositionInLine: Int,
        msg: String,
        e: RecognitionException?
    ) {
        val startOffset = calculateOffset(line, charPositionInLine)
        val endOffset = if (offendingSymbol is Token) {
            val tokenLen = offendingSymbol.text?.length ?: 1
            startOffset + tokenLen
        } else {
            startOffset + 1
        }

        errors.add(
            ParseError(
                startOffset = startOffset.coerceIn(0, text.length),
                endOffset = endOffset.coerceIn(0, text.length),
                message = cleanMessage(msg),
                line = line,
                charPositionInLine = charPositionInLine
            )
        )
    }

    private fun calculateOffset(line: Int, charPos: Int): Int {
        val lines = text.split("\n")
        var offset = 0
        for (i in 0 until (line - 1).coerceIn(0, lines.size - 1)) {
            offset += lines[i].length + 1  // +1 for newline
        }
        return offset + charPos
    }

    private fun cleanMessage(msg: String): String {
        // Make ANTLR error messages more user-friendly
        return msg
            .replace("no viable alternative at input", "Unexpected token")
            .replace("mismatched input", "Unexpected token")
            .replace("missing", "Missing")
            .replace("extraneous input", "Unexpected token")
    }
}
