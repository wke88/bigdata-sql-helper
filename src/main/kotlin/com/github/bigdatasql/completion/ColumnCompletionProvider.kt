package com.github.bigdatasql.completion

import com.github.bigdatasql.BigDataSqlIcons
import com.github.bigdatasql.metadata.MetadataService
import com.intellij.codeInsight.completion.*
import com.intellij.codeInsight.lookup.LookupElementBuilder
import com.intellij.util.ProcessingContext

/**
 * Provides column name completions from the local JSON schema.
 * Context-aware: resolves table/alias to find the right column set.
 */
class ColumnCompletionProvider : CompletionProvider<CompletionParameters>() {

    override fun addCompletions(
        parameters: CompletionParameters,
        context: ProcessingContext,
        result: CompletionResultSet
    ) {
        val position = parameters.position
        val sqlContext = CompletionContextAnalyzer.analyze(position)
        if (sqlContext !in listOf(SqlContext.SELECT_CLAUSE, SqlContext.WHERE_CLAUSE,
                SqlContext.GROUP_BY, SqlContext.ORDER_BY, SqlContext.HAVING, SqlContext.ON_CLAUSE)) return

        val project = position.project
        val metadataService = project.getService(MetadataService::class.java) ?: return

        // Extract table aliases from current SQL text for context-aware column completion
        val sqlText = position.containingFile.text
        val aliases = extractAliasesFromSql(sqlText)

        // Check if cursor is after "alias." pattern
        val dotPrefix = getDotPrefix(position)

        if (dotPrefix != null) {
            // User typed "t." — resolve alias and show columns from that table
            val tableName = aliases[dotPrefix] ?: dotPrefix
            val table = metadataService.getTable(tableName)
            table?.columns?.forEach { col ->
                result.addElement(
                    PrioritizedLookupElement.withPriority(
                        LookupElementBuilder.create(col.name)
                            .withIcon(BigDataSqlIcons.COLUMN)
                            .withTypeText(col.type)
                            .withTailText(if (col.comment.isNotBlank()) " — ${col.comment}" else "", true),
                        COLUMN_PRIORITY
                    )
                )
            }
        } else {
            // Show all columns from all tables referenced in the FROM clause
            val referencedTables = extractTableNames(sqlText)
            referencedTables.forEach { tableName ->
                val table = metadataService.getTable(tableName) ?: return@forEach
                table.columns.forEach { col ->
                    result.addElement(
                        PrioritizedLookupElement.withPriority(
                            LookupElementBuilder.create(col.name)
                                .withIcon(BigDataSqlIcons.COLUMN)
                                .withTypeText("${table.name}.${col.type}")
                                .withTailText(if (col.comment.isNotBlank()) " — ${col.comment}" else "", true),
                            COLUMN_PRIORITY
                        )
                    )
                }
            }
        }
    }

    private fun getDotPrefix(position: com.intellij.psi.PsiElement): String? {
        val text = position.containingFile.text
        val offset = position.textOffset
        val beforeCursor = text.substring(0, offset)
        val dotMatch = Regex("""(\w+)\.$""").find(beforeCursor)
        return dotMatch?.groupValues?.get(1)
    }

    private fun extractAliasesFromSql(sql: String): Map<String, String> {
        val aliases = mutableMapOf<String, String>()
        // Match: table_name [AS] alias
        val pattern = Regex("""(?:FROM|JOIN)\s+(\w+(?:\.\w+)?)\s+(?:AS\s+)?(\w+)""", RegexOption.IGNORE_CASE)
        pattern.findAll(sql).forEach { match ->
            val tableName = match.groupValues[1]
            val alias = match.groupValues[2]
            aliases[alias] = tableName.substringAfterLast('.')
        }
        return aliases
    }

    private fun extractTableNames(sql: String): List<String> {
        val tables = mutableListOf<String>()
        val pattern = Regex("""(?:FROM|JOIN)\s+(\w+(?:\.\w+)?)""", RegexOption.IGNORE_CASE)
        pattern.findAll(sql).forEach { match ->
            tables.add(match.groupValues[1].substringAfterLast('.'))
        }
        return tables.distinct()
    }

    companion object {
        const val COLUMN_PRIORITY = 70.0
    }
}
