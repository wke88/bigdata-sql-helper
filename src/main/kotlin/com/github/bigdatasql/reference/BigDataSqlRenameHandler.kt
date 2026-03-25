package com.github.bigdatasql.reference

import com.github.bigdatasql.psi.BigDataSqlFile
import com.intellij.openapi.editor.Editor
import com.intellij.openapi.project.Project
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiFile
import com.intellij.refactoring.rename.RenameHandler
import com.intellij.refactoring.rename.RenamePsiElementProcessor
import com.intellij.openapi.command.WriteCommandAction

/**
 * Rename handler for SQL identifiers (CTE names, table aliases) within a single file.
 * Triggered by Shift+F6 "Rename" refactoring.
 *
 * Finds all occurrences in the current file and replaces them atomically.
 */
class BigDataSqlRenameHandler : RenameHandler {

    override fun isAvailableOnDataContext(dataContext: com.intellij.openapi.actionSystem.DataContext): Boolean {
        val editor = com.intellij.openapi.actionSystem.CommonDataKeys.EDITOR.getData(dataContext) ?: return false
        val file = com.intellij.openapi.actionSystem.CommonDataKeys.PSI_FILE.getData(dataContext)
        return file is BigDataSqlFile
    }

    override fun invoke(project: Project, editor: Editor?, file: PsiFile?, dataContext: com.intellij.openapi.actionSystem.DataContext) {
        if (file !is BigDataSqlFile || editor == null) return

        val offset = editor.caretModel.offset
        val element = file.findElementAt(offset) ?: return
        val wordAtCursor = getWordAtOffset(file.text, offset) ?: return

        // Determine the type and find all occurrences
        val cteNames = BigDataSqlReferenceContributor.extractCteNames(file.text)
        val aliases = BigDataSqlReferenceContributor.extractAliases(file.text)

        val isRenameable = wordAtCursor in cteNames || wordAtCursor.uppercase() in aliases

        if (!isRenameable) {
            com.intellij.openapi.ui.Messages.showInfoMessage(
                project,
                "Cannot rename '${wordAtCursor}': not a CTE name or table alias.",
                "BigData SQL Rename"
            )
            return
        }

        // Show rename dialog
        val newName = com.intellij.openapi.ui.Messages.showInputDialog(
            project,
            "Rename '${wordAtCursor}' to:",
            "Rename SQL Identifier",
            null,
            wordAtCursor,
            null
        ) ?: return

        if (newName.isBlank() || newName == wordAtCursor) return

        // Perform rename: replace all occurrences in the file
        WriteCommandAction.runWriteCommandAction(project, "Rename SQL Identifier", null, {
            val document = editor.document
            val text = document.text
            val pattern = Regex("\\b${Regex.escape(wordAtCursor)}\\b", RegexOption.IGNORE_CASE)
            val newText = pattern.replace(text) { matchResult ->
                // Preserve case style (uppercase if original was uppercase)
                if (matchResult.value[0].isUpperCase()) newName.uppercase()
                else newName.lowercase()
            }
            document.setText(newText)
        })
    }

    override fun invoke(project: Project, elements: Array<out PsiElement>, dataContext: com.intellij.openapi.actionSystem.DataContext) {
        // Not used — we handle via the editor-based invoke above
    }

    private fun getWordAtOffset(text: String, offset: Int): String? {
        if (offset >= text.length) return null
        var start = offset
        var end = offset
        while (start > 0 && (text[start - 1].isLetterOrDigit() || text[start - 1] == '_')) start--
        while (end < text.length && (text[end].isLetterOrDigit() || text[end] == '_')) end++
        return if (start < end) text.substring(start, end) else null
    }
}
