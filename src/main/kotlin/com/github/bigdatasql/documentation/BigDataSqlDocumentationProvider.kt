package com.github.bigdatasql.documentation

import com.github.bigdatasql.psi.BigDataSqlFile
import com.intellij.lang.documentation.AbstractDocumentationProvider
import com.intellij.lang.documentation.DocumentationMarkup
import com.intellij.openapi.editor.Editor
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiFile

/**
 * Documentation provider for BigData SQL.
 * Shows function documentation when hovering over a function name (Ctrl+Q / hover).
 *
 * Displays:
 * - Function signature
 * - Description
 * - Parameter descriptions
 * - Usage examples
 */
class BigDataSqlDocumentationProvider : AbstractDocumentationProvider() {

    override fun getCustomDocumentationElement(
        editor: Editor,
        file: PsiFile,
        contextElement: PsiElement?,
        targetOffset: Int
    ): PsiElement? {
        if (file !is BigDataSqlFile) return null
        return contextElement
    }

    override fun generateDoc(element: PsiElement, originalElement: PsiElement?): String? {
        val text = element.text.trim()
        if (text.isBlank()) return null

        val func = FunctionDocRegistry.findFunction(text, element.language) ?: return null
        return buildDocHtml(func)
    }

    override fun getQuickNavigateInfo(element: PsiElement, originalElement: PsiElement?): String? {
        val text = element.text.trim()
        val func = FunctionDocRegistry.findFunction(text, element.language) ?: return null
        return "${func.name}: ${func.description}"
    }

    private fun buildDocHtml(func: SqlFunction): String {
        return buildString {
            // Definition section
            append(DocumentationMarkup.DEFINITION_START)
            append("<b>${func.name}</b>")
            if (func.returnType.isNotBlank()) {
                append(" → <i>${func.returnType}</i>")
            }
            append(DocumentationMarkup.DEFINITION_END)

            // Signature
            append(DocumentationMarkup.CONTENT_START)
            append("<p><code>${func.signature}</code></p>")
            append("<p>${func.description}</p>")

            // Parameters
            if (func.parameters.isNotEmpty()) {
                append("<h3>Parameters</h3>")
                append("<table>")
                func.parameters.forEach { param ->
                    append("<tr>")
                    append("<td><b>${param.name}</b></td>")
                    append("<td><i>${param.type}</i></td>")
                    append("<td>${param.description}")
                    if (param.optional) append(" <i>(optional)</i>")
                    append("</td>")
                    append("</tr>")
                }
                append("</table>")
            }

            // Examples
            if (func.examples.isNotEmpty()) {
                append("<h3>Examples</h3>")
                func.examples.forEach { example ->
                    append("<pre><code>$example</code></pre>")
                }
            }
            append(DocumentationMarkup.CONTENT_END)

            // Sections footer
            append(DocumentationMarkup.SECTIONS_START)
            append(DocumentationMarkup.SECTION_HEADER_START)
            append("Category")
            append(DocumentationMarkup.SECTION_SEPARATOR)
            append(func.category)
            append(DocumentationMarkup.SECTION_END)
            if (func.dialects.isNotEmpty()) {
                append(DocumentationMarkup.SECTION_HEADER_START)
                append("Dialects")
                append(DocumentationMarkup.SECTION_SEPARATOR)
                append(func.dialects.joinToString(", "))
                append(DocumentationMarkup.SECTION_END)
            }
            append(DocumentationMarkup.SECTIONS_END)
        }
    }
}
