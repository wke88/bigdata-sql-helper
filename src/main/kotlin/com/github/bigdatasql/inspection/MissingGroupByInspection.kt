package com.github.bigdatasql.inspection

import com.github.bigdatasql.psi.BigDataSqlFile
import com.intellij.codeInspection.*
import com.intellij.codeInspection.util.IntentionFamilyName
import com.intellij.openapi.project.Project
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiElementVisitor
import com.intellij.psi.PsiFile

/**
 * Inspection: Detects aggregate functions used without a GROUP BY clause.
 *
 * Example problem:
 *   SELECT dept, COUNT(*), name FROM employees  ← 'name' is non-aggregated without GROUP BY
 */
class MissingGroupByInspection : LocalInspectionTool() {

    override fun getDisplayName() = "Missing GROUP BY column"
    override fun getGroupDisplayName() = "BigData SQL"
    override fun getShortName() = "BigDataSqlMissingGroupBy"

    override fun buildVisitor(holder: ProblemsHolder, isOnTheFly: Boolean): PsiElementVisitor {
        return object : PsiElementVisitor() {
            override fun visitFile(file: PsiFile) {
                if (file !is BigDataSqlFile) return
                checkForMissingGroupBy(file.text, file, holder)
            }
        }
    }

    private fun checkForMissingGroupBy(sql: String, file: PsiFile, holder: ProblemsHolder) {
        // Find SELECT blocks that have aggregate functions but no GROUP BY
        val selectPattern = Regex(
            """(?i)\bSELECT\b(.*?)\bFROM\b""",
            setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE)
        )

        val aggregateFunctions = setOf("COUNT", "SUM", "AVG", "MAX", "MIN", "COLLECT_SET",
            "COLLECT_LIST", "STDDEV", "VARIANCE", "PERCENTILE")

        selectPattern.findAll(sql).forEach { match ->
            val selectClause = match.groupValues[1]
            val hasAggregate = aggregateFunctions.any { func ->
                selectClause.contains(Regex("\\b$func\\s*\\(", RegexOption.IGNORE_CASE))
            }

            if (hasAggregate) {
                // Check if there's a GROUP BY in the enclosing query
                val startPos = match.range.first
                val contextEnd = minOf(sql.length, match.range.last + 500)
                val context = sql.substring(startPos, contextEnd)

                val hasGroupBy = context.contains(Regex("\\bGROUP\\s+BY\\b", RegexOption.IGNORE_CASE))

                if (!hasGroupBy) {
                    // Find non-aggregate columns in SELECT
                    val columns = parseSelectColumns(selectClause)
                    val nonAggregateColumns = columns.filter { col ->
                        aggregateFunctions.none { func ->
                            col.contains(Regex("\\b$func\\s*\\(", RegexOption.IGNORE_CASE))
                        } && !col.trim().startsWith("*") && col.trim().isNotBlank()
                    }

                    if (nonAggregateColumns.isNotEmpty()) {
                        val element = file.findElementAt(match.groups[1]!!.range.first + 1) ?: return
                        holder.registerProblem(
                            element,
                            "Non-aggregated column '${nonAggregateColumns.first().trim()}' in SELECT with aggregate functions. Consider adding GROUP BY.",
                            ProblemHighlightType.GENERIC_ERROR_OR_WARNING,
                            AddGroupByFix(nonAggregateColumns.map { it.trim() })
                        )
                    }
                }
            }
        }
    }

    private fun parseSelectColumns(selectClause: String): List<String> {
        // Simple comma-split (ignores nested function calls — good enough for basic detection)
        return selectClause.split(",").map { it.trim() }
    }
}

/**
 * Quick Fix: Add suggested GROUP BY clause.
 */
class AddGroupByFix(private val columns: List<String>) : LocalQuickFix {

    override fun getFamilyName(): @IntentionFamilyName String = "Add GROUP BY clause"

    override fun getName() = "Add GROUP BY ${columns.joinToString(", ")}"

    override fun applyFix(project: Project, descriptor: ProblemDescriptor) {
        val element = descriptor.psiElement
        val file = element.containingFile
        val document = com.intellij.openapi.fileEditor.FileDocumentManager.getInstance()
            .getDocument(file.virtualFile) ?: return

        val text = document.text
        // Find the end of the current SELECT block and insert GROUP BY
        val insertPos = findGroupByInsertPosition(text, element.textOffset)
        if (insertPos > 0) {
            val groupByClause = "\nGROUP BY ${columns.joinToString(", ")}"
            com.intellij.openapi.command.WriteCommandAction.runWriteCommandAction(project) {
                document.insertString(insertPos, groupByClause)
            }
        }
    }

    private fun findGroupByInsertPosition(text: String, startOffset: Int): Int {
        // Find end of FROM clause — insert before ORDER BY / LIMIT / end
        val afterStart = text.substring(startOffset)
        val endMarkers = listOf("ORDER BY", "LIMIT", "HAVING", ";")
        val minEnd = endMarkers.mapNotNull { marker ->
            val idx = afterStart.indexOf(marker, ignoreCase = true)
            if (idx >= 0) idx else null
        }.minOrNull()
        return if (minEnd != null) startOffset + minEnd else -1
    }
}
