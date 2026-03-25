package com.github.bigdatasql.metadata

import com.google.gson.annotations.SerializedName

/**
 * Data models for the local JSON schema file.
 *
 * Example bigdata-schema.json:
 * {
 *   "databases": [{
 *     "name": "default",
 *     "tables": [{
 *       "name": "users",
 *       "comment": "User table",
 *       "columns": [
 *         {"name": "id", "type": "BIGINT", "comment": "Primary key"},
 *         {"name": "name", "type": "STRING", "comment": "Full name"}
 *       ]
 *     }]
 *   }]
 * }
 */
data class SchemaModel(
    val databases: List<DatabaseSchema> = emptyList()
)

data class DatabaseSchema(
    val name: String,
    val comment: String = "",
    val tables: List<TableSchema> = emptyList()
)

data class TableSchema(
    val name: String,
    val database: String = "default",
    val comment: String = "",
    val columns: List<ColumnSchema> = emptyList(),
    @SerializedName("partition_columns")
    val partitionColumns: List<ColumnSchema> = emptyList()
)

data class ColumnSchema(
    val name: String,
    val type: String,
    val comment: String = "",
    val nullable: Boolean = true
)
