package com.github.bigdatasql.actions

import com.github.bigdatasql.dialect.hive.HiveSqlFileType
import com.github.bigdatasql.dialect.spark.SparkSqlFileType
import com.github.bigdatasql.dialect.flink.FlinkSqlFileType
import com.github.bigdatasql.visualize.ExplainPlanPanel
import com.intellij.notification.NotificationGroupManager
import com.intellij.notification.NotificationType
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.CommonDataKeys
import com.intellij.openapi.project.DumbAware
import com.intellij.openapi.wm.ToolWindowManager

/**
 * Action to show the Execution Plan Visualizer tool window, pre-filling the
 * editor input with the currently selected text (or the entire file content if
 * nothing is selected).
 *
 * Keyboard shortcut: Ctrl+Shift+E (registered in plugin.xml).
 */
class ShowExplainPlanAction : AnAction(), DumbAware {

    companion object {
        /** Must match the `id` attribute in plugin.xml `<toolWindow>` registration. */
        private const val TOOL_WINDOW_ID = "BigData Execution Plan"
        private const val NOTIFICATION_GROUP = "BigData SQL Helper"
    }

    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return
        val editor = e.getData(CommonDataKeys.EDITOR) ?: return
        val psiFile = e.getData(CommonDataKeys.PSI_FILE)

        // Determine dialect from file type
        val dialect = when (psiFile?.fileType) {
            is HiveSqlFileType -> "HiveSQL"
            is SparkSqlFileType -> "SparkSQL"
            is FlinkSqlFileType -> "FlinkSQL"
            else -> "SparkSQL"
        }

        // Get selected text or full document text
        val selectionModel = editor.selectionModel
        val sqlText = if (selectionModel.hasSelection()) {
            selectionModel.selectedText ?: ""
        } else {
            editor.document.text
        }

        // Open and activate the tool window
        val toolWindowManager = ToolWindowManager.getInstance(project)
        val toolWindow = toolWindowManager.getToolWindow(TOOL_WINDOW_ID) ?: run {
            NotificationGroupManager.getInstance()
                .getNotificationGroup(NOTIFICATION_GROUP)
                .createNotification(
                    "Execution Plan Visualizer",
                    "Tool window '$TOOL_WINDOW_ID' not found. Please ensure the plugin is properly installed.",
                    NotificationType.WARNING
                )
                .notify(project)
            return
        }

        toolWindow.show {
            // After the tool window opens, populate the SQL text
            val contentManager = toolWindow.contentManager
            val content = contentManager.selectedContent
            val component = content?.component
            if (component is ExplainPlanPanel) {
                component.setSqlText(sqlText)
                component.setDialect(dialect)
            }
        }
    }

    override fun update(e: AnActionEvent) {
        val project = e.project
        val editor = e.getData(CommonDataKeys.EDITOR)
        val psiFile = e.getData(CommonDataKeys.PSI_FILE)

        val isBigDataSqlFile = psiFile?.fileType is HiveSqlFileType ||
                psiFile?.fileType is SparkSqlFileType ||
                psiFile?.fileType is FlinkSqlFileType

        e.presentation.isEnabledAndVisible = project != null && editor != null && isBigDataSqlFile
    }
}
