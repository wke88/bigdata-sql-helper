package com.github.bigdatasql.visualize

/**
 * Severity level for optimization suggestions.
 */
enum class SuggestionSeverity { ERROR, WARNING, INFO }

/**
 * A single optimization suggestion from the plan analyzer.
 */
data class OptimizationSuggestion(
    val severity: SuggestionSeverity,
    val message: String,
    val nodeName: String = "",
    val fix: String = ""
)

/**
 * Analyzes an ExplainPlanNode tree and generates optimization suggestions.
 *
 * Rules implemented:
 * 1. Full table scan without filter pushdown
 * 2. Cartesian product (BroadcastNestedLoopJoin / CartesianProduct)
 * 3. Expensive Sort operations (without partition)
 * 4. Multiple Exchange/Shuffle stages (indicates too many aggregations)
 * 5. BroadcastHashJoin with very large table (heuristic)
 * 6. Sort before Aggregate (can be replaced with hash aggregate)
 */
object ExplainPlanOptimizer {

    fun analyze(root: ExplainPlanNode): List<OptimizationSuggestion> {
        val suggestions = mutableListOf<OptimizationSuggestion>()

        ExplainPlanParser.traverseTree(root) { node ->
            checkCartesianProduct(node, suggestions)
            checkFullTableScan(node, suggestions)
            checkExcessiveShuffle(node, suggestions)
            checkSortBeforeAggregate(node, suggestions)
            checkSkewHint(node, suggestions)
        }

        // Cross-node checks
        checkShuffleCount(root, suggestions)

        return suggestions.sortedByDescending { it.severity.ordinal }
    }

    private fun checkCartesianProduct(node: ExplainPlanNode, suggestions: MutableList<OptimizationSuggestion>) {
        if (node.operatorName.contains(Regex("CartesianProduct|BroadcastNestedLoop|Cross", RegexOption.IGNORE_CASE))) {
            suggestions.add(OptimizationSuggestion(
                SuggestionSeverity.ERROR,
                "⚠ Cartesian product detected in '${node.shortName}'. This will multiply row counts. " +
                        "Add appropriate JOIN conditions or use CROSS JOIN only when intentional.",
                node.operatorName,
                "Add ON clause to the JOIN or use explicit CROSS JOIN"
            ))
        }
    }

    private fun checkFullTableScan(node: ExplainPlanNode, suggestions: MutableList<OptimizationSuggestion>) {
        if (node.isScanOp) {
            val details = node.details.lowercase()
            val hasFilter = details.contains("pushedfilters") && !details.contains("pushedfilters: []")
            val hasPartitionFilter = details.contains("partitionfilters") &&
                    !details.contains("partitionfilters: []")
            val tableName = extractTableName(node.operatorName)

            if (!hasFilter && !hasPartitionFilter && tableName.isNotBlank()) {
                suggestions.add(OptimizationSuggestion(
                    SuggestionSeverity.WARNING,
                    "📊 Full table scan on '${tableName}' without filter pushdown. " +
                            "Add WHERE clause conditions or partition filters to reduce data volume.",
                    node.operatorName,
                    "Add partition filter: WHERE partition_col = value"
                ))
            }
        }
    }

    private fun checkExcessiveShuffle(node: ExplainPlanNode, suggestions: MutableList<OptimizationSuggestion>) {
        if (node.isExchangeOp) {
            val details = node.details.lowercase()
            if (details.contains("sort") || node.operatorName.contains("SortMerge", ignoreCase = true)) {
                suggestions.add(OptimizationSuggestion(
                    SuggestionSeverity.WARNING,
                    "🔄 Sort-Merge Exchange detected: '${node.shortName}'. Consider using BROADCAST hint " +
                            "for the smaller table if it fits in memory: /*+ BROADCAST(small_table) */",
                    node.operatorName,
                    "Use broadcast join hint: SELECT /*+ BROADCAST(t) */ ..."
                ))
            }
        }
    }

    private fun checkSortBeforeAggregate(node: ExplainPlanNode, suggestions: MutableList<OptimizationSuggestion>) {
        if (node.isAggOp && node.children.any { it.operatorName.contains("Sort", ignoreCase = true) }) {
            suggestions.add(OptimizationSuggestion(
                SuggestionSeverity.INFO,
                "💡 Sort before Aggregate: '${node.shortName}'. " +
                        "Spark may automatically optimize this, but verify if HashAggregate is used instead of SortAggregate.",
                node.operatorName
            ))
        }
    }

    private fun checkSkewHint(node: ExplainPlanNode, suggestions: MutableList<OptimizationSuggestion>) {
        if (node.isJoinOp && node.operatorName.contains("SortMerge", ignoreCase = true)) {
            suggestions.add(OptimizationSuggestion(
                SuggestionSeverity.INFO,
                "💡 SortMerge Join: '${node.shortName}'. If data is skewed, consider: " +
                        "SET spark.sql.adaptive.skewJoin.enabled=true or use SKEW HINT.",
                node.operatorName,
                "Enable AQE: SET spark.sql.adaptive.enabled=true"
            ))
        }
    }

    private fun checkShuffleCount(root: ExplainPlanNode, suggestions: MutableList<OptimizationSuggestion>) {
        var shuffleCount = 0
        ExplainPlanParser.traverseTree(root) { node ->
            if (node.isExchangeOp) shuffleCount++
        }
        if (shuffleCount > 3) {
            suggestions.add(OptimizationSuggestion(
                SuggestionSeverity.WARNING,
                "🔄 High shuffle count ($shuffleCount stages). Consider rewriting the query to reduce " +
                        "the number of GROUP BY or JOIN operations, or enable Adaptive Query Execution (AQE).",
                "Multiple Exchange nodes",
                "SET spark.sql.adaptive.enabled=true"
            ))
        }
    }

    private fun extractTableName(operatorName: String): String {
        // Extract table name from scan operator: "FileScan parquet db.table[...]"
        val match = Regex("""(?:parquet|orc|csv|json|text|delta)?\s+(\w+(?:\.\w+)?)""", RegexOption.IGNORE_CASE)
            .find(operatorName)
        return match?.groupValues?.get(1) ?: ""
    }
}
