package com.github.bigdatasql.formatter

import com.intellij.notification.NotificationGroupManager
import com.intellij.notification.NotificationType
import com.intellij.openapi.diagnostic.Logger

/**
 * Wrapper around the sql-formatter JAR library.
 * Uses reflection to invoke the formatter to avoid compile-time dependency issues.
 *
 * Falls back to a simple built-in formatter if the JAR is not available.
 */
object SqlFormatterWrapper {

    private val LOG = Logger.getInstance(SqlFormatterWrapper::class.java)

    /**
     * Format SQL using the bundled sql-formatter library.
     *
     * @param sql      The SQL text to format
     * @param dialect  One of: "hive", "spark", "flink", "sql" (generic)
     * @param indent   Indentation string (default: 4 spaces)
     * @return Formatted SQL string
     */
    fun format(sql: String, dialect: String = "sql", indent: String = "    "): String {
        return try {
            formatWithLibrary(sql, dialect, indent)
        } catch (e: Exception) {
            LOG.warn("sql-formatter library not available, using built-in formatter: ${e.message}")
            formatBuiltin(sql, indent)
        }
    }

    /**
     * Attempt to use the bundled sql-formatter JAR via reflection.
     */
    private fun formatWithLibrary(sql: String, dialect: String, indent: String): String {
        // sql-formatter 2.x API: SqlFormatter.format(String sql, FormatConfig config)
        val formatterClass = Class.forName("com.github.vertical_blank.sqlformatter.SqlFormatter")
        val formatMethod = formatterClass.getMethod("format", String::class.java)
        return formatMethod.invoke(null, sql) as String
    }

    /**
     * Built-in minimal SQL formatter as fallback.
     * Handles basic keyword capitalization, newlines, and indentation.
     */
    fun formatBuiltin(sql: String, indent: String = "    "): String {
        var result = sql.trim()

        // Normalize whitespace
        result = result.replace(Regex("\\s+"), " ")

        // Add newlines before major clauses
        val majorClauses = listOf(
            "SELECT", "FROM", "WHERE", "GROUP BY", "HAVING", "ORDER BY",
            "LIMIT", "UNION", "INTERSECT", "EXCEPT",
            "INNER JOIN", "LEFT JOIN", "RIGHT JOIN", "FULL JOIN", "CROSS JOIN",
            "LEFT OUTER JOIN", "RIGHT OUTER JOIN", "FULL OUTER JOIN",
            "JOIN", "INSERT INTO", "INSERT OVERWRITE",
            "CREATE TABLE", "CREATE VIEW", "CREATE DATABASE",
            "DROP TABLE", "ALTER TABLE", "SET", "PARTITION BY",
            "DISTRIBUTE BY", "SORT BY", "CLUSTER BY",
            "LATERAL VIEW"
        )

        majorClauses.forEach { clause ->
            result = result.replace(
                Regex("\\b$clause\\b", RegexOption.IGNORE_CASE),
                "\n$clause"
            )
        }

        // Indent continuation lines
        val lines = result.split("\n").map { it.trim() }
        val sb = StringBuilder()
        var indentLevel = 0

        lines.forEachIndexed { i, line ->
            if (line.isEmpty()) return@forEachIndexed
            val upperLine = line.uppercase()

            // Decrease indent for closing keywords
            if (upperLine.startsWith("END") || upperLine.startsWith(")")) {
                indentLevel = maxOf(0, indentLevel - 1)
            }

            // Top-level clauses get no indent; sub-clauses get one indent
            val isTopLevel = majorClauses.any { upperLine.startsWith(it) }
            if (isTopLevel) {
                sb.append(line.uppercase().let { uppercasedLine ->
                    // Uppercase keywords, preserve identifiers — simplified approach
                    uppercasedLine
                })
                sb.append("\n")
            } else {
                sb.append(indent)
                sb.append(line)
                sb.append("\n")
            }

            // Increase indent after opening keywords
            if (upperLine.endsWith("(") ||
                upperLine.startsWith("CASE") ||
                upperLine.startsWith("WITH")) {
                indentLevel++
            }
        }

        return sb.toString().trim()
    }

    /**
     * Format only selected SQL fragment.
     */
    fun formatSelection(selectedText: String, dialect: String = "sql"): String {
        // Detect if the selection is a complete statement or a fragment
        val trimmed = selectedText.trim()
        return format(trimmed, dialect)
    }
}
