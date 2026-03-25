package com.github.bigdatasql.completion

import com.github.bigdatasql.dialect.flink.FlinkSqlLanguage
import com.github.bigdatasql.dialect.hive.HiveSqlLanguage
import com.github.bigdatasql.dialect.spark.SparkSqlLanguage
import com.intellij.patterns.PlatformPatterns
import com.intellij.codeInsight.completion.*
import com.intellij.lang.Language

/**
 * Main code completion contributor for all BigData SQL dialects.
 * Registers providers with explicit priority ordering:
 *   P1 (highest) = Keywords
 *   P2           = SQL Built-in Functions
 *   P3           = Table Names (from local schema)
 *   P4 (lowest)  = Column Names (from local schema)
 */
class BigDataSqlCompletionContributor : CompletionContributor() {

    init {
        // Keywords (highest priority — all positions)
        extend(
            CompletionType.BASIC,
            PlatformPatterns.psiElement(),
            KeywordCompletionProvider()
        )

        // Functions (shown after keywords)
        extend(
            CompletionType.BASIC,
            PlatformPatterns.psiElement(),
            FunctionCompletionProvider()
        )

        // Table names (only in FROM/JOIN/INTO context)
        extend(
            CompletionType.BASIC,
            PlatformPatterns.psiElement(),
            TableCompletionProvider()
        )

        // Column names (only when table/alias context can be determined)
        extend(
            CompletionType.BASIC,
            PlatformPatterns.psiElement(),
            ColumnCompletionProvider()
        )
    }
}
