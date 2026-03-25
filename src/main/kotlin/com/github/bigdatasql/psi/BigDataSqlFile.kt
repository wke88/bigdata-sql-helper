package com.github.bigdatasql.psi

import com.github.bigdatasql.core.BigDataSqlLanguage
import com.intellij.extapi.psi.PsiFileBase
import com.intellij.openapi.fileTypes.FileType
import com.intellij.psi.FileViewProvider

/**
 * PSI file base for all BigData SQL dialects.
 * Each dialect file (Hive/Spark/Flink) is represented by this class.
 */
class BigDataSqlFile(
    viewProvider: FileViewProvider,
    private val language: BigDataSqlLanguage
) : PsiFileBase(viewProvider, language) {

    override fun getFileType(): FileType = viewProvider.fileType

    override fun toString() = "${language.displayName} File"
}
