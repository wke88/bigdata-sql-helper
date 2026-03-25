package com.github.bigdatasql.structure

import com.github.bigdatasql.BigDataSqlIcons
import com.github.bigdatasql.psi.BigDataSqlFile
import com.intellij.ide.structureView.*
import com.intellij.ide.util.treeView.smartTree.TreeElement
import com.intellij.lang.PsiStructureViewFactory
import com.intellij.navigation.ItemPresentation
import com.intellij.openapi.editor.Editor
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiFile
import javax.swing.Icon

/**
 * Structure view factory for BigData SQL files.
 * Shows SQL components in the Structure panel (View > Tool Windows > Structure).
 */
class BigDataSqlStructureViewFactory : PsiStructureViewFactory {

    override fun getStructureViewBuilder(psiFile: PsiFile): StructureViewBuilder {
        return object : TreeBasedStructureViewBuilder() {
            override fun createStructureViewModel(editor: Editor?) =
                BigDataSqlStructureViewModel(psiFile, editor)
            override fun isRootNodeShown() = true
        }
    }
}

/**
 * Structure view model: builds the tree of SQL statements.
 */
class BigDataSqlStructureViewModel(
    private val psiFile: PsiFile,
    editor: Editor?
) : StructureViewModelBase(psiFile, editor, BigDataSqlStructureViewElement(psiFile)) {

    override fun getSuitableClasses() = arrayOf(PsiFile::class.java)
}

/**
 * Structure view element for the PSI tree.
 */
class BigDataSqlStructureViewElement(private val element: PsiElement) : StructureViewTreeElement {

    override fun getValue(): Any = element

    override fun navigate(requestFocus: Boolean) {
        if (element is com.intellij.pom.Navigatable) {
            (element as com.intellij.pom.Navigatable).navigate(requestFocus)
        }
    }

    override fun canNavigate(): Boolean = element is com.intellij.pom.Navigatable

    override fun canNavigateToSource(): Boolean = canNavigate()

    override fun getPresentation(): ItemPresentation = object : ItemPresentation {
        override fun getPresentableText() = getElementText()
        override fun getLocationString() = null
        override fun getIcon(unused: Boolean) = getElementIcon()
    }

    override fun getChildren(): Array<TreeElement> {
        if (element !is BigDataSqlFile) return TreeElement.EMPTY_ARRAY

        val sql = element.text
        val nodes = mutableListOf<SqlStructureNode>()

        // Parse SQL structure using regex (simple but effective for structure view)
        parseSqlStructure(sql, element, nodes)

        return nodes.map { node ->
            BigDataSqlLeafElement(node.text, node.icon, node.element)
        }.toTypedArray()
    }

    private fun parseSqlStructure(sql: String, file: PsiFile, nodes: MutableList<SqlStructureNode>) {
        // WITH CTEs
        val ctePattern = Regex("""(?i)(?:WITH|,)\s+(\w+)\s+AS\s*\(""")
        ctePattern.findAll(sql).forEach { match ->
            val name = match.groupValues[1]
            val psi = file.findElementAt(match.groups[1]!!.range.first)
            nodes.add(SqlStructureNode("CTE: $name", BigDataSqlIcons.CTE, psi ?: file))
        }

        // SELECT statements
        val selectPattern = Regex("""(?i)^\s*(?:INSERT\s+(?:INTO|OVERWRITE)\s+\S+\s+)?SELECT\b""", RegexOption.MULTILINE)
        var selectIndex = 1
        selectPattern.findAll(sql).forEach { match ->
            // Determine what table is being selected FROM
            val afterSelect = sql.substring(match.range.last)
            val fromMatch = Regex("""(?i)\bFROM\s+(\w+(?:\.\w+)?)""").find(afterSelect)
            val tableName = fromMatch?.groupValues?.get(1) ?: "unknown"
            val label = if (sql.count { it == ';' } > 1) "SELECT #$selectIndex FROM $tableName" else "SELECT FROM $tableName"
            val psi = file.findElementAt(match.range.first)
            nodes.add(SqlStructureNode(label, BigDataSqlIcons.TABLE, psi ?: file))
            selectIndex++
        }

        // INSERT INTO
        val insertPattern = Regex("""(?i)\bINSERT\s+(INTO|OVERWRITE)\s+(\w+(?:\.\w+)?)""")
        insertPattern.findAll(sql).forEach { match ->
            val type = match.groupValues[1].uppercase()
            val tableName = match.groupValues[2]
            val psi = file.findElementAt(match.range.first)
            nodes.add(SqlStructureNode("INSERT $type $tableName", BigDataSqlIcons.TABLE, psi ?: file))
        }

        // CREATE TABLE/VIEW
        val createPattern = Regex("""(?i)\bCREATE\s+(?:EXTERNAL\s+)?(?:TABLE|VIEW)\s+(?:IF\s+NOT\s+EXISTS\s+)?(\w+(?:\.\w+)?)""")
        createPattern.findAll(sql).forEach { match ->
            val name = match.groupValues[1]
            val psi = file.findElementAt(match.range.first)
            nodes.add(SqlStructureNode("CREATE: $name", BigDataSqlIcons.TABLE, psi ?: file))
        }
    }

    private fun getElementText(): String {
        return when (element) {
            is BigDataSqlFile -> element.name
            else -> element.text.take(50).trim()
        }
    }

    private fun getElementIcon(): Icon = when (element) {
        is BigDataSqlFile -> BigDataSqlIcons.HIVE_FILE
        else -> BigDataSqlIcons.TABLE
    }
}

data class SqlStructureNode(val text: String, val icon: Icon, val element: PsiElement)

/**
 * Leaf node element in the structure view tree.
 */
class BigDataSqlLeafElement(
    private val text: String,
    private val icon: Icon,
    private val element: PsiElement
) : StructureViewTreeElement {

    override fun getValue() = element

    override fun navigate(requestFocus: Boolean) {
        if (element is com.intellij.pom.Navigatable) {
            (element as com.intellij.pom.Navigatable).navigate(requestFocus)
        }
    }

    override fun canNavigate() = element is com.intellij.pom.Navigatable
    override fun canNavigateToSource() = canNavigate()

    override fun getPresentation() = object : ItemPresentation {
        override fun getPresentableText() = text
        override fun getLocationString() = null
        override fun getIcon(unused: Boolean) = icon
    }

    override fun getChildren() = TreeElement.EMPTY_ARRAY
}
