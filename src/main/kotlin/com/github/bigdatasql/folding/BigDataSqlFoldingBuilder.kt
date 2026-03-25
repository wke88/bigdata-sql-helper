package com.github.bigdatasql.folding

import com.github.bigdatasql.psi.BigDataSqlFile
import com.intellij.lang.ASTNode
import com.intellij.lang.folding.FoldingBuilderEx
import com.intellij.lang.folding.FoldingDescriptor
import com.intellij.openapi.editor.Document
import com.intellij.openapi.util.TextRange
import com.intellij.psi.PsiElement

/**
 * Code folding for BigData SQL files.
 * Folds:
 * - WITH CTE blocks: WITH cte AS (...)  → WITH cte AS (...)
 * - Subqueries in FROM: (SELECT ...) → (SELECT ...)
 * - Block comments: /* ... */ → /* ... */
 */
class BigDataSqlFoldingBuilder : FoldingBuilderEx() {

    override fun buildFoldRegions(root: PsiElement, document: Document, quick: Boolean): Array<FoldingDescriptor> {
        if (root !is BigDataSqlFile) return FoldingDescriptor.EMPTY

        val descriptors = mutableListOf<FoldingDescriptor>()
        val text = root.text

        // Fold CTE bodies: WITH name AS ( ... )
        foldCteBlocks(text, root.node, descriptors, document)

        // Fold subqueries in FROM
        foldSubqueries(text, root.node, descriptors, document)

        // Fold block comments
        foldBlockComments(text, root.node, descriptors)

        return descriptors.toTypedArray()
    }

    override fun getPlaceholderText(node: ASTNode): String {
        val text = node.text
        return when {
            text.startsWith("/*") -> "/* ... */"
            text.startsWith("(") -> "( ... )"
            else -> "..."
        }
    }

    override fun isCollapsedByDefault(node: ASTNode): Boolean = false

    private fun foldCteBlocks(
        sql: String, root: ASTNode,
        descriptors: MutableList<FoldingDescriptor>,
        document: Document
    ) {
        // WITH name AS (...) — find the parentheses bounds
        val ctePattern = Regex("""(?i)\b(?:WITH|,)\s+\w+\s+AS\s*(\()""", RegexOption.MULTILINE)
        ctePattern.findAll(sql).forEach { match ->
            val openParen = match.groups[1]!!.range.first
            val closeParen = findMatchingParen(sql, openParen)
            if (closeParen > openParen + 20) { // Only fold if content is substantial
                val range = TextRange(openParen, closeParen + 1)
                if (range.endOffset <= sql.length) {
                    descriptors.add(FoldingDescriptor(root, range))
                }
            }
        }
    }

    private fun foldSubqueries(
        sql: String, root: ASTNode,
        descriptors: MutableList<FoldingDescriptor>,
        document: Document
    ) {
        // FROM (...) alias — fold the subquery parentheses
        val subqueryPattern = Regex("""(?i)\bFROM\s+(\()""", RegexOption.MULTILINE)
        subqueryPattern.findAll(sql).forEach { match ->
            val openParen = match.groups[1]!!.range.first
            val closeParen = findMatchingParen(sql, openParen)
            if (closeParen > openParen + 30) {
                val range = TextRange(openParen, closeParen + 1)
                if (range.endOffset <= sql.length) {
                    descriptors.add(FoldingDescriptor(root, range))
                }
            }
        }
    }

    private fun foldBlockComments(
        sql: String, root: ASTNode,
        descriptors: MutableList<FoldingDescriptor>
    ) {
        val commentPattern = Regex("""/\*[\s\S]*?\*/""")
        commentPattern.findAll(sql).forEach { match ->
            if (match.value.contains('\n')) { // Only fold multi-line comments
                val range = TextRange(match.range.first, match.range.last + 1)
                if (range.endOffset <= sql.length) {
                    descriptors.add(FoldingDescriptor(root, range))
                }
            }
        }
    }

    /**
     * Finds the index of the closing parenthesis that matches the opening one at [openPos].
     * Correctly skips over single-quoted string literals to avoid false matches.
     *
     * @return the index of the matching `)`, or -1 if not found.
     */
    private fun findMatchingParen(text: String, openPos: Int): Int {
        var depth = 0
        var i = openPos
        while (i < text.length) {
            when (text[i]) {
                '(' -> depth++
                ')' -> {
                    depth--
                    if (depth == 0) return i
                }
                '\'' -> {
                    // Skip over single-quoted string literal — advance i past the closing quote
                    i++
                    while (i < text.length && text[i] != '\'') {
                        if (text[i] == '\\') i++ // skip escaped char
                        i++
                    }
                    // i is now on the closing quote; the loop's i++ at the end will move past it
                }
                '"' -> {
                    // Skip over double-quoted identifier / string literal
                    i++
                    while (i < text.length && text[i] != '"') {
                        if (text[i] == '\\') i++
                        i++
                    }
                }
            }
            i++
        }
        return -1
    }
}
