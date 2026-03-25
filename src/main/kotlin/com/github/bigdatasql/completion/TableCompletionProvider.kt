package com.github.bigdatasql.completion

import com.github.bigdatasql.BigDataSqlIcons
import com.github.bigdatasql.metadata.MetadataService
import com.intellij.codeInsight.completion.*
import com.intellij.codeInsight.lookup.LookupElementBuilder
import com.intellij.util.ProcessingContext

/**
 * Provides table name completions from the local JSON schema.
 * Only activates in FROM/JOIN/INTO contexts.
 */
class TableCompletionProvider : CompletionProvider<CompletionParameters>() {

    override fun addCompletions(
        parameters: CompletionParameters,
        context: ProcessingContext,
        result: CompletionResultSet
    ) {
        val ctx = CompletionContextAnalyzer.analyze(parameters.position)
        if (ctx !in listOf(SqlContext.FROM_CLAUSE, SqlContext.JOIN_CLAUSE, SqlContext.INSERT_INTO)) return

        val project = parameters.position.project
        val metadataService = project.getService(MetadataService::class.java) ?: return

        metadataService.getAllTables().forEach { table ->
            result.addElement(
                PrioritizedLookupElement.withPriority(
                    LookupElementBuilder.create(table.name)
                        .withIcon(BigDataSqlIcons.TABLE)
                        .withTypeText(table.database)
                        .withTailText(" (${table.columns.size} columns)", true)
                        .withInsertHandler { insertCtx, _ ->
                            // After inserting table name, suggest alias
                            val doc = insertCtx.document
                            val offset = insertCtx.tailOffset
                            doc.insertString(offset, " ")
                            insertCtx.editor.caretModel.moveToOffset(offset + 1)
                        },
                    TABLE_PRIORITY
                )
            )
        }
    }

    companion object {
        const val TABLE_PRIORITY = 80.0
    }
}
