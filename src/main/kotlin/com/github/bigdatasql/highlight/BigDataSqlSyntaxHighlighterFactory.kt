package com.github.bigdatasql.highlight

import com.github.bigdatasql.antlr.FlinkSqlLexer
import com.github.bigdatasql.antlr.HiveSqlLexer
import com.github.bigdatasql.antlr.SparkSqlLexer
import com.github.bigdatasql.dialect.flink.FlinkSqlLanguage
import com.github.bigdatasql.dialect.hive.HiveSqlLanguage
import com.github.bigdatasql.dialect.spark.SparkSqlLanguage
import com.intellij.lang.Language
import com.intellij.openapi.fileTypes.SyntaxHighlighter
import com.intellij.openapi.fileTypes.SyntaxHighlighterFactory
import com.intellij.openapi.project.Project
import com.intellij.openapi.vfs.VirtualFile
import org.antlr.intellij.adaptor.lexer.ANTLRLexerAdaptor

/**
 * Factory that creates the appropriate SyntaxHighlighter based on language.
 * All three dialects share the same highlighter implementation,
 * but are backed by their respective ANTLR lexers.
 */
class BigDataSqlSyntaxHighlighterFactory : SyntaxHighlighterFactory() {

    override fun getSyntaxHighlighter(project: Project?, virtualFile: VirtualFile?): SyntaxHighlighter {
        // Determine language from file type
        val language = virtualFile?.let { vf ->
            when {
                vf.name.endsWith(".hql") || vf.name.endsWith(".hive") -> HiveSqlLanguage.INSTANCE
                vf.name.endsWith(".ssql") || vf.name.contains(".spark.sql") -> SparkSqlLanguage.INSTANCE
                vf.name.endsWith(".fsql") || vf.name.contains(".flink.sql") -> FlinkSqlLanguage.INSTANCE
                else -> HiveSqlLanguage.INSTANCE
            }
        } ?: HiveSqlLanguage.INSTANCE

        return createHighlighterForLanguage(language)
    }

    companion object {
        fun createHighlighterForLanguage(language: Language): BigDataSqlSyntaxHighlighter =
            when (language) {
                HiveSqlLanguage.INSTANCE -> BigDataSqlSyntaxHighlighter(
                    lexerProvider = { ANTLRLexerAdaptor(HiveSqlLanguage.INSTANCE, HiveSqlLexer(null)) },
                    keywordTokens = SqlTokenSets.HIVE_KEYWORDS,
                    commentTokens = SqlTokenSets.HIVE_COMMENTS,
                    stringTokens = SqlTokenSets.HIVE_STRINGS
                )
                SparkSqlLanguage.INSTANCE -> BigDataSqlSyntaxHighlighter(
                    lexerProvider = { ANTLRLexerAdaptor(SparkSqlLanguage.INSTANCE, SparkSqlLexer(null)) },
                    keywordTokens = SqlTokenSets.SPARK_KEYWORDS,
                    commentTokens = SqlTokenSets.SPARK_COMMENTS,
                    stringTokens = SqlTokenSets.SPARK_STRINGS
                )
                FlinkSqlLanguage.INSTANCE -> BigDataSqlSyntaxHighlighter(
                    lexerProvider = { ANTLRLexerAdaptor(FlinkSqlLanguage.INSTANCE, FlinkSqlLexer(null)) },
                    keywordTokens = SqlTokenSets.FLINK_KEYWORDS,
                    commentTokens = SqlTokenSets.FLINK_COMMENTS,
                    stringTokens = SqlTokenSets.FLINK_STRINGS
                )
                else -> BigDataSqlSyntaxHighlighter(
                    lexerProvider = { ANTLRLexerAdaptor(HiveSqlLanguage.INSTANCE, HiveSqlLexer(null)) },
                    keywordTokens = SqlTokenSets.HIVE_KEYWORDS,
                    commentTokens = SqlTokenSets.HIVE_COMMENTS,
                    stringTokens = SqlTokenSets.HIVE_STRINGS
                )
            }
    }
}
