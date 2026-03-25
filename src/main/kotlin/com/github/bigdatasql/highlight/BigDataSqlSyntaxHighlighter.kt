package com.github.bigdatasql.highlight

import com.intellij.openapi.editor.DefaultLanguageHighlighterColors
import com.intellij.openapi.editor.HighlighterColors
import com.intellij.openapi.editor.colors.TextAttributesKey
import com.intellij.openapi.editor.colors.TextAttributesKey.createTextAttributesKey
import com.intellij.openapi.fileTypes.SyntaxHighlighterBase
import com.intellij.psi.TokenType
import com.intellij.psi.tree.IElementType
import com.intellij.openapi.editor.markup.TextAttributes
import java.awt.Color
import java.awt.Font

/**
 * Syntax highlighter for all BigData SQL dialects.
 * Color mappings are shared; individual dialect lexers produce the tokens.
 */
class BigDataSqlSyntaxHighlighter(
    private val lexerProvider: () -> com.intellij.lexer.Lexer,
    private val keywordTokens: com.intellij.psi.tree.TokenSet,
    private val commentTokens: com.intellij.psi.tree.TokenSet,
    private val stringTokens: com.intellij.psi.tree.TokenSet
) : SyntaxHighlighterBase() {

    companion object {
        // ========== Text Attribute Keys ==========
        @JvmField
        val KEYWORD: TextAttributesKey = createTextAttributesKey(
            "BIGDATA_SQL_KEYWORD",
            DefaultLanguageHighlighterColors.KEYWORD
        )

        @JvmField
        val FUNCTION: TextAttributesKey = createTextAttributesKey(
            "BIGDATA_SQL_FUNCTION",
            DefaultLanguageHighlighterColors.FUNCTION_CALL
        )

        @JvmField
        val STRING: TextAttributesKey = createTextAttributesKey(
            "BIGDATA_SQL_STRING",
            DefaultLanguageHighlighterColors.STRING
        )

        @JvmField
        val NUMBER: TextAttributesKey = createTextAttributesKey(
            "BIGDATA_SQL_NUMBER",
            DefaultLanguageHighlighterColors.NUMBER
        )

        @JvmField
        val LINE_COMMENT: TextAttributesKey = createTextAttributesKey(
            "BIGDATA_SQL_LINE_COMMENT",
            DefaultLanguageHighlighterColors.LINE_COMMENT
        )

        @JvmField
        val BLOCK_COMMENT: TextAttributesKey = createTextAttributesKey(
            "BIGDATA_SQL_BLOCK_COMMENT",
            DefaultLanguageHighlighterColors.BLOCK_COMMENT
        )

        @JvmField
        val OPERATION_SIGN: TextAttributesKey = createTextAttributesKey(
            "BIGDATA_SQL_OPERATION_SIGN",
            DefaultLanguageHighlighterColors.OPERATION_SIGN
        )

        @JvmField
        val PARENTHESES: TextAttributesKey = createTextAttributesKey(
            "BIGDATA_SQL_PARENTHESES",
            DefaultLanguageHighlighterColors.PARENTHESES
        )

        @JvmField
        val BRACKETS: TextAttributesKey = createTextAttributesKey(
            "BIGDATA_SQL_BRACKETS",
            DefaultLanguageHighlighterColors.BRACKETS
        )

        @JvmField
        val COMMA: TextAttributesKey = createTextAttributesKey(
            "BIGDATA_SQL_COMMA",
            DefaultLanguageHighlighterColors.COMMA
        )

        @JvmField
        val DOT: TextAttributesKey = createTextAttributesKey(
            "BIGDATA_SQL_DOT",
            DefaultLanguageHighlighterColors.DOT
        )

        @JvmField
        val IDENTIFIER: TextAttributesKey = createTextAttributesKey(
            "BIGDATA_SQL_IDENTIFIER",
            DefaultLanguageHighlighterColors.IDENTIFIER
        )

        @JvmField
        val BAD_CHARACTER: TextAttributesKey = createTextAttributesKey(
            "BIGDATA_SQL_BAD_CHARACTER",
            HighlighterColors.BAD_CHARACTER
        )

        // ========== Arrays for quick lookup ==========
        private val KEYWORD_KEYS = arrayOf(KEYWORD)
        private val FUNCTION_KEYS = arrayOf(FUNCTION)
        private val STRING_KEYS = arrayOf(STRING)
        private val NUMBER_KEYS = arrayOf(NUMBER)
        private val LINE_COMMENT_KEYS = arrayOf(LINE_COMMENT)
        private val BLOCK_COMMENT_KEYS = arrayOf(BLOCK_COMMENT)
        private val OPERATION_SIGN_KEYS = arrayOf(OPERATION_SIGN)
        private val PARENTHESES_KEYS = arrayOf(PARENTHESES)
        private val BRACKETS_KEYS = arrayOf(BRACKETS)
        private val COMMA_KEYS = arrayOf(COMMA)
        private val DOT_KEYS = arrayOf(DOT)
        private val IDENTIFIER_KEYS = arrayOf(IDENTIFIER)
        private val BAD_CHAR_KEYS = arrayOf(BAD_CHARACTER)
        private val EMPTY_KEYS = emptyArray<TextAttributesKey>()

        /** Token name patterns for number literals */
        private val NUMBER_NAMES = setOf(
            "IntegerLiteral", "BigintLiteral", "SmallintLiteral", "TinyintLiteral",
            "DecimalLiteral", "DoubleLiteral", "ExponentLiteral", "HexLiteral",
            "LongLiteral", "ByteLengthLiteral"
        )

        private val OPERATOR_NAMES = setOf(
            "EQUAL", "NOTEQUAL", "LESSTHAN", "GREATERTHAN",
            "LESSTHANOREQUALTO", "GREATERTHANOREQUALTO",
            "PLUS", "MINUS", "STAR", "DIVIDE", "MOD",
            "AMPERSAND", "TILDE", "BITWISEOR", "BITWISEXOR",
            "CONCAT", "NSEQ", "ARROW", "FATARROW", "PIPE", "HAT"
        )
    }

    override fun getHighlightingLexer() = lexerProvider()

    override fun getTokenHighlights(tokenType: IElementType): Array<TextAttributesKey> {
        val name = tokenType.toString().removePrefix("BigDataSqlTokenType.")
        return when {
            tokenType == TokenType.BAD_CHARACTER -> BAD_CHAR_KEYS
            tokenType in keywordTokens -> KEYWORD_KEYS
            tokenType in commentTokens -> when {
                name.contains("LINE") -> LINE_COMMENT_KEYS
                else -> BLOCK_COMMENT_KEYS
            }
            tokenType in stringTokens -> STRING_KEYS
            name in NUMBER_NAMES -> NUMBER_KEYS
            name in OPERATOR_NAMES -> OPERATION_SIGN_KEYS
            name == "LPAREN" || name == "RPAREN" -> PARENTHESES_KEYS
            name == "LSQUARE" || name == "RSQUARE" -> BRACKETS_KEYS
            name == "COMMA" -> COMMA_KEYS
            name == "DOT" -> DOT_KEYS
            name == "Identifier" || name == "QuotedIdentifier" -> IDENTIFIER_KEYS
            else -> EMPTY_KEYS
        }
    }
}
