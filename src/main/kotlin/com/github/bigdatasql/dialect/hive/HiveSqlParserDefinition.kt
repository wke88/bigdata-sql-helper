package com.github.bigdatasql.dialect.hive

import com.github.bigdatasql.antlr.HiveSqlLexer
import com.github.bigdatasql.antlr.HiveSqlParser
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

class HiveSqlParserDefinition : ParserDefinition {

    companion object {
        val FILE = IFileElementType(HiveSqlLanguage.INSTANCE)

        init {
            PSIElementTypeFactory.defineLanguageIElementTypes(
                HiveSqlLanguage.INSTANCE,
                HiveSqlLexer.tokenNames,
                HiveSqlParser.ruleNames
            )
        }
    }

    override fun createLexer(project: Project?): Lexer =
        ANTLRLexerAdaptor(HiveSqlLanguage.INSTANCE, HiveSqlLexer(null))

    override fun createParser(project: Project?): PsiParser =
        object : ANTLRParserAdaptor(HiveSqlLanguage.INSTANCE, HiveSqlParser(null)) {
            override fun parse(parser: Parser, root: IFileElementType): ParseTree =
                (parser as HiveSqlParser).program()
        }

    override fun getFileNodeType(): IFileElementType = FILE

    override fun getCommentTokens(): TokenSet = SqlTokenSets.HIVE_COMMENTS

    override fun getStringLiteralElements(): TokenSet = SqlTokenSets.HIVE_STRINGS

    override fun createElement(node: ASTNode): PsiElement = ANTLRPsiNode(node)

    override fun createFile(viewProvider: FileViewProvider): PsiFile =
        BigDataSqlFile(viewProvider, HiveSqlLanguage.INSTANCE)
}
