package com.github.bigdatasql.reference

import com.github.bigdatasql.BigDataSqlIcons
import com.github.bigdatasql.dialect.flink.FlinkSqlLanguage
import com.github.bigdatasql.dialect.hive.HiveSqlLanguage
import com.github.bigdatasql.dialect.spark.SparkSqlLanguage
import com.intellij.lang.findUsages.FindUsagesProvider
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiNamedElement

/**
 * Find Usages support for BigData SQL identifiers (CTEs, aliases).
 * Enables Ctrl+F7 "Find Usages" in the IDE.
 */
class BigDataSqlFindUsagesProvider : FindUsagesProvider {

    override fun canFindUsagesFor(psiElement: PsiElement): Boolean {
        return psiElement.language in listOf(
            HiveSqlLanguage.INSTANCE,
            SparkSqlLanguage.INSTANCE,
            FlinkSqlLanguage.INSTANCE
        )
    }

    override fun getHelpId(psiElement: PsiElement): String? = null

    override fun getType(element: PsiElement): String {
        val text = element.text
        val sqlText = element.containingFile?.text ?: return "identifier"
        val cteNames = BigDataSqlReferenceContributor.extractCteNames(sqlText)
        return when {
            text in cteNames -> "CTE"
            else -> "alias"
        }
    }

    override fun getDescriptiveName(element: PsiElement): String = element.text

    override fun getNodeText(element: PsiElement, useFullName: Boolean): String = element.text

    override fun getWordsScanner() = null  // Use default word scanner
}
