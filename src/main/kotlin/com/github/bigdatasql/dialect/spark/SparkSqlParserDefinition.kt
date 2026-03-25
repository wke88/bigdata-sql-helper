package com.github.bigdatasql.dialect.spark

import com.github.bigdatasql.antlr.SparkSqlLexer
import com.github.bigdatasql.antlr.SparkSqlParser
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

class SparkSqlParserDefinition : ParserDefinition {

    companion object {
        val FILE = IFileElementType(SparkSqlLanguage.INSTANCE)

        init {
            PSIElementTypeFactory.defineLanguageIElementTypes(
                SparkSqlLanguage.INSTANCE,
                SparkSqlLexer.tokenNames,
                SparkSqlParser.ruleNames
            )
        }
    }

    override fun createLexer(project: Project?): Lexer =
        ANTLRLexerAdaptor(SparkSqlLanguage.INSTANCE, SparkSqlLexer(null))

    override fun createParser(project: Project?): PsiParser =
        object : ANTLRParserAdaptor(SparkSqlLanguage.INSTANCE, SparkSqlParser(null)) {
            override fun parse(parser: Parser, root: IFileElementType): ParseTree =
                (parser as SparkSqlParser).program()
        }

    override fun getFileNodeType(): IFileElementType = FILE

    override fun getCommentTokens(): TokenSet = SqlTokenSets.SPARK_COMMENTS

    override fun getStringLiteralElements(): TokenSet = SqlTokenSets.SPARK_STRINGS

    override fun createElement(node: ASTNode): PsiElement = ANTLRPsiNode(node)

    override fun createFile(viewProvider: FileViewProvider): PsiFile =
        BigDataSqlFile(viewProvider, SparkSqlLanguage.INSTANCE)
}
