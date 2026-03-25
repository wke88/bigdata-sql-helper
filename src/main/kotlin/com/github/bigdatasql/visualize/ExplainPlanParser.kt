package com.github.bigdatasql.visualize

/**
 * Parses EXPLAIN output from Spark and Flink into an ExplainPlanNode tree.
 */
object ExplainPlanParser {

    /**
     * Auto-detects dialect from the EXPLAIN output and parses accordingly.
     */
    fun parse(explainOutput: String): ExplainPlanNode? {
        val text = explainOutput.trim()
        return when {
            text.contains("== Physical Plan ==") || text.contains("== Analyzed Logical Plan ==") ->
                parseSparkExplain(text)
            text.contains("== Abstract Syntax Tree ==") ->
                parseSparkExplain(text)
            text.contains("Stream") || text.contains("DataStream") || text.contains("FlinkLogical") ->
                parseFlinkExplain(text)
            else -> parseIndentTree(text.lines())
        }
    }

    /**
     * Parse Spark EXPLAIN [EXTENDED] output.
     * Spark prints Physical Plan as an indented tree.
     */
    fun parseSparkExplain(text: String): ExplainPlanNode {
        val lines = text.lines()

        // Find physical plan section
        val physicalPlanStart = lines.indexOfFirst {
            it.contains("== Physical Plan ==", ignoreCase = true)
        }

        val planLines = if (physicalPlanStart >= 0) {
            lines.drop(physicalPlanStart + 1)
                .takeWhile { it.isNotBlank() || it.trim().startsWith("+") || it.trim().startsWith("|") }
                .filter { it.isNotBlank() }
        } else {
            lines.filter { it.isNotBlank() }
        }

        return parseIndentTree(planLines)
    }

    /**
     * Parse Flink EXPLAIN output.
     * Flink uses a different indentation format.
     */
    fun parseFlinkExplain(text: String): ExplainPlanNode {
        val lines = text.lines().filter { it.isNotBlank() }

        // Find the plan section (after "== Abstract Syntax Tree ==" or start)
        val planStart = lines.indexOfFirst {
            it.contains("== Optimized Physical Plan ==", ignoreCase = true) ||
            it.contains("== Optimized Execution Plan ==", ignoreCase = true) ||
            it.contains("== Physical Plan ==", ignoreCase = true)
        }

        val planLines = if (planStart >= 0) {
            lines.drop(planStart + 1).takeWhile { !it.startsWith("==") }
        } else {
            lines
        }

        return parseIndentTree(planLines)
    }

    /**
     * Generic indented tree parser.
     * Handles both Spark (leading spaces) and Flink (leading +---) formats.
     */
    fun parseIndentTree(lines: List<String>): ExplainPlanNode {
        val root = ExplainPlanNode("Query Plan")
        if (lines.isEmpty()) return root

        // Normalize lines: convert Spark "+-" and "|" style to pure indent
        val normalizedLines = lines.map { normalizeTreeLine(it) }
            .filter { it.second.isNotBlank() }

        val stack = ArrayDeque<Pair<ExplainPlanNode, Int>>()
        stack.addLast(root to -1)

        for ((indent, content) in normalizedLines) {
            val (operatorName, details) = splitOperatorDetails(content)
            val node = ExplainPlanNode(operatorName, details)

            // Pop nodes that are at same or deeper indent level
            while (stack.size > 1 && stack.last().second >= indent) {
                stack.removeLast()
            }

            stack.last().first.addChild(node)
            stack.addLast(node to indent)
        }

        // If root has single child, return that child as root
        return if (root.children.size == 1) root.children[0].also { it.parent = null }
        else root
    }

    /**
     * Normalize a tree line to (indent_level, content).
     * Handles: "   +- Filter ...", "   :  +- Scan ...", "  -> Project ..."
     */
    private fun normalizeTreeLine(line: String): Pair<Int, String> {
        // Remove Spark tree characters: "+- ", ":- ", ": ", "| "
        val cleaned = line
            .replace(Regex("^([ |:+]*)"), "")  // strip leading tree chars
            .replace(Regex("^\\+?-\\s*"), "")    // strip "+- "
            .trim()

        val indent = line.indexOfFirst { it != ' ' && it != '|' && it != ':' && it != '+' && it != '-' }
            .let { if (it < 0) 0 else it / 3 }  // normalize to level units

        return indent to cleaned
    }

    /**
     * Split "OperatorName [key=value, ...]" into name and details.
     */
    private fun splitOperatorDetails(content: String): Pair<String, String> {
        val bracketIdx = content.indexOfFirst { it == '[' || it == '(' }
        return if (bracketIdx > 0) {
            content.substring(0, bracketIdx).trim() to content.substring(bracketIdx)
        } else {
            val colonIdx = content.indexOf(':')
            if (colonIdx > 0 && colonIdx < 30) {
                content.substring(0, colonIdx).trim() to content.substring(colonIdx + 1).trim()
            } else {
                content to ""
            }
        }
    }

    /**
     * Traverse the tree in pre-order and call visitor for each node.
     */
    fun traverseTree(root: ExplainPlanNode, visitor: (ExplainPlanNode) -> Unit) {
        visitor(root)
        root.children.forEach { traverseTree(it, visitor) }
    }
}
