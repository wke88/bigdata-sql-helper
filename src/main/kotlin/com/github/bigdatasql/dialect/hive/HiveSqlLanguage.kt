package com.github.bigdatasql.dialect.hive

import com.github.bigdatasql.core.BigDataSqlLanguage

/**
 * Hive SQL language (files: .hql, .hive)
 */
class HiveSqlLanguage private constructor() :
    BigDataSqlLanguage("HiveSQL", "${MIME_PREFIX}hive") {

    companion object {
        @JvmField
        val INSTANCE = HiveSqlLanguage()
    }
}
