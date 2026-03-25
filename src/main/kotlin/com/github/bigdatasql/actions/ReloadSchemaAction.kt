package com.github.bigdatasql.actions

import com.github.bigdatasql.metadata.MetadataService
import com.intellij.notification.NotificationGroupManager
import com.intellij.notification.NotificationType
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.project.DumbAware

/**
 * Action to manually reload the bigdata-schema.json metadata file.
 *
 * This is useful when the schema file has been updated outside of the IDE
 * and the user wants to refresh the table/column completion data without
 * restarting the IDE.
 *
 * The action appears in: Right-click → BigData SQL → Reload Schema
 */
class ReloadSchemaAction : AnAction(), DumbAware {

    companion object {
        private const val NOTIFICATION_GROUP = "BigData SQL Helper"
    }

    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return
        val metadataService = MetadataService.getInstance(project)

        val success = metadataService.reload()

        val notificationGroup = NotificationGroupManager.getInstance()
            .getNotificationGroup(NOTIFICATION_GROUP)

        if (success) {
            val tableCount = metadataService.getAllTables().size
            notificationGroup
                .createNotification(
                    "Schema Reloaded",
                    "Successfully loaded $tableCount table(s) from schema file.",
                    NotificationType.INFORMATION
                )
                .notify(project)
        } else {
            notificationGroup
                .createNotification(
                    "Schema Reload Failed",
                    "Could not find or parse the schema file. " +
                            "Please check the path in Settings → Tools → BigData SQL Helper.",
                    NotificationType.WARNING
                )
                .notify(project)
        }
    }

    override fun update(e: AnActionEvent) {
        e.presentation.isEnabledAndVisible = e.project != null
    }
}
