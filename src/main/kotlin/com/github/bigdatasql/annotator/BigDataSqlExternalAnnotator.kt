package com.github.bigdatasql.annotator

import com.github.bigdatasql.antlr.*
import com.github.bigdatasql.dialect.flink.FlinkSqlLanguage
import com.github.bigdatasql.dialect.hive.HiveSqlLanguage
import com.github.bigdatasql.dialect.spark.SparkSqlLanguage
import com.github.bigdatasql.psi.BigDataSqlFile
import com.intellij.lang.Language
import com.intellij.lang.annotation.AnnotationHolder
import com.intellij.lang.annotation.ExternalAnnotator
import com.intellij.lang.annotation.HighlightSeverity
import com.intellij.openapi.editor.Editor
import com.intellij.openapi.util.TextRange
import com.intellij.psi.PsiFile
import org.antlr.v4.runtime.*

/**
 * External (asynchronous) annotator for BigData SQL syntax errors.
 * Uses ANTLR4 parser to detect syntax errors and reports them with red squiggles.
 *
 * ExternalAnnotator runs in a background thread to avoid blocking the EDT.
 */
class BigDataSqlExternalAnnotator : ExternalAnnotator<BigDataSqlExternalAnnotator.ParseInfo, List<ParseError>>() {

    data class ParseInfo(val text: String, val language: Language)

    override fun collectInformation(file: PsiFile, editor: Editor, hasErrors: Boolean): ParseInfo? {
        if (file !is BigDataSqlFile) return null
        return ParseInfo(file.text, file.language)
    }

    override fun doAnnotate(collectedInfo: ParseInfo): List<ParseError> {
        return parseAndCollectErrors(collectedInfo.text, collectedInfo.language)
    }

    override fun apply(file: PsiFile, annotationResult: List<ParseError>, holder: AnnotationHolder) {
        for (error in annotationResult) {
            if (error.startOffset >= file.textLength) continue
            val range = TextRange(
                error.startOffset.coerceIn(0, file.textLength),
                error.endOffset.coerceIn(error.startOffset, file.textLength)
            )
            holder.newAnnotation(HighlightSeverity.ERROR, error.message)
                .range(range)
                .create()
        }
    }

    companion object {
        fun parseAndCollectErrors(text: String, language: Language): List<ParseError> {
            if (text.isBlank()) return emptyList()
            return try {
                val errorListener = AntlrErrorListener(text)
                val inputStream = CharStreams.fromString(text)
                when (language) {
                    HiveSqlLanguage.INSTANCE -> parseHive(inputStream, errorListener)
                    SparkSqlLanguage.INSTANCE -> parseSpark(inputStream, errorListener)
                    FlinkSqlLanguage.INSTANCE -> parseFlink(inputStream, errorListener)
                    else -> parseHive(inputStream, errorListener)
                }
                errorListener.errors
            } catch (e: Exception) {
                emptyList()
            }
        }

        private fun parseHive(input: CharStream, errorListener: AntlrErrorListener) {
            val lexer = HiveSqlLexer(input).apply {
                removeErrorListeners()
                addErrorListener(errorListener)
            }
            val tokens = CommonTokenStream(lexer)
            val parser = HiveSqlParser(tokens).apply {
                removeErrorListeners()
                addErrorListener(errorListener)
                errorHandler = DefaultErrorStrategy()
            }
            // Use SLL prediction first (fast), fall back to LL (accurate)
            parser.interpreter.predictionMode = org.antlr.v4.runtime.atn.PredictionMode.SLL
            try {
                parser.program()
            } catch (e: Exception) {
                tokens.seek(0)
                parser.reset()
                parser.interpreter.predictionMode = org.antlr.v4.runtime.atn.PredictionMode.LL
                parser.program()
            }
        }

        private fun parseSpark(input: CharStream, errorListener: AntlrErrorListener) {
            val lexer = SparkSqlLexer(input).apply {
                removeErrorListeners()
                addErrorListener(errorListener)
            }
            val tokens = CommonTokenStream(lexer)
            val parser = SparkSqlParser(tokens).apply {
                removeErrorListeners()
                addErrorListener(errorListener)
                errorHandler = DefaultErrorStrategy()
            }
            parser.interpreter.predictionMode = org.antlr.v4.runtime.atn.PredictionMode.SLL
            try {
                parser.program()
            } catch (e: Exception) {
                tokens.seek(0)
                parser.reset()
                parser.interpreter.predictionMode = org.antlr.v4.runtime.atn.PredictionMode.LL
                parser.program()
            }
        }

        private fun parseFlink(input: CharStream, errorListener: AntlrErrorListener) {
            val lexer = FlinkSqlLexer(input).apply {
                removeErrorListeners()
                addErrorListener(errorListener)
            }
            val tokens = CommonTokenStream(lexer)
            val parser = FlinkSqlParser(tokens).apply {
                removeErrorListeners()
                addErrorListener(errorListener)
                errorHandler = DefaultErrorStrategy()
            }
            parser.interpreter.predictionMode = org.antlr.v4.runtime.atn.PredictionMode.SLL
            try {
                parser.program()
            } catch (e: Exception) {
                tokens.seek(0)
                parser.reset()
                parser.interpreter.predictionMode = org.antlr.v4.runtime.atn.PredictionMode.LL
                parser.program()
            }
        }
    }
}
