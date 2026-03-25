package com.github.bigdatasql.reference

import com.github.bigdatasql.psi.BigDataSqlFile
import com.intellij.openapi.util.TextRange
import com.intellij.patterns.PlatformPatterns
import com.intellij.psi.*
import com.intellij.util.ProcessingContext

/**
 * Reference contributor for BigData SQL.
 * Creates PsiReferences for identifiers that correspond to CTE names and table aliases.
 * This enables "Find Usages" (Ctrl+F7) and "Go to Declaration" (Ctrl+B).
 */
class BigDataSqlReferenceContributor : PsiReferenceContributor() {

    override fun registerReferenceProviders(registrar: PsiReferenceRegistrar) {
        registrar.registerReferenceProvider(
            PlatformPatterns.psiElement().inFile(
                PlatformPatterns.psiFile(BigDataSqlFile::class.java)
            ),
            BigDataSqlReferenceProvider()
        )
    }
}

/**
 * Creates SQL identifier references by scanning the file for CTE definitions and aliases.
 */
class BigDataSqlReferenceProvider : PsiReferenceProvider() {

    override fun getReferencesByElement(
        element: PsiElement,
        context: ProcessingContext
    ): Array<PsiReference> {
        val file = element.containingFile as? BigDataSqlFile ?: return PsiReference.EMPTY_ARRAY
        val text = element.text

        // Only create references for simple identifiers (not keywords, not literals)
        if (text.isBlank() || text.startsWith("'") || text.startsWith("\"")) {
            return PsiReference.EMPTY_ARRAY
        }

        val sqlText = file.text
        val cteNames = extractCteNames(sqlText)
        val aliases = extractAliases(sqlText)

        return when {
            text in cteNames -> arrayOf(CteReference(element, TextRange(0, text.length), text, file))
            text in aliases.values -> arrayOf(
                TableAliasReference(element, TextRange(0, text.length), text, file)
            )
            else -> PsiReference.EMPTY_ARRAY
        }
    }

    companion object {
        /**
         * Extract CTE names from WITH clause.
         * Pattern: WITH cte_name AS (...)
         */
        fun extractCteNames(sql: String): Set<String> {
            val names = mutableSetOf<String>()
            val pattern = Regex("""(?i)\bWITH\b\s+(\w+)\s+AS\s*\(""")
            pattern.findAll(sql).forEach { names.add(it.groupValues[1]) }
            // Also find subsequent CTEs: , cte_name AS (
            val followupPattern = Regex(""",\s*(\w+)\s+AS\s*\(""")
            followupPattern.findAll(sql).forEach { names.add(it.groupValues[1]) }
            return names
        }

        /**
         * Extract table aliases: table_name [AS] alias
         */
        fun extractAliases(sql: String): Map<String, String> {
            val aliases = mutableMapOf<String, String>()
            val pattern = Regex("""(?i)(?:FROM|JOIN)\s+(\w+(?:\.\w+)?)\s+(?:AS\s+)?(\w+)""")
            pattern.findAll(sql).forEach {
                val tableName = it.groupValues[1]
                val alias = it.groupValues[2].uppercase()
                // Skip SQL keywords that might be mistaken for aliases
                if (alias !in SQL_KEYWORDS) {
                    aliases[alias] = tableName
                }
            }
            return aliases
        }

        private val SQL_KEYWORDS = setOf(
            "WHERE", "GROUP", "HAVING", "ORDER", "LIMIT", "UNION", "INTERSECT",
            "EXCEPT", "JOIN", "ON", "SET", "INTO", "VALUES"
        )
    }
}
