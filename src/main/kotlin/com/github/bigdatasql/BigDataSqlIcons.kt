package com.github.bigdatasql

import com.intellij.icons.AllIcons
import com.intellij.openapi.util.IconLoader
import javax.swing.Icon

/**
 * Icon registry for BigData SQL Helper plugin.
 */
object BigDataSqlIcons {
    @JvmField val HIVE_FILE: Icon = IconLoader.getIcon("/icons/hiveSql.svg", BigDataSqlIcons::class.java)
    @JvmField val SPARK_FILE: Icon = IconLoader.getIcon("/icons/sparkSql.svg", BigDataSqlIcons::class.java)
    @JvmField val FLINK_FILE: Icon = IconLoader.getIcon("/icons/flinkSql.svg", BigDataSqlIcons::class.java)
    @JvmField val TOOL_WINDOW: Icon = IconLoader.getIcon("/icons/toolWindow.svg", BigDataSqlIcons::class.java)

    // Fallback to built-in icons when custom SVGs not present
    @JvmField val TABLE: Icon = AllIcons.Nodes.DataTables
    @JvmField val COLUMN: Icon = AllIcons.Nodes.Field
    @JvmField val KEYWORD: Icon = AllIcons.Nodes.Tag
    @JvmField val FUNCTION: Icon = AllIcons.Nodes.Function
    @JvmField val CTE: Icon = AllIcons.Nodes.Alias
}
