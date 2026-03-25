package com.github.bigdatasql.dialect.spark

import com.github.bigdatasql.BigDataSqlIcons
import com.intellij.openapi.fileTypes.LanguageFileType
import javax.swing.Icon

class SparkSqlFileType private constructor() : LanguageFileType(SparkSqlLanguage.INSTANCE) {
    companion object {
        @JvmField
        val INSTANCE = SparkSqlFileType()
    }

    override fun getName() = "SparkSQL"
    override fun getDescription() = "Spark SQL file"
    override fun getDefaultExtension() = "ssql"
    override fun getIcon(): Icon = BigDataSqlIcons.SPARK_FILE
}
