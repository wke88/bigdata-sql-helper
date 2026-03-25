package com.github.bigdatasql.dialect.spark

import com.github.bigdatasql.core.BigDataSqlLanguage

/**
 * Spark SQL language (files: .spark.sql, .ssql)
 */
class SparkSqlLanguage private constructor() :
    BigDataSqlLanguage("SparkSQL", "${MIME_PREFIX}spark") {

    companion object {
        @JvmField
        val INSTANCE = SparkSqlLanguage()
    }
}
