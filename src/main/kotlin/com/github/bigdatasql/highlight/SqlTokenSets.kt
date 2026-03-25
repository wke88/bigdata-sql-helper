package com.github.bigdatasql.highlight

import com.github.bigdatasql.dialect.flink.FlinkSqlLanguage
import com.github.bigdatasql.dialect.hive.HiveSqlLanguage
import com.github.bigdatasql.dialect.spark.SparkSqlLanguage
import com.intellij.lang.Language
import com.intellij.psi.tree.TokenSet
import org.antlr.intellij.adaptor.lexer.PSIElementTypeFactory

/**
 * Token set definitions for all three SQL dialects.
 * Used by SyntaxHighlighter and ParserDefinition.
 */
object SqlTokenSets {

    // ========== Hive ==========
    val HIVE_COMMENTS: TokenSet by lazy {
        buildTokenSet(HiveSqlLanguage.INSTANCE, listOf("LINE_COMMENT", "BLOCK_COMMENT"))
    }
    val HIVE_STRINGS: TokenSet by lazy {
        buildTokenSet(HiveSqlLanguage.INSTANCE, listOf("StringLiteral"))
    }
    val HIVE_KEYWORDS: TokenSet by lazy {
        buildTokenSet(HiveSqlLanguage.INSTANCE, COMMON_KEYWORD_NAMES + HIVE_SPECIFIC_KEYWORDS)
    }
    val HIVE_FUNCTIONS: TokenSet by lazy {
        buildTokenSet(HiveSqlLanguage.INSTANCE, HIVE_FUNCTION_TOKEN_NAMES)
    }

    // ========== Spark ==========
    val SPARK_COMMENTS: TokenSet by lazy {
        buildTokenSet(SparkSqlLanguage.INSTANCE, listOf("LINE_COMMENT", "BLOCK_COMMENT"))
    }
    val SPARK_STRINGS: TokenSet by lazy {
        buildTokenSet(SparkSqlLanguage.INSTANCE, listOf("StringLiteral"))
    }
    val SPARK_KEYWORDS: TokenSet by lazy {
        buildTokenSet(SparkSqlLanguage.INSTANCE, COMMON_KEYWORD_NAMES + SPARK_SPECIFIC_KEYWORDS)
    }

    // ========== Flink ==========
    val FLINK_COMMENTS: TokenSet by lazy {
        buildTokenSet(FlinkSqlLanguage.INSTANCE, listOf("LINE_COMMENT", "BLOCK_COMMENT"))
    }
    val FLINK_STRINGS: TokenSet by lazy {
        buildTokenSet(FlinkSqlLanguage.INSTANCE, listOf("StringLiteral"))
    }
    val FLINK_KEYWORDS: TokenSet by lazy {
        buildTokenSet(FlinkSqlLanguage.INSTANCE, COMMON_KEYWORD_NAMES + FLINK_SPECIFIC_KEYWORDS)
    }

    // ========== Shared keyword names ==========
    private val COMMON_KEYWORD_NAMES = listOf(
        "KW_ALL", "KW_ALTER", "KW_AND", "KW_AS", "KW_ASC", "KW_BETWEEN", "KW_BY",
        "KW_CASE", "KW_CAST", "KW_CREATE", "KW_CROSS", "KW_CUBE",
        "KW_DATABASE", "KW_DATE", "KW_DEFAULT", "KW_DELETE", "KW_DESC", "KW_DESCRIBE",
        "KW_DISTINCT", "KW_DROP", "KW_ELSE", "KW_END", "KW_EXCEPT", "KW_EXISTS",
        "KW_EXPLAIN", "KW_FALSE", "KW_FILTER", "KW_FIRST", "KW_FOLLOWING",
        "KW_FROM", "KW_FULL", "KW_FUNCTION", "KW_GRANT", "KW_GROUP", "KW_GROUPING",
        "KW_HAVING", "KW_IF", "KW_IN", "KW_INNER", "KW_INSERT", "KW_INTO", "KW_IS",
        "KW_JOIN", "KW_LAST", "KW_LATERAL", "KW_LEFT", "KW_LIKE", "KW_LIMIT",
        "KW_MERGE", "KW_NOT", "KW_NULL", "KW_NULLS", "KW_OF", "KW_OFFSET",
        "KW_ON", "KW_ONLY", "KW_OR", "KW_ORDER", "KW_OUTER", "KW_OVER",
        "KW_OVERWRITE", "KW_PARTITION", "KW_PARTITIONED", "KW_PRECEDING",
        "KW_RANGE", "KW_RIGHT", "KW_ROLLUP", "KW_ROW", "KW_ROWS",
        "KW_SELECT", "KW_SEMI", "KW_SET", "KW_SHOW", "KW_TABLE", "KW_THEN",
        "KW_TIMESTAMP", "KW_TO", "KW_TRUE", "KW_TRUNCATE", "KW_UNION",
        "KW_UPDATE", "KW_USE", "KW_USING", "KW_VALUES", "KW_VIEW",
        "KW_WHEN", "KW_WHERE", "KW_WINDOW", "KW_WITH"
    )

    private val HIVE_SPECIFIC_KEYWORDS = listOf(
        "KW_CLUSTER", "KW_DISTRIBUTE", "KW_SORT",
        "KW_EXPLODE", "KW_POSEXPLODE", "KW_INLINE",
        "KW_TBLPROPERTIES", "KW_SERDE", "KW_SERDEPROPERTIES",
        "KW_STORED", "KW_TEXTFILE", "KW_ORC", "KW_PARQUET", "KW_AVRO",
        "KW_LATERAL", "KW_LOAD", "KW_LOCAL", "KW_INPATH"
    )

    private val SPARK_SPECIFIC_KEYWORDS = listOf(
        "KW_PIVOT", "KW_UNPIVOT", "KW_CACHE", "KW_UNCACHE",
        "KW_ANALYZE", "KW_COMPUTE", "KW_CATALOG", "KW_NAMESPACE",
        "KW_TRY_CAST", "KW_ILIKE", "KW_RLIKE", "KW_REGEXP",
        "KW_TBLPROPERTIES", "KW_SERDE", "KW_OPTIONS"
    )

    private val FLINK_SPECIFIC_KEYWORDS = listOf(
        "KW_WATERMARK", "KW_CURRENT_WATERMARK",
        "KW_METADATA", "KW_VIRTUAL", "KW_COMPUTED",
        "KW_TUMBLE", "KW_HOP", "KW_CUMULATE", "KW_SESSION",
        "KW_MATCH_RECOGNIZE", "KW_PATTERN", "KW_DEFINE",
        "KW_CATALOG", "KW_CATALOGS", "KW_CONNECTOR",
        "KW_TIMESTAMP_LTZ", "KW_ENFORCED",
        "KW_JAVA", "KW_SCALA", "KW_PYTHON", "KW_JAR"
    )

    private val HIVE_FUNCTION_TOKEN_NAMES = listOf(
        "KW_COALESCE"
    )

    private fun buildTokenSet(language: Language, tokenNames: List<String>): TokenSet {
        val types = PSIElementTypeFactory.getTokenIElementTypes(language)
        val matchingTypes = types.filter { it.toString() in tokenNames }
        return TokenSet.create(*matchingTypes.toTypedArray())
    }
}
