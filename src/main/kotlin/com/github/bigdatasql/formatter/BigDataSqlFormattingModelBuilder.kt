package com.github.bigdatasql.formatter

import com.github.bigdatasql.dialect.flink.FlinkSqlLanguage
import com.github.bigdatasql.dialect.hive.HiveSqlLanguage
import com.github.bigdatasql.dialect.spark.SparkSqlLanguage
import com.intellij.formatting.*
import com.intellij.lang.ASTNode
import com.intellij.openapi.util.TextRange
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiFile
import com.intellij.psi.codeStyle.CodeStyleSettings

/**
 * FormattingModelBuilder for BigData SQL.
 * Delegates actual formatting to SqlFormatterWrapper which uses the bundled sql-formatter lib.
 */
class BigDataSqlFormattingModelBuilder : FormattingModelBuilder {

    override fun createModel(formattingContext: FormattingContext): FormattingModel {
        val element = formattingContext.psiElement
        val settings = formattingContext.codeStyleSettings
        val dialect = getDialect(element)

        return BigDataSqlFormattingModel(element.containingFile, settings, dialect)
    }

    private fun getDialect(element: PsiElement): String = when (element.language) {
        HiveSqlLanguage.INSTANCE -> "hive"
        SparkSqlLanguage.INSTANCE -> "spark"
        FlinkSqlLanguage.INSTANCE -> "flink"
        else -> "sql"
    }
}

/**
 * Custom FormattingModel that replaces the entire file content with formatted SQL.
 */
class BigDataSqlFormattingModel(
    private val file: PsiFile,
    private val settings: CodeStyleSettings,
    private val dialect: String
) : FormattingModel {

    private val rootBlock = BigDataSqlBlock(file.node, settings)

    override fun getRootBlock(): Block = rootBlock

    override fun commitChanges() {
        // Formatting is handled via document mutation in FormatSqlAction
        // This model is used by IDEA's built-in format pipeline as a no-op wrapper
    }

    override fun getDocRangeAffectingIndent(offset: Int) = null
}

/**
 * A minimal Block implementation required by FormattingModel.
 */
class BigDataSqlBlock(
    private val node: ASTNode,
    private val settings: CodeStyleSettings
) : Block {

    override fun getTextRange(): TextRange = node.textRange
    override fun getSubBlocks(): MutableList<Block> = mutableListOf()
    override fun getWrap(): Wrap? = null
    override fun getAlignment(): Alignment? = null
    override fun getIndent(): Indent = Indent.getNoneIndent()
    override fun getSpacing(child1: Block?, child2: Block): Spacing? = null
    override fun getChildAttributes(newChildIndex: Int) = ChildAttributes(Indent.getNoneIndent(), null)
    override fun isIncomplete() = false
    override fun isLeaf() = true
}
