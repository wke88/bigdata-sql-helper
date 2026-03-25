package com.github.bigdatasql.visualize

import java.awt.Color

/**
 * Represents a single node in the SQL execution plan tree.
 */
data class ExplainPlanNode(
    val operatorName: String,
    val details: String = "",
    var parent: ExplainPlanNode? = null,
    val children: MutableList<ExplainPlanNode> = mutableListOf()
) {
    fun addChild(child: ExplainPlanNode) {
        child.parent = this
        children.add(child)
    }

    val isScanOp: Boolean get() = operatorName.contains(Regex("Scan|FileScan|LogicalRelation|TableScan", RegexOption.IGNORE_CASE))
    val isJoinOp: Boolean get() = operatorName.contains(Regex("Join|BroadcastHash|SortMerge", RegexOption.IGNORE_CASE))
    val isAggOp: Boolean get() = operatorName.contains(Regex("Aggregate|HashAggregate|Sort", RegexOption.IGNORE_CASE))
    val isExchangeOp: Boolean get() = operatorName.contains(Regex("Exchange|Shuffle", RegexOption.IGNORE_CASE))

    val nodeColor: Color get() = when {
        isScanOp -> Color(180, 230, 180)       // green: scan
        isJoinOp -> Color(180, 200, 240)       // blue: join
        isAggOp  -> Color(255, 220, 150)       // orange: aggregate
        isExchangeOp -> Color(240, 180, 180)   // red: expensive shuffle
        else -> Color(230, 230, 230)            // gray: general
    }

    val shortName: String get() {
        return operatorName
            .replace(Regex("\\([^)]*\\)"), "")   // remove parenthetical details
            .trim()
            .take(30)
    }
}
