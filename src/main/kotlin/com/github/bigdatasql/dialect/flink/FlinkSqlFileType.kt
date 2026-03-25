package com.github.bigdatasql.dialect.flink

import com.github.bigdatasql.BigDataSqlIcons
import com.intellij.openapi.fileTypes.LanguageFileType
import javax.swing.Icon

class FlinkSqlFileType private constructor() : LanguageFileType(FlinkSqlLanguage.INSTANCE) {
    companion object {
        @JvmField
        val INSTANCE = FlinkSqlFileType()
    }

    override fun getName() = "FlinkSQL"
    override fun getDescription() = "Flink SQL file"
    override fun getDefaultExtension() = "fsql"
    override fun getIcon(): Icon = BigDataSqlIcons.FLINK_FILE
}
