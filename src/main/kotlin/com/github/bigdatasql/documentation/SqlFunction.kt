package com.github.bigdatasql.documentation

import com.google.gson.annotations.SerializedName

/**
 * Data model for a SQL built-in function.
 */
data class SqlFunction(
    val name: String,
    val signature: String,
    val description: String,
    @SerializedName("return_type") val returnType: String = "any",
    val parameters: List<FunctionParameter> = emptyList(),
    val examples: List<String> = emptyList(),
    val category: String = "general",
    val dialects: List<String> = listOf("hive", "spark", "flink")
)

data class FunctionParameter(
    val name: String,
    val type: String,
    val description: String,
    val optional: Boolean = false
)
