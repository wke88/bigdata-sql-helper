package com.github.bigdatasql.dialect.hive

import com.github.bigdatasql.BigDataSqlIcons
import com.intellij.openapi.fileTypes.LanguageFileType
import javax.swing.Icon

class HiveSqlFileType private constructor() : LanguageFileType(HiveSqlLanguage.INSTANCE) {
    companion object {
        @JvmField
        val INSTANCE = HiveSqlFileType()
    }

    override fun getName() = "HiveSQL"
    override fun getDescription() = "Hive SQL file"
    override fun getDefaultExtension() = "hql"
    override fun getIcon(): Icon = BigDataSqlIcons.HIVE_FILE
}
