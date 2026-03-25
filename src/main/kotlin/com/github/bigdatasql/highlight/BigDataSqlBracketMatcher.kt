package com.github.bigdatasql.highlight

import com.intellij.lang.BracketPair
import com.intellij.lang.PairedBracketMatcher
import com.intellij.psi.tree.IElementType
import org.antlr.intellij.adaptor.lexer.PSIElementTypeFactory
import com.github.bigdatasql.dialect.hive.HiveSqlLanguage

/**
 * Bracket matching for BigData SQL: (), [], {}
 *
 * Because ANTLR4 token types are dynamically registered at startup, we use
 * [PSIElementTypeFactory.getTokenIElementTypes] to look up token names.
 * `findToken()` may return null if the grammar hasn't been initialised yet,
 * so we use listOfNotNull + safe `let` to build pairs only when both sides exist.
 */
class BigDataSqlBracketMatcher : PairedBracketMatcher {

    override fun getPairs(): Array<BracketPair> {
        return listOfNotNull(
            findToken("LPAREN")?.let { l -> findToken("RPAREN")?.let { r -> BracketPair(l, r, false) } },
            findToken("LSQUARE")?.let { l -> findToken("RSQUARE")?.let { r -> BracketPair(l, r, false) } },
            findToken("LCURLY")?.let { l -> findToken("RCURLY")?.let { r -> BracketPair(l, r, false) } }
        ).toTypedArray()
    }

    private fun findToken(name: String): IElementType? {
        return try {
            PSIElementTypeFactory.getTokenIElementTypes(HiveSqlLanguage.INSTANCE)
                .firstOrNull { it.toString() == name }
        } catch (e: Exception) {
            null
        }
    }

    override fun isPairedBracesAllowedBeforeType(
        lbraceType: IElementType,
        contextType: IElementType?
    ): Boolean = true

    override fun getCodeConstructStart(file: com.intellij.psi.PsiFile, openingBraceOffset: Int): Int =
        openingBraceOffset
}
