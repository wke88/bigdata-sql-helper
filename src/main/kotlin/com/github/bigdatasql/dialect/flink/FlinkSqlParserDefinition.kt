package com.github.bigdatasql.dialect.flink

import com.github.bigdatasql.antlr.FlinkSqlLexer
import com.github.bigdatasql.antlr.FlinkSqlParser
import com.github.bigdatasql.highlight.SqlTokenSets
import com.github.bigdatasql.psi.BigDataSqlFile
import com.intellij.lang.ASTNode
import com.intellij.lang.ParserDefinition
import com.intellij.lang.PsiParser
import com.intellij.lexer.Lexer
import com.intellij.openapi.project.Project
import com.intellij.psi.FileViewProvider
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiFile
import com.intellij.psi.tree.IFileElementType
import com.intellij.psi.tree.TokenSet
import org.antlr.intellij.adaptor.lexer.ANTLRLexerAdaptor
import org.antlr.intellij.adaptor.lexer.PSIElementTypeFactory
import org.antlr.intellij.adaptor.parser.ANTLRParserAdaptor
import org.antlr.intellij.adaptor.psi.ANTLRPsiNode
import org.antlr.v4.runtime.Parser
import org.antlr.v4.runtime.tree.ParseTree

class FlinkSqlParserDefinition : ParserDefinition {

    companion object {
        val FILE = IFileElementType(FlinkSqlLanguage.INSTANCE)

        init {
            PSIElementTypeFactory.defineLanguageIElementTypes(
                FlinkSqlLanguage.INSTANCE,
                FlinkSqlLexer.tokenNames,
                FlinkSqlParser.ruleNames
            )
        }
    }

    override fun createLexer(project: Project?): Lexer =
        ANTLRLexerAdaptor(FlinkSqlLanguage.INSTANCE, FlinkSqlLexer(null))

    override fun createParser(project: Project?): PsiParser =
        object : ANTLRParserAdaptor(FlinkSqlLanguage.INSTANCE, FlinkSqlParser(null)) {
            override fun parse(parser: Parser, root: IFileElementType): ParseTree =
                (parser as FlinkSqlParser).program()
        }

    override fun getFileNodeType(): IFileElementType = FILE

    override fun getCommentTokens(): TokenSet = SqlTokenSets.FLINK_COMMENTS

    override fun getStringLiteralElements(): TokenSet = SqlTokenSets.FLINK_STRINGS

    override fun createElement(node: ASTNode): PsiElement = ANTLRPsiNode(node)

    override fun createFile(viewProvider: FileViewProvider): PsiFile =
        BigDataSqlFile(viewProvider, FlinkSqlLanguage.INSTANCE)
}
