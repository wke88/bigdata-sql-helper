package com.github.bigdatasql.annotator

/**
 * Represents a single parse error from ANTLR4.
 */
data class ParseError(
    val startOffset: Int,
    val endOffset: Int,
    val message: String,
    val line: Int = 0,
    val charPositionInLine: Int = 0
)
