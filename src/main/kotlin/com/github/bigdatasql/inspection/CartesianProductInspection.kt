package com.github.bigdatasql.inspection

import com.github.bigdatasql.psi.BigDataSqlFile
import com.intellij.codeInspection.*
import com.intellij.psi.PsiElementVisitor
import com.intellij.psi.PsiFile

/**
 * Inspection: Detects potential Cartesian Products (cross joins without ON condition).
 *
 * Example: SELECT * FROM a, b  ← implicit cross join
 */
class CartesianProductInspection : LocalInspectionTool() {

    override fun getDisplayName() = "Implicit cartesian product (cross join)"
    override fun getGroupDisplayName() = "BigData SQL"
    override fun getShortName() = "BigDataSqlCartesianProduct"

    override fun buildVisitor(holder: ProblemsHolder, isOnTheFly: Boolean): PsiElementVisitor {
        return object : PsiElementVisitor() {
            override fun visitFile(file: PsiFile) {
                if (file !is BigDataSqlFile) return
                checkForCartesianProduct(file.text, file, holder)
            }
        }
    }

    private fun checkForCartesianProduct(sql: String, file: PsiFile, holder: ProblemsHolder) {
        // Detect comma-separated tables in FROM without JOIN...ON
        // Pattern: FROM table1, table2 (without explicit join)
        val fromPattern = Regex(
            """(?i)\bFROM\s+(\w+(?:\.\w+)?(?:\s+(?:AS\s+)?\w+)?)\s*,\s*(\w+(?:\.\w+)?)""",
            RegexOption.IGNORE_CASE
        )

        fromPattern.findAll(sql).forEach { match ->
            val element = file.findElementAt(match.range.first) ?: return@forEach
            holder.registerProblem(
                element,
                "Implicit Cartesian product detected: '${match.groupValues[1].trim()} , ${match.groupValues[2].trim()}'. " +
                        "Use explicit JOIN with ON condition to avoid full cross join.",
                ProblemHighlightType.GENERIC_ERROR_OR_WARNING
            )
        }

        // Detect CROSS JOIN without usage note
        val crossJoinPattern = Regex("""(?i)\bCROSS\s+JOIN\b""")
        crossJoinPattern.findAll(sql).forEach { match ->
            val element = file.findElementAt(match.range.first) ?: return@forEach
            holder.registerProblem(
                element,
                "CROSS JOIN will produce a Cartesian product. Ensure this is intentional.",
                ProblemHighlightType.WEAK_WARNING
            )
        }
    }
}

/**
 * Inspection: Warns about SELECT * usage.
 */
class SelectStarInspection : LocalInspectionTool() {

    override fun getDisplayName() = "SELECT * usage"
    override fun getGroupDisplayName() = "BigData SQL"
    override fun getShortName() = "BigDataSqlSelectStar"

    override fun buildVisitor(holder: ProblemsHolder, isOnTheFly: Boolean): PsiElementVisitor {
        return object : PsiElementVisitor() {
            override fun visitFile(file: PsiFile) {
                if (file !is BigDataSqlFile) return
                checkForSelectStar(file.text, file, holder)
            }
        }
    }

    private fun checkForSelectStar(sql: String, file: PsiFile, holder: ProblemsHolder) {
        // Pattern: SELECT * or SELECT t.*
        val pattern = Regex("""(?i)\bSELECT\s+(?:\w+\s*\.\s*)?\*""")
        pattern.findAll(sql).forEach { match ->
            // Skip EXPLAIN statements and COUNT(*)
            val context = sql.substring(maxOf(0, match.range.first - 20), match.range.first)
            if (context.contains(Regex("\\bCOUNT\\s*\\(", RegexOption.IGNORE_CASE))) return@forEach

            val element = file.findElementAt(match.range.last) ?: return@forEach
            holder.registerProblem(
                element,
                "Avoid SELECT * in production queries: it prevents column pruning and may impact performance. Specify explicit column names.",
                ProblemHighlightType.WEAK_WARNING
            )
        }
    }
}

/**
 * Inspection: Detects undefined column references (when schema is loaded).
 */
class UndefinedColumnInspection : LocalInspectionTool() {

    override fun getDisplayName() = "Undefined column reference"
    override fun getGroupDisplayName() = "BigData SQL"
    override fun getShortName() = "BigDataSqlUndefinedColumn"

    override fun buildVisitor(holder: ProblemsHolder, isOnTheFly: Boolean): PsiElementVisitor {
        return object : PsiElementVisitor() {
            override fun visitFile(file: PsiFile) {
                if (file !is BigDataSqlFile) return
                // Only run if metadata service has tables loaded
                val metadataService = file.project.getService(
                    com.github.bigdatasql.metadata.MetadataService::class.java
                ) ?: return
                if (!metadataService.isLoaded()) return

                checkForUndefinedColumns(file.text, file, holder, metadataService)
            }
        }
    }

    private fun checkForUndefinedColumns(
        sql: String,
        file: PsiFile,
        holder: ProblemsHolder,
        metadataService: com.github.bigdatasql.metadata.MetadataService
    ) {
        // Extract referenced tables and their aliases
        val tableAliases = extractTableAliases(sql)

        // Find column references like alias.column_name
        val columnRefPattern = Regex("""(\w+)\.(\w+)""")
        columnRefPattern.findAll(sql).forEach { match ->
            val qualifier = match.groupValues[1]
            val columnName = match.groupValues[2]

            // Resolve alias to table name
            val tableName = tableAliases[qualifier.lowercase()] ?: qualifier.lowercase()
            val table = metadataService.getTable(tableName) ?: return@forEach

            // Check if column exists
            val columnExists = table.columns.any { it.name.equals(columnName, ignoreCase = true) }
            if (!columnExists) {
                val element = file.findElementAt(match.groups[2]!!.range.first) ?: return@forEach
                holder.registerProblem(
                    element,
                    "Column '${columnName}' not found in table '${table.name}'.",
                    ProblemHighlightType.GENERIC_ERROR_OR_WARNING
                )
            }
        }
    }

    private fun extractTableAliases(sql: String): Map<String, String> {
        val aliases = mutableMapOf<String, String>()
        val pattern = Regex("""(?i)(?:FROM|JOIN)\s+(\w+(?:\.\w+)?)\s+(?:AS\s+)?(\w+)""")
        pattern.findAll(sql).forEach {
            val tableName = it.groupValues[1].substringAfterLast('.').lowercase()
            val alias = it.groupValues[2].lowercase()
            aliases[alias] = tableName
        }
        return aliases
    }
}
