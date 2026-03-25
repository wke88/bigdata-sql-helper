package com.github.bigdatasql.reference

import com.github.bigdatasql.psi.BigDataSqlFile
import com.intellij.openapi.util.TextRange
import com.intellij.psi.*
import com.intellij.psi.util.PsiTreeUtil

/**
 * Reference for CTE (Common Table Expression) names.
 * Resolves to the WITH clause definition of the CTE.
 *
 * Example: WITH my_cte AS (...) SELECT * FROM my_cte  ← reference here
 */
class CteReference(
    element: PsiElement,
    range: TextRange,
    private val cteName: String,
    private val file: BigDataSqlFile
) : PsiReferenceBase<PsiElement>(element, range) {

    override fun resolve(): PsiElement? {
        // Find the WITH clause that defines this CTE
        val sqlText = file.text
        val pattern = Regex("""(?i)\b(?:WITH|,)\s*(${Regex.escape(cteName)})\s+AS\s*\(""")
        val match = pattern.find(sqlText) ?: return null

        // Find the PSI element at that position
        return file.findElementAt(match.groups[1]!!.range.first)
            ?.let { PsiTreeUtil.getParentOfType(it, PsiNamedElement::class.java) ?: it }
    }

    override fun getVariants(): Array<Any> = emptyArray()

    override fun isSoft() = true  // Don't show "unresolved" error if CTE not found
}

/**
 * Reference for table aliases.
 * Example: FROM customers c  ← defines alias; WHERE c.id = 1  ← reference here
 */
class TableAliasReference(
    element: PsiElement,
    range: TextRange,
    private val alias: String,
    private val file: BigDataSqlFile
) : PsiReferenceBase<PsiElement>(element, range) {

    override fun resolve(): PsiElement? {
        val sqlText = file.text
        // Find the alias definition in FROM/JOIN clause
        val pattern = Regex("""(?i)(?:FROM|JOIN)\s+\w+(?:\.\w+)?\s+(?:AS\s+)?(${Regex.escape(alias)})""")
        val match = pattern.find(sqlText) ?: return null
        return file.findElementAt(match.groups[1]!!.range.first)
    }

    override fun getVariants(): Array<Any> = emptyArray()

    override fun isSoft() = true
}
