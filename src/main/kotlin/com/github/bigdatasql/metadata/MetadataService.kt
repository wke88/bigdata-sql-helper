package com.github.bigdatasql.metadata

import com.google.gson.Gson
import com.intellij.notification.NotificationGroupManager
import com.intellij.notification.NotificationType
import com.intellij.openapi.Disposable
import com.intellij.openapi.components.Service
import com.intellij.openapi.diagnostic.Logger
import com.intellij.openapi.project.Project
import com.intellij.openapi.vfs.LocalFileSystem
import com.intellij.openapi.vfs.VirtualFileManager
import com.intellij.openapi.vfs.newvfs.BulkFileListener
import com.intellij.openapi.vfs.newvfs.events.VFileEvent
import java.io.File
import java.util.concurrent.atomic.AtomicReference

/**
 * Project-level service that provides table/column metadata from a local JSON schema file.
 *
 * Schema file locations (searched in order):
 *   1. Custom path from settings
 *   2. {project_root}/bigdata-schema.json
 *   3. {project_root}/.idea/bigdata-schema.json
 *
 * Auto-reloads when the schema file changes on disk.
 */
@Service(Service.Level.PROJECT)
class MetadataService(private val project: Project) : Disposable {

    private val LOG = Logger.getInstance(MetadataService::class.java)
    private val gson = Gson()

    private val schemaRef = AtomicReference<SchemaModel?>(null)
    private val tableIndex = AtomicReference<Map<String, TableSchema>>(emptyMap())

    init {
        loadSchema()
        registerFileWatcher()
    }

    // ──────────────────────────────────────────────
    //  Public API
    // ──────────────────────────────────────────────

    fun isLoaded(): Boolean = schemaRef.get() != null

    fun getAllDatabases(): List<DatabaseSchema> =
        schemaRef.get()?.databases ?: emptyList()

    fun getAllTables(): List<TableSchema> =
        tableIndex.get().values.toList()

    fun getTable(name: String): TableSchema? =
        tableIndex.get()[name.lowercase()]

    fun getColumns(tableName: String): List<ColumnSchema> =
        getTable(tableName)?.columns ?: emptyList()

    /**
     * Reloads the schema file from disk.
     * @return true if schema was found and loaded successfully, false otherwise.
     */
    fun reload(): Boolean {
        val before = schemaRef.get()
        loadSchema()
        // If schemaRef is still null after loading, file was not found
        return schemaRef.get() != null
    }

    companion object {
        fun getInstance(project: Project): MetadataService =
            project.getService(MetadataService::class.java)
    }

    // ──────────────────────────────────────────────
    //  Schema loading
    // ──────────────────────────────────────────────

    private fun loadSchema() {
        val schemaFile = findSchemaFile() ?: run {
            schemaRef.set(null)
            tableIndex.set(emptyMap())
            return
        }

        try {
            val json = schemaFile.readText()
            val schema = gson.fromJson(json, SchemaModel::class.java)

            // Build index: table_name.lowercase → TableSchema
            val index = mutableMapOf<String, TableSchema>()
            schema.databases.forEach { db ->
                db.tables.forEach { table ->
                    val enriched = table.copy(database = db.name)
                    index[table.name.lowercase()] = enriched
                    // Also index as "db.table"
                    index["${db.name}.${table.name}".lowercase()] = enriched
                }
            }

            schemaRef.set(schema)
            tableIndex.set(index)

            val tableCount = index.size / 2  // divide by 2 because we add both "tbl" and "db.tbl"
            val dbCount = schema.databases.size
            notify("Schema loaded: $tableCount tables across $dbCount databases", NotificationType.INFORMATION)
            LOG.info("BigData SQL schema loaded: $tableCount tables, $dbCount databases from ${schemaFile.path}")

        } catch (e: Exception) {
            LOG.warn("Failed to parse bigdata-schema.json: ${e.message}")
            notify("Failed to parse schema: ${e.message}", NotificationType.WARNING)
        }
    }

    private fun findSchemaFile(): File? {
        // 1. Check custom path from settings
        val settings = com.github.bigdatasql.settings.BigDataSqlSettings.getInstance(project)
        if (settings.schemaFilePath.isNotBlank()) {
            val custom = File(settings.schemaFilePath)
            if (custom.exists()) return custom
        }

        // 2. Project root
        val projectRoot = project.basePath ?: return null
        val candidates = listOf(
            File(projectRoot, "bigdata-schema.json"),
            File(projectRoot, ".idea/bigdata-schema.json"),
            File(projectRoot, "src/main/resources/bigdata-schema.json")
        )
        return candidates.firstOrNull { it.exists() }
    }

    private fun registerFileWatcher() {
        project.messageBus.connect(this).subscribe(
            VirtualFileManager.VFS_CHANGES,
            object : BulkFileListener {
                override fun after(events: List<VFileEvent>) {
                    val schemaChanged = events.any { event ->
                        event.path.endsWith("bigdata-schema.json")
                    }
                    if (schemaChanged) {
                        LOG.info("bigdata-schema.json changed, reloading metadata...")
                        loadSchema()
                    }
                }
            }
        )
    }

    private fun notify(message: String, type: NotificationType) {
        try {
            NotificationGroupManager.getInstance()
                .getNotificationGroup("BigData SQL Helper")
                .createNotification(message, type)
                .notify(project)
        } catch (e: Exception) {
            // Notification group may not be available in test mode
        }
    }

    override fun dispose() {
        schemaRef.set(null)
        tableIndex.set(emptyMap())
    }
}
