package com.github.bigdatasql.completion

import com.github.bigdatasql.BigDataSqlIcons
import com.github.bigdatasql.dialect.flink.FlinkSqlLanguage
import com.github.bigdatasql.dialect.hive.HiveSqlLanguage
import com.github.bigdatasql.dialect.spark.SparkSqlLanguage
import com.github.bigdatasql.documentation.FunctionDocRegistry
import com.intellij.codeInsight.completion.*
import com.intellij.codeInsight.lookup.LookupElementBuilder
import com.intellij.util.ProcessingContext

/**
 * Provides SQL built-in function completions.
 * Functions are loaded from resource JSON files and include documentation.
 */
class FunctionCompletionProvider : CompletionProvider<CompletionParameters>() {

    override fun addCompletions(
        parameters: CompletionParameters,
        context: ProcessingContext,
        result: CompletionResultSet
    ) {
        val language = parameters.position.language
        val functions = FunctionDocRegistry.getFunctions(language)

        functions.forEach { func ->
            result.addElement(
                PrioritizedLookupElement.withPriority(
                    LookupElementBuilder.create(func.name)
                        .withIcon(BigDataSqlIcons.FUNCTION)
                        .withTypeText(func.returnType)
                        .withTailText(func.signature.substringAfter(func.name), true)
                        .withInsertHandler { ctx, item ->
                            // Auto-insert parentheses after function name
                            val doc = ctx.document
                            val offset = ctx.tailOffset
                            if (func.parameters.isNotEmpty()) {
                                doc.insertString(offset, "()")
                                ctx.editor.caretModel.moveToOffset(offset + 1)
                            } else {
                                doc.insertString(offset, "()")
                                ctx.editor.caretModel.moveToOffset(offset + 2)
                            }
                        },
                    FUNCTION_PRIORITY
                )
            )
        }
    }

    companion object {
        const val FUNCTION_PRIORITY = 90.0
    }
}
