package com.github.bigdatasql.completion

import com.github.bigdatasql.BigDataSqlIcons
import com.github.bigdatasql.dialect.flink.FlinkSqlLanguage
import com.github.bigdatasql.dialect.hive.HiveSqlLanguage
import com.github.bigdatasql.dialect.spark.SparkSqlLanguage
import com.intellij.codeInsight.completion.*
import com.intellij.codeInsight.lookup.LookupElementBuilder
import com.intellij.util.ProcessingContext

/**
 * Provides keyword completions for all three SQL dialects.
 * Keywords are uppercase by default (configurable).
 */
class KeywordCompletionProvider : CompletionProvider<CompletionParameters>() {

    override fun addCompletions(
        parameters: CompletionParameters,
        context: ProcessingContext,
        result: CompletionResultSet
    ) {
        val language = parameters.position.language
        val keywords = getKeywordsForLanguage(language)

        val prefix = result.prefixMatcher.prefix.uppercase()

        keywords
            .filter { it.startsWith(prefix, ignoreCase = true) }
            .forEach { keyword ->
                result.addElement(
                    PrioritizedLookupElement.withPriority(
                        LookupElementBuilder.create(keyword)
                            .withIcon(BigDataSqlIcons.KEYWORD)
                            .withBoldness(true)
                            .withTypeText("keyword")
                            .withInsertHandler { ctx, _ ->
                                // Keywords are inserted uppercase
                                val doc = ctx.document
                                val start = ctx.startOffset
                                val end = ctx.tailOffset
                                doc.replaceString(start, end, keyword.uppercase())
                                ctx.editor.caretModel.moveToOffset(start + keyword.length)
                            },
                        KEYWORD_PRIORITY
                    )
                )
            }
    }

    companion object {
        const val KEYWORD_PRIORITY = 100.0

        private val HIVE_KEYWORDS = loadKeywords("hive")
        private val SPARK_KEYWORDS = loadKeywords("spark")
        private val FLINK_KEYWORDS = loadKeywords("flink")

        private fun loadKeywords(dialect: String): List<String> {
            val resourcePath = "/completion/$dialect-keywords.txt"
            return try {
                KeywordCompletionProvider::class.java
                    .getResourceAsStream(resourcePath)
                    ?.bufferedReader()
                    ?.readLines()
                    ?.filter { it.isNotBlank() && !it.startsWith("#") }
                    ?: getBuiltinKeywords(dialect)
            } catch (e: Exception) {
                getBuiltinKeywords(dialect)
            }
        }

        private fun getBuiltinKeywords(dialect: String): List<String> = when (dialect) {
            "hive" -> COMMON_KEYWORDS + listOf(
                "CLUSTER", "DISTRIBUTE", "SORT", "EXPLODE", "POSEXPLODE",
                "LATERAL", "TBLPROPERTIES", "SERDE", "STORED", "TEXTFILE",
                "ORC", "PARQUET", "AVRO", "LOAD", "INPATH", "OVERWRITE",
                "COALESCE", "COLLECT_SET", "COLLECT_LIST"
            )
            "spark" -> COMMON_KEYWORDS + listOf(
                "PIVOT", "UNPIVOT", "CACHE", "UNCACHE", "ANALYZE", "COMPUTE",
                "CATALOG", "NAMESPACE", "TRY_CAST", "ILIKE", "RLIKE",
                "DISTRIBUTE", "SORT", "OPTIONS", "USING", "LATERAL"
            )
            "flink" -> COMMON_KEYWORDS + listOf(
                "WATERMARK", "METADATA", "VIRTUAL", "TUMBLE", "HOP",
                "CUMULATE", "SESSION", "MATCH_RECOGNIZE", "PATTERN", "DEFINE",
                "CONNECTOR", "TIMESTAMP_LTZ", "ENFORCED", "DESCRIPTOR",
                "JAR", "JAVA", "SCALA", "PYTHON", "EMIT"
            )
            else -> COMMON_KEYWORDS
        }

        private val COMMON_KEYWORDS = listOf(
            "SELECT", "FROM", "WHERE", "JOIN", "INNER", "LEFT", "RIGHT", "FULL", "OUTER", "CROSS",
            "ON", "USING", "GROUP", "BY", "HAVING", "ORDER", "LIMIT", "OFFSET",
            "INSERT", "INTO", "OVERWRITE", "VALUES",
            "CREATE", "TABLE", "VIEW", "DATABASE", "DROP", "ALTER", "USE", "SHOW", "DESCRIBE",
            "WITH", "AS", "UNION", "INTERSECT", "EXCEPT", "ALL", "DISTINCT",
            "CASE", "WHEN", "THEN", "ELSE", "END",
            "AND", "OR", "NOT", "IN", "EXISTS", "BETWEEN", "LIKE", "IS", "NULL", "NULLS",
            "TRUE", "FALSE",
            "PARTITION", "PARTITIONED", "ASC", "DESC", "FIRST", "LAST",
            "OVER", "WINDOW", "ROWS", "RANGE", "UNBOUNDED", "PRECEDING", "FOLLOWING", "CURRENT",
            "ROW", "CAST", "IF", "COALESCE",
            "INT", "INTEGER", "BIGINT", "SMALLINT", "TINYINT", "FLOAT", "DOUBLE", "DECIMAL",
            "STRING", "VARCHAR", "CHAR", "BOOLEAN", "DATE", "TIMESTAMP", "BINARY",
            "ARRAY", "MAP", "STRUCT",
            "EXPLAIN", "SET", "TRUNCATE"
        )

        fun getKeywordsForLanguage(language: com.intellij.lang.Language): List<String> = when (language) {
            HiveSqlLanguage.INSTANCE -> HIVE_KEYWORDS
            SparkSqlLanguage.INSTANCE -> SPARK_KEYWORDS
            FlinkSqlLanguage.INSTANCE -> FLINK_KEYWORDS
            else -> COMMON_KEYWORDS
        }
    }
}
