package com.github.bigdatasql.psi

import com.github.bigdatasql.dialect.flink.FlinkSqlLanguage
import com.github.bigdatasql.dialect.hive.HiveSqlLanguage
import com.github.bigdatasql.dialect.spark.SparkSqlLanguage
import com.intellij.lang.Language
import com.intellij.psi.tree.IElementType

/**
 * Token element types for BigData SQL languages.
 * ANTLR4 tokens are mapped to these element types via antlr4-intellij-adaptor.
 */
class BigDataSqlTokenType(debugName: String, language: Language) :
    IElementType(debugName, language) {

    override fun toString() = "BigDataSqlTokenType.${super.toString()}"
}

/**
 * Pre-defined token types shared across dialects
 */
object HiveSqlTokenTypes {
    @JvmField val LINE_COMMENT = BigDataSqlTokenType("LINE_COMMENT", HiveSqlLanguage.INSTANCE)
    @JvmField val BLOCK_COMMENT = BigDataSqlTokenType("BLOCK_COMMENT", HiveSqlLanguage.INSTANCE)
}

object SparkSqlTokenTypes {
    @JvmField val LINE_COMMENT = BigDataSqlTokenType("LINE_COMMENT", SparkSqlLanguage.INSTANCE)
    @JvmField val BLOCK_COMMENT = BigDataSqlTokenType("BLOCK_COMMENT", SparkSqlLanguage.INSTANCE)
}

object FlinkSqlTokenTypes {
    @JvmField val LINE_COMMENT = BigDataSqlTokenType("LINE_COMMENT", FlinkSqlLanguage.INSTANCE)
    @JvmField val BLOCK_COMMENT = BigDataSqlTokenType("BLOCK_COMMENT", FlinkSqlLanguage.INSTANCE)
}
