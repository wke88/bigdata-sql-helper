package com.github.bigdatasql.actions

import com.github.bigdatasql.dialect.hive.HiveSqlFileType
import com.github.bigdatasql.dialect.spark.SparkSqlFileType
import com.github.bigdatasql.dialect.flink.FlinkSqlFileType
import com.github.bigdatasql.formatter.SqlFormatterWrapper
import com.intellij.notification.NotificationGroupManager
import com.intellij.notification.NotificationType
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.CommonDataKeys
import com.intellij.openapi.command.WriteCommandAction
import com.intellij.openapi.project.DumbAware

/**
 * Action to format the current SQL file or selected SQL text.
 *
 * This action delegates to [SqlFormatterWrapper] which attempts to use
 * the bundled sql-formatter JAR library, falling back to the built-in
 * formatter if the library is unavailable.
 *
 * Keyboard shortcut: Ctrl+Alt+L (registered in plugin.xml, same as Reformat Code).
 * The action overrides the default formatter only for BigData SQL file types.
 */
class FormatSqlAction : AnAction(), DumbAware {

    companion object {
        private const val NOTIFICATION_GROUP = "BigData SQL Helper"
    }

    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return
        val editor = e.getData(CommonDataKeys.EDITOR) ?: return
        val psiFile = e.getData(CommonDataKeys.PSI_FILE) ?: return

        val document = editor.document
        val selectionModel = editor.selectionModel

        // Determine the dialect name for the formatter
        val dialect = when (psiFile.fileType) {
            is HiveSqlFileType -> "hive"
            is SparkSqlFileType -> "spark"
            is FlinkSqlFileType -> "flink"
            else -> "sql"
        }

        try {
            if (selectionModel.hasSelection()) {
                // Format only selected text
                val start = selectionModel.selectionStart
                val end = selectionModel.selectionEnd
                val selectedText = selectionModel.selectedText ?: return

                val formatted = SqlFormatterWrapper.format(selectedText, dialect)

                WriteCommandAction.runWriteCommandAction(project, "Format SQL Selection", null, {
                    document.replaceString(start, end, formatted)
                })
            } else {
                // Format entire document
                val originalText = document.text
                val formatted = SqlFormatterWrapper.format(originalText, dialect)

                if (formatted != originalText) {
                    WriteCommandAction.runWriteCommandAction(project, "Format SQL", null, {
                        document.setText(formatted)
                    })
                }
            }
        } catch (ex: Exception) {
            NotificationGroupManager.getInstance()
                .getNotificationGroup(NOTIFICATION_GROUP)
                .createNotification(
                    "SQL Format Error",
                    "Failed to format SQL: ${ex.message}",
                    NotificationType.ERROR
                )
                .notify(project)
        }
    }

    override fun update(e: AnActionEvent) {
        val psiFile = e.getData(CommonDataKeys.PSI_FILE)
        val isBigDataSqlFile = psiFile?.fileType is HiveSqlFileType ||
                psiFile?.fileType is SparkSqlFileType ||
                psiFile?.fileType is FlinkSqlFileType

        e.presentation.isEnabledAndVisible = e.project != null &&
                e.getData(CommonDataKeys.EDITOR) != null &&
                isBigDataSqlFile
    }
}
