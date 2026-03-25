package com.github.bigdatasql.highlight

import com.intellij.lang.CodeDocumentationAwareCommenter
import com.intellij.lang.Commenter
import com.intellij.psi.PsiComment

/**
 * Line and block comment support for BigData SQL.
 * Ctrl+/ for line comment (-- ...), Ctrl+Shift+/ for block comment (/* ... */)
 */
class BigDataSqlCommenter : CodeDocumentationAwareCommenter {
    override fun getLineCommentPrefix() = "-- "
    override fun getBlockCommentPrefix() = "/*"
    override fun getBlockCommentSuffix() = "*/"
    override fun getCommentedBlockCommentPrefix() = "/*"
    override fun getCommentedBlockCommentSuffix() = "*/"
    override fun getDocumentationCommentPrefix() = "/**"
    override fun getDocumentationCommentLinePrefix() = " * "
    override fun getDocumentationCommentSuffix() = " */"
    override fun isDocumentationComment(element: PsiComment) = element.text.startsWith("/**")
}
