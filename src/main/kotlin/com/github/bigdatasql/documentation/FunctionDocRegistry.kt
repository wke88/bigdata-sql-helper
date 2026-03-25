package com.github.bigdatasql.documentation

import com.github.bigdatasql.dialect.flink.FlinkSqlLanguage
import com.github.bigdatasql.dialect.hive.HiveSqlLanguage
import com.github.bigdatasql.dialect.spark.SparkSqlLanguage
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.intellij.lang.Language
import com.intellij.openapi.diagnostic.Logger

/**
 * Registry of SQL built-in functions for all three dialects.
 * Functions are loaded from JSON resource files at startup.
 */
object FunctionDocRegistry {

    private val LOG = Logger.getInstance(FunctionDocRegistry::class.java)
    private val gson = Gson()

    private val hiveFunctions: List<SqlFunction> by lazy { loadFunctions("hive") }
    private val sparkFunctions: List<SqlFunction> by lazy { loadFunctions("spark") }
    private val flinkFunctions: List<SqlFunction> by lazy { loadFunctions("flink") }

    private val hiveFunctionMap: Map<String, SqlFunction> by lazy {
        hiveFunctions.associateBy { it.name.lowercase() }
    }
    private val sparkFunctionMap: Map<String, SqlFunction> by lazy {
        sparkFunctions.associateBy { it.name.lowercase() }
    }
    private val flinkFunctionMap: Map<String, SqlFunction> by lazy {
        flinkFunctions.associateBy { it.name.lowercase() }
    }

    fun getFunctions(language: Language): List<SqlFunction> = when (language) {
        HiveSqlLanguage.INSTANCE -> hiveFunctions
        SparkSqlLanguage.INSTANCE -> sparkFunctions
        FlinkSqlLanguage.INSTANCE -> flinkFunctions
        else -> hiveFunctions
    }

    fun findFunction(name: String, language: Language): SqlFunction? {
        val map = when (language) {
            HiveSqlLanguage.INSTANCE -> hiveFunctionMap
            SparkSqlLanguage.INSTANCE -> sparkFunctionMap
            FlinkSqlLanguage.INSTANCE -> flinkFunctionMap
            else -> hiveFunctionMap
        }
        return map[name.lowercase()]
    }

    private fun loadFunctions(dialect: String): List<SqlFunction> {
        val resourcePath = "/documentation/$dialect-functions.json"
        return try {
            val json = FunctionDocRegistry::class.java
                .getResourceAsStream(resourcePath)
                ?.bufferedReader()
                ?.readText()
                ?: return getBuiltinFunctions(dialect)

            val type = object : TypeToken<List<SqlFunction>>() {}.type
            gson.fromJson(json, type)
        } catch (e: Exception) {
            LOG.warn("Failed to load function docs for $dialect: ${e.message}")
            getBuiltinFunctions(dialect)
        }
    }

    /**
     * Fallback built-in functions when JSON files are not available.
     */
    private fun getBuiltinFunctions(dialect: String): List<SqlFunction> = COMMON_FUNCTIONS + when (dialect) {
        "hive" -> HIVE_SPECIFIC_FUNCTIONS
        "spark" -> SPARK_SPECIFIC_FUNCTIONS
        "flink" -> FLINK_SPECIFIC_FUNCTIONS
        else -> emptyList()
    }

    private val COMMON_FUNCTIONS = listOf(
        SqlFunction("COUNT", "COUNT(expr)", "Returns the number of rows", "BIGINT",
            listOf(FunctionParameter("expr", "any", "Expression to count, or * for all rows")),
            listOf("SELECT COUNT(*) FROM table", "SELECT COUNT(DISTINCT col) FROM table"),
            "aggregate"),
        SqlFunction("SUM", "SUM(expr)", "Returns the sum of all values", "NUMERIC",
            listOf(FunctionParameter("expr", "numeric", "Numeric expression to sum")),
            listOf("SELECT SUM(amount) FROM orders"),
            "aggregate"),
        SqlFunction("AVG", "AVG(expr)", "Returns the average of all values", "DOUBLE",
            listOf(FunctionParameter("expr", "numeric", "Numeric expression to average")),
            listOf("SELECT AVG(price) FROM products"),
            "aggregate"),
        SqlFunction("MAX", "MAX(expr)", "Returns the maximum value", "same as input",
            listOf(FunctionParameter("expr", "any", "Expression to find maximum of")),
            listOf("SELECT MAX(created_at) FROM events"),
            "aggregate"),
        SqlFunction("MIN", "MIN(expr)", "Returns the minimum value", "same as input",
            listOf(FunctionParameter("expr", "any", "Expression to find minimum of")),
            listOf("SELECT MIN(price) FROM products"),
            "aggregate"),
        SqlFunction("COALESCE", "COALESCE(value1, value2, ...)", "Returns the first non-null value", "same as input",
            listOf(FunctionParameter("value1..N", "any", "Values to check in order")),
            listOf("SELECT COALESCE(nickname, name, 'Unknown') FROM users"),
            "conditional"),
        SqlFunction("CASE", "CASE WHEN condition THEN result [ELSE default] END",
            "Evaluates conditions and returns a value", "any", emptyList(),
            listOf("SELECT CASE WHEN age < 18 THEN 'minor' ELSE 'adult' END FROM users"),
            "conditional"),
        SqlFunction("CAST", "CAST(expr AS type)", "Converts a value to a different type", "specified type",
            listOf(FunctionParameter("expr", "any", "Expression to convert"),
                FunctionParameter("type", "type", "Target data type")),
            listOf("SELECT CAST(price AS DECIMAL(10,2)) FROM products"),
            "type_conversion"),
        SqlFunction("IF", "IF(condition, true_value, false_value)", "Returns value based on condition", "any",
            listOf(FunctionParameter("condition", "boolean", "Condition to evaluate"),
                FunctionParameter("true_value", "any", "Value if condition is true"),
                FunctionParameter("false_value", "any", "Value if condition is false")),
            listOf("SELECT IF(score > 60, 'pass', 'fail') FROM exams"),
            "conditional"),
        SqlFunction("NVL", "NVL(expr, replacement)", "Returns replacement if expr is null", "any",
            listOf(FunctionParameter("expr", "any", "Expression to check"),
                FunctionParameter("replacement", "any", "Value if expr is null")),
            listOf("SELECT NVL(email, 'no-email') FROM users"),
            "conditional"),
        SqlFunction("CONCAT", "CONCAT(str1, str2, ...)", "Concatenates strings", "STRING",
            listOf(FunctionParameter("str1..N", "string", "Strings to concatenate")),
            listOf("SELECT CONCAT(first_name, ' ', last_name) FROM users"),
            "string"),
        SqlFunction("SUBSTRING", "SUBSTRING(str, pos [, len])", "Returns substring", "STRING",
            listOf(FunctionParameter("str", "string", "Source string"),
                FunctionParameter("pos", "int", "Starting position (1-based)"),
                FunctionParameter("len", "int", "Length (optional)", true)),
            listOf("SELECT SUBSTRING(name, 1, 3) FROM users"),
            "string"),
        SqlFunction("TRIM", "TRIM([LEADING|TRAILING|BOTH] [chars FROM] str)", "Removes leading/trailing chars", "STRING",
            listOf(FunctionParameter("str", "string", "String to trim")),
            listOf("SELECT TRIM(name) FROM users"),
            "string"),
        SqlFunction("UPPER", "UPPER(str)", "Converts to uppercase", "STRING",
            listOf(FunctionParameter("str", "string", "String to convert")),
            listOf("SELECT UPPER(country_code) FROM users"),
            "string"),
        SqlFunction("LOWER", "LOWER(str)", "Converts to lowercase", "STRING",
            listOf(FunctionParameter("str", "string", "String to convert")),
            listOf("SELECT LOWER(email) FROM users"),
            "string"),
        SqlFunction("LENGTH", "LENGTH(str)", "Returns the length of a string", "INT",
            listOf(FunctionParameter("str", "string", "Input string")),
            listOf("SELECT LENGTH(description) FROM products"),
            "string"),
        SqlFunction("REGEXP_REPLACE", "REGEXP_REPLACE(str, pattern, replacement)", "Replaces regex matches", "STRING",
            listOf(FunctionParameter("str", "string", "Input string"),
                FunctionParameter("pattern", "string", "Regular expression pattern"),
                FunctionParameter("replacement", "string", "Replacement string")),
            listOf("SELECT REGEXP_REPLACE(phone, '[^0-9]', '') FROM contacts"),
            "string"),
        SqlFunction("DATE_FORMAT", "DATE_FORMAT(date, format)", "Formats a date as string", "STRING",
            listOf(FunctionParameter("date", "date/timestamp", "Date value"),
                FunctionParameter("format", "string", "Format pattern (e.g., 'yyyy-MM-dd')")),
            listOf("SELECT DATE_FORMAT(created_at, 'yyyy-MM-dd') FROM orders"),
            "datetime"),
        SqlFunction("DATEDIFF", "DATEDIFF(end_date, start_date)", "Returns difference in days", "INT",
            listOf(FunctionParameter("end_date", "date", "End date"),
                FunctionParameter("start_date", "date", "Start date")),
            listOf("SELECT DATEDIFF(end_date, start_date) AS days FROM projects"),
            "datetime"),
        SqlFunction("DATE_ADD", "DATE_ADD(date, days)", "Adds days to a date", "DATE",
            listOf(FunctionParameter("date", "date", "Start date"),
                FunctionParameter("days", "int", "Number of days to add")),
            listOf("SELECT DATE_ADD(created_at, 30) FROM subscriptions"),
            "datetime"),
        SqlFunction("ROW_NUMBER", "ROW_NUMBER() OVER (partition ORDER BY col)", "Assigns sequential row numbers", "INT",
            emptyList(),
            listOf("SELECT ROW_NUMBER() OVER (PARTITION BY dept ORDER BY salary DESC) FROM employees"),
            "window"),
        SqlFunction("RANK", "RANK() OVER (partition ORDER BY col)", "Assigns rank with gaps for ties", "INT",
            emptyList(),
            listOf("SELECT RANK() OVER (PARTITION BY dept ORDER BY salary DESC) FROM employees"),
            "window"),
        SqlFunction("DENSE_RANK", "DENSE_RANK() OVER (partition ORDER BY col)", "Assigns rank without gaps", "INT",
            emptyList(),
            listOf("SELECT DENSE_RANK() OVER (PARTITION BY dept ORDER BY salary DESC) FROM employees"),
            "window"),
        SqlFunction("LAG", "LAG(col, offset, default) OVER (partition ORDER BY col)", "Returns value from previous row", "any",
            listOf(FunctionParameter("col", "any", "Column to get"),
                FunctionParameter("offset", "int", "Number of rows back (default 1)", true),
                FunctionParameter("default", "any", "Default if no previous row", true)),
            listOf("SELECT LAG(revenue, 1, 0) OVER (ORDER BY month) AS prev_revenue FROM sales"),
            "window"),
        SqlFunction("LEAD", "LEAD(col, offset, default) OVER (partition ORDER BY col)", "Returns value from next row", "any",
            listOf(FunctionParameter("col", "any", "Column to get"),
                FunctionParameter("offset", "int", "Number of rows forward (default 1)", true),
                FunctionParameter("default", "any", "Default if no next row", true)),
            listOf("SELECT LEAD(revenue, 1, 0) OVER (ORDER BY month) AS next_revenue FROM sales"),
            "window"),
    )

    private val HIVE_SPECIFIC_FUNCTIONS = listOf(
        SqlFunction("EXPLODE", "EXPLODE(array_col)", "Expands an array into multiple rows", "T",
            listOf(FunctionParameter("array_col", "ARRAY<T>", "Array column to explode")),
            listOf("SELECT id, tag FROM my_table LATERAL VIEW EXPLODE(tags) t AS tag"),
            "hive_specific", listOf("hive")),
        SqlFunction("POSEXPLODE", "POSEXPLODE(array_col)", "Expands array into (pos, value) rows", "INT, T",
            listOf(FunctionParameter("array_col", "ARRAY<T>", "Array column to explode")),
            listOf("SELECT pos, tag FROM my_table LATERAL VIEW POSEXPLODE(tags) t AS pos, tag"),
            "hive_specific", listOf("hive")),
        SqlFunction("COLLECT_SET", "COLLECT_SET(col)", "Collects values into a set (no duplicates)", "ARRAY",
            listOf(FunctionParameter("col", "any", "Column to collect")),
            listOf("SELECT user_id, COLLECT_SET(tag) AS tags FROM user_tags GROUP BY user_id"),
            "aggregate", listOf("hive")),
        SqlFunction("COLLECT_LIST", "COLLECT_LIST(col)", "Collects values into a list (with duplicates)", "ARRAY",
            listOf(FunctionParameter("col", "any", "Column to collect")),
            listOf("SELECT user_id, COLLECT_LIST(event) AS events FROM user_events GROUP BY user_id"),
            "aggregate", listOf("hive")),
        SqlFunction("SIZE", "SIZE(col)", "Returns the size of array or map", "INT",
            listOf(FunctionParameter("col", "ARRAY|MAP", "Array or map to measure")),
            listOf("SELECT SIZE(tags) FROM articles WHERE SIZE(tags) > 3"),
            "collection", listOf("hive")),
        SqlFunction("MAP_KEYS", "MAP_KEYS(map_col)", "Returns array of map keys", "ARRAY<K>",
            listOf(FunctionParameter("map_col", "MAP<K,V>", "Map column")),
            listOf("SELECT MAP_KEYS(properties) FROM entities"),
            "collection", listOf("hive")),
        SqlFunction("MAP_VALUES", "MAP_VALUES(map_col)", "Returns array of map values", "ARRAY<V>",
            listOf(FunctionParameter("map_col", "MAP<K,V>", "Map column")),
            listOf("SELECT MAP_VALUES(properties) FROM entities"),
            "collection", listOf("hive")),
        SqlFunction("UNIX_TIMESTAMP", "UNIX_TIMESTAMP([date [, pattern]])", "Converts to Unix epoch seconds", "BIGINT",
            listOf(FunctionParameter("date", "string", "Date string or datetime (optional)", true),
                FunctionParameter("pattern", "string", "Date format pattern (optional)", true)),
            listOf("SELECT UNIX_TIMESTAMP('2024-01-01', 'yyyy-MM-dd')"),
            "datetime", listOf("hive")),
        SqlFunction("FROM_UNIXTIME", "FROM_UNIXTIME(unix_ts [, format])", "Converts Unix epoch to string", "STRING",
            listOf(FunctionParameter("unix_ts", "bigint", "Unix timestamp"),
                FunctionParameter("format", "string", "Output format (optional)", true)),
            listOf("SELECT FROM_UNIXTIME(1704067200, 'yyyy-MM-dd HH:mm:ss')"),
            "datetime", listOf("hive")),
    )

    private val SPARK_SPECIFIC_FUNCTIONS = listOf(
        SqlFunction("ARRAY_CONTAINS", "ARRAY_CONTAINS(array, value)", "Checks if array contains value", "BOOLEAN",
            listOf(FunctionParameter("array", "ARRAY", "Array to search"),
                FunctionParameter("value", "any", "Value to find")),
            listOf("SELECT * FROM t WHERE ARRAY_CONTAINS(tags, 'spark')"),
            "collection", listOf("spark")),
        SqlFunction("EXPLODE", "EXPLODE(array_col)", "Expands array/map into multiple rows", "T",
            listOf(FunctionParameter("array_col", "ARRAY<T>|MAP<K,V>", "Array or map to explode")),
            listOf("SELECT id, tag FROM tbl LATERAL VIEW EXPLODE(tags) AS tag"),
            "collection", listOf("spark")),
        SqlFunction("TRANSFORM", "TRANSFORM(array, func)", "Applies function to each element", "ARRAY<T>",
            listOf(FunctionParameter("array", "ARRAY", "Input array"),
                FunctionParameter("func", "lambda", "Lambda function")),
            listOf("SELECT TRANSFORM(prices, p -> p * 1.1) AS inflated FROM products"),
            "higher_order", listOf("spark")),
        SqlFunction("FILTER", "FILTER(array, func)", "Filters array elements by predicate", "ARRAY<T>",
            listOf(FunctionParameter("array", "ARRAY", "Input array"),
                FunctionParameter("func", "lambda", "Filter predicate")),
            listOf("SELECT FILTER(scores, s -> s >= 60) AS passing FROM exams"),
            "higher_order", listOf("spark")),
        SqlFunction("AGGREGATE", "AGGREGATE(array, start, merge [, finish])", "Aggregates array elements", "R",
            listOf(FunctionParameter("array", "ARRAY<T>", "Input array"),
                FunctionParameter("start", "R", "Initial accumulator value"),
                FunctionParameter("merge", "lambda", "Merge function"),
                FunctionParameter("finish", "lambda", "Finish function (optional)", true)),
            listOf("SELECT AGGREGATE(scores, 0, (acc, s) -> acc + s) AS total FROM exams"),
            "higher_order", listOf("spark")),
        SqlFunction("DATE_TRUNC", "DATE_TRUNC(unit, expr)", "Truncates date to specified unit", "TIMESTAMP",
            listOf(FunctionParameter("unit", "string", "'year','month','week','day','hour','minute','second'"),
                FunctionParameter("expr", "date/timestamp", "Expression to truncate")),
            listOf("SELECT DATE_TRUNC('month', event_time) AS month FROM events"),
            "datetime", listOf("spark")),
    )

    private val FLINK_SPECIFIC_FUNCTIONS = listOf(
        SqlFunction("TUMBLE", "TUMBLE(TABLE tbl, DESCRIPTOR(col), INTERVAL)",
            "Assigns rows to non-overlapping tumbling windows", "TABLE",
            listOf(FunctionParameter("tbl", "TABLE", "Input table"),
                FunctionParameter("col", "TIMESTAMP/TIMESTAMP_LTZ", "Time attribute column"),
                FunctionParameter("interval", "INTERVAL", "Window size")),
            listOf("SELECT window_start, COUNT(*) FROM TABLE(TUMBLE(TABLE events, DESCRIPTOR(event_time), INTERVAL '1' HOUR)) GROUP BY window_start"),
            "windowing", listOf("flink")),
        SqlFunction("HOP", "HOP(TABLE tbl, DESCRIPTOR(col), slide, size)",
            "Assigns rows to overlapping sliding windows", "TABLE",
            listOf(FunctionParameter("tbl", "TABLE", "Input table"),
                FunctionParameter("col", "TIMESTAMP/TIMESTAMP_LTZ", "Time attribute column"),
                FunctionParameter("slide", "INTERVAL", "Slide interval"),
                FunctionParameter("size", "INTERVAL", "Window size")),
            listOf("SELECT window_start, COUNT(*) FROM TABLE(HOP(TABLE events, DESCRIPTOR(ts), INTERVAL '5' MINUTE, INTERVAL '1' HOUR)) GROUP BY window_start"),
            "windowing", listOf("flink")),
        SqlFunction("CUMULATE", "CUMULATE(TABLE tbl, DESCRIPTOR(col), step, maxSize)",
            "Assigns rows to cumulating windows", "TABLE",
            listOf(FunctionParameter("tbl", "TABLE", "Input table"),
                FunctionParameter("col", "TIMESTAMP/TIMESTAMP_LTZ", "Time attribute column"),
                FunctionParameter("step", "INTERVAL", "Accumulation step"),
                FunctionParameter("maxSize", "INTERVAL", "Maximum window size")),
            listOf("SELECT window_end, SUM(amount) FROM TABLE(CUMULATE(TABLE orders, DESCRIPTOR(ts), INTERVAL '1' HOUR, INTERVAL '1' DAY)) GROUP BY window_end"),
            "windowing", listOf("flink")),
        SqlFunction("PROCTIME", "PROCTIME()", "Returns the current processing time", "TIMESTAMP_LTZ",
            emptyList(),
            listOf("CREATE TABLE t (... pt AS PROCTIME()) WITH (...)"),
            "time_attribute", listOf("flink")),
        SqlFunction("CURRENT_WATERMARK", "CURRENT_WATERMARK(rowtime_col)", "Returns the current watermark", "TIMESTAMP_LTZ",
            listOf(FunctionParameter("rowtime_col", "TIMESTAMP_LTZ", "Row time attribute column")),
            listOf("SELECT CURRENT_WATERMARK(event_time) FROM events"),
            "time_attribute", listOf("flink")),
        SqlFunction("TO_TIMESTAMP", "TO_TIMESTAMP(str [, format])", "Converts string to TIMESTAMP", "TIMESTAMP",
            listOf(FunctionParameter("str", "string", "Date/time string"),
                FunctionParameter("format", "string", "Format pattern (optional)", true)),
            listOf("SELECT TO_TIMESTAMP('2024-01-01 12:00:00') AS ts"),
            "type_conversion", listOf("flink")),
        SqlFunction("TO_TIMESTAMP_LTZ", "TO_TIMESTAMP_LTZ(numeric, precision)", "Converts epoch to TIMESTAMP_LTZ", "TIMESTAMP_LTZ",
            listOf(FunctionParameter("numeric", "bigint", "Epoch value"),
                FunctionParameter("precision", "int", "0 for seconds, 3 for milliseconds")),
            listOf("SELECT TO_TIMESTAMP_LTZ(1704067200000, 3) AS ts"),
            "type_conversion", listOf("flink")),
    )
}
