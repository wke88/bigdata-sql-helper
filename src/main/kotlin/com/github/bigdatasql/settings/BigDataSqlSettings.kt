package com.github.bigdatasql.settings

import com.intellij.openapi.components.*
import com.intellij.openapi.project.Project

/**
 * Persistent settings for BigData SQL Helper, stored per-project in .idea/bigdata-sql-helper.xml
 */
@Service(Service.Level.PROJECT)
@State(
    name = "BigDataSqlSettings",
    storages = [Storage("bigdata-sql-helper.xml")]
)
class BigDataSqlSettings : PersistentStateComponent<BigDataSqlSettings.State> {

    data class State(
        var schemaFilePath: String = "",
        var defaultDialect: String = "HiveSQL",
        var formatOnSave: Boolean = false,
        var keywordCase: String = "UPPER",
        var indentSize: Int = 4
    )

    private var state = State()

    var schemaFilePath: String
        get() = state.schemaFilePath
        set(value) { state.schemaFilePath = value }

    var defaultDialect: String
        get() = state.defaultDialect
        set(value) { state.defaultDialect = value }

    var formatOnSave: Boolean
        get() = state.formatOnSave
        set(value) { state.formatOnSave = value }

    var keywordCase: String
        get() = state.keywordCase
        set(value) { state.keywordCase = value }

    var indentSize: Int
        get() = state.indentSize
        set(value) { state.indentSize = value }

    override fun getState(): State = state

    override fun loadState(state: State) {
        this.state = state
    }

    companion object {
        fun getInstance(project: Project): BigDataSqlSettings =
            project.getService(BigDataSqlSettings::class.java)
    }
}
