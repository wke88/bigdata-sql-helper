package com.github.bigdatasql.dialect.flink

import com.github.bigdatasql.core.BigDataSqlLanguage

/**
 * Flink SQL language (files: .flink.sql, .fsql)
 */
class FlinkSqlLanguage private constructor() :
    BigDataSqlLanguage("FlinkSQL", "${MIME_PREFIX}flink") {

    companion object {
        @JvmField
        val INSTANCE = FlinkSqlLanguage()
    }
}
