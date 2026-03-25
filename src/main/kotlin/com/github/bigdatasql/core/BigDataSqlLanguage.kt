package com.github.bigdatasql.core

import com.intellij.lang.Language

/**
 * Base language class for all BigData SQL dialects.
 * Hive/Spark/Flink each extend this with their own Language instance.
 */
abstract class BigDataSqlLanguage protected constructor(
    id: String,
    vararg mimeTypes: String
) : Language(id, *mimeTypes) {

    companion object {
        /** Shared MIME type prefix */
        const val MIME_PREFIX = "text/x-bigdata-"
    }
}
