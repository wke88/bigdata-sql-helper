package com.github.bigdatasql.completion

import com.intellij.psi.PsiElement
import com.intellij.psi.util.PsiTreeUtil

/**
 * SQL context categories for context-aware completion.
 */
enum class SqlContext {
    SELECT_CLAUSE,
    FROM_CLAUSE,
    JOIN_CLAUSE,
    WHERE_CLAUSE,
    GROUP_BY,
    HAVING,
    ORDER_BY,
    ON_CLAUSE,
    INSERT_INTO,
    CREATE_TABLE,
    WITH_OPTIONS,   // Flink connector WITH(...)
    UNKNOWN
}

/**
 * Analyzes the position of the cursor in SQL to determine semantic context.
 * Uses text-based heuristics (simple and reliable vs. full AST traversal).
 */
object CompletionContextAnalyzer {

    fun analyze(position: PsiElement): SqlContext {
        val file = position.containingFile ?: return SqlContext.UNKNOWN
        val text = file.text
        val offset = position.textOffset

        // Extract text before the cursor (up to reasonable distance)
        val lookback = text.substring(maxOf(0, offset - 500), offset)
            .replace(Regex("--[^\n]*"), "")  // strip line comments
            .replace(Regex("/\\*.*?\\*/", RegexOption.DOT_MATCHES_ALL), "")  // strip block comments
            .trim()
            .uppercase()

        return when {
            isInWithOptions(lookback) -> SqlContext.WITH_OPTIONS
            isInSelectClause(lookback) -> SqlContext.SELECT_CLAUSE
            isInFromClause(lookback) -> SqlContext.FROM_CLAUSE
            isInJoinClause(lookback) -> SqlContext.JOIN_CLAUSE
            isInOnClause(lookback) -> SqlContext.ON_CLAUSE
            isInWhereClause(lookback) -> SqlContext.WHERE_CLAUSE
            isInGroupBy(lookback) -> SqlContext.GROUP_BY
            isInHaving(lookback) -> SqlContext.HAVING
            isInOrderBy(lookback) -> SqlContext.ORDER_BY
            isInInsertInto(lookback) -> SqlContext.INSERT_INTO
            isInCreateTable(lookback) -> SqlContext.CREATE_TABLE
            else -> SqlContext.UNKNOWN
        }
    }

    private fun isInWithOptions(text: String): Boolean {
        // Flink WITH(...) clause — after last WITH keyword and inside parens
        val lastWith = text.lastIndexOf("WITH")
        if (lastWith < 0) return false
        val afterWith = text.substring(lastWith)
        return afterWith.contains("(") && !afterWith.contains(")")
    }

    private fun isInSelectClause(text: String): Boolean {
        val lastSelect = text.lastIndexOf("SELECT")
        if (lastSelect < 0) return false
        val afterSelect = text.substring(lastSelect)
        return !afterSelect.contains("FROM")
    }

    private fun isInFromClause(text: String): Boolean {
        val lastFrom = text.lastIndexOf("FROM")
        if (lastFrom < 0) return false
        val afterFrom = text.substring(lastFrom)
        return !afterFrom.containsAny("WHERE", "GROUP BY", "HAVING", "ORDER BY", "JOIN")
    }

    private fun isInJoinClause(text: String): Boolean {
        return text.matches(Regex(".*\\b(INNER|LEFT|RIGHT|FULL|CROSS|NATURAL)?\\s*JOIN\\s+\\w*$", RegexOption.DOT_MATCHES_ALL))
    }

    private fun isInOnClause(text: String): Boolean {
        val lastOn = text.lastIndexOf(" ON ")
        if (lastOn < 0) return false
        val afterOn = text.substring(lastOn)
        return !afterOn.containsAny("WHERE", "GROUP BY", "HAVING", "ORDER BY")
    }

    private fun isInWhereClause(text: String): Boolean {
        val lastWhere = text.lastIndexOf("WHERE")
        if (lastWhere < 0) return false
        val afterWhere = text.substring(lastWhere)
        return !afterWhere.containsAny("GROUP BY", "HAVING", "ORDER BY")
    }

    private fun isInGroupBy(text: String): Boolean {
        val lastGroupBy = text.lastIndexOf("GROUP BY")
        if (lastGroupBy < 0) return false
        val afterGroupBy = text.substring(lastGroupBy)
        return !afterGroupBy.containsAny("HAVING", "ORDER BY")
    }

    private fun isInHaving(text: String): Boolean {
        val lastHaving = text.lastIndexOf("HAVING")
        if (lastHaving < 0) return false
        val afterHaving = text.substring(lastHaving)
        return !afterHaving.contains("ORDER BY")
    }

    private fun isInOrderBy(text: String): Boolean {
        return text.lastIndexOf("ORDER BY") >= 0
    }

    private fun isInInsertInto(text: String): Boolean {
        return text.matches(Regex(".*\\bINSERT\\s+(INTO|OVERWRITE)\\s+\\w*$", RegexOption.DOT_MATCHES_ALL))
    }

    private fun isInCreateTable(text: String): Boolean {
        return text.matches(Regex(".*\\bCREATE\\s+(EXTERNAL\\s+)?TABLE\\s+.*", RegexOption.DOT_MATCHES_ALL))
    }

    private fun String.containsAny(vararg keywords: String): Boolean =
        keywords.any { this.contains(it) }
}
