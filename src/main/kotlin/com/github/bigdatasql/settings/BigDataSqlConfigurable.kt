package com.github.bigdatasql.settings

import com.github.bigdatasql.metadata.MetadataService
import com.intellij.openapi.options.Configurable
import com.intellij.openapi.project.Project
import com.intellij.ui.components.JBCheckBox
import com.intellij.ui.components.JBLabel
import com.intellij.ui.components.JBTextField
import java.awt.GridBagConstraints
import java.awt.GridBagLayout
import java.awt.Insets
import javax.swing.*

/**
 * Settings UI panel for BigData SQL Helper.
 * Accessible via Settings > Tools > BigData SQL Helper
 */
class BigDataSqlConfigurable(private val project: Project) : Configurable {

    private val settings = BigDataSqlSettings.getInstance(project)

    // UI Components
    private val schemaPathField = JBTextField(40)
    private val browsButton = JButton("Browse...")
    private val reloadButton = JButton("Reload Now")
    private val defaultDialectCombo = JComboBox(arrayOf("HiveSQL", "SparkSQL", "FlinkSQL"))
    private val formatOnSaveCheckbox = JBCheckBox("Format SQL on save")
    private val keywordCaseCombo = JComboBox(arrayOf("UPPER", "LOWER", "Original"))
    private val indentSizeSpinner = JSpinner(SpinnerNumberModel(4, 1, 8, 1))

    private var panel: JPanel? = null

    override fun getDisplayName() = "BigData SQL Helper"

    override fun createComponent(): JComponent {
        val p = JPanel(GridBagLayout())
        panel = p
        val gbc = GridBagConstraints().apply {
            insets = Insets(4, 4, 4, 4)
            anchor = GridBagConstraints.WEST
        }

        var row = 0

        // ── Schema File ──────────────────────────────────
        addSectionHeader(p, gbc, row++, "Metadata / Schema")

        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 1; gbc.fill = GridBagConstraints.NONE
        p.add(JBLabel("Schema file path:"), gbc)

        gbc.gridx = 1; gbc.gridy = row; gbc.gridwidth = 2; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0
        p.add(schemaPathField, gbc)

        gbc.gridx = 3; gbc.gridy = row; gbc.gridwidth = 1; gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0.0
        p.add(browsButton, gbc)
        row++

        gbc.gridx = 1; gbc.gridy = row; gbc.gridwidth = 1; gbc.fill = GridBagConstraints.NONE
        p.add(JBLabel("<html><font color='gray'>Leave empty to auto-detect bigdata-schema.json from project root</font></html>"), gbc)
        row++

        gbc.gridx = 1; gbc.gridy = row
        p.add(reloadButton, gbc)
        row++

        // ── Dialect ──────────────────────────────────────
        addSectionHeader(p, gbc, row++, "SQL Dialect")

        gbc.gridx = 0; gbc.gridy = row
        p.add(JBLabel("Default SQL dialect:"), gbc)

        gbc.gridx = 1; gbc.gridy = row
        p.add(defaultDialectCombo, gbc)
        row++

        // ── Formatting ───────────────────────────────────
        addSectionHeader(p, gbc, row++, "Formatting")

        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 3
        p.add(formatOnSaveCheckbox, gbc)
        gbc.gridwidth = 1
        row++

        gbc.gridx = 0; gbc.gridy = row
        p.add(JBLabel("Keyword case:"), gbc)

        gbc.gridx = 1; gbc.gridy = row
        p.add(keywordCaseCombo, gbc)
        row++

        gbc.gridx = 0; gbc.gridy = row
        p.add(JBLabel("Indent size:"), gbc)

        gbc.gridx = 1; gbc.gridy = row
        p.add(indentSizeSpinner, gbc)
        row++

        // Spacer
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 4; gbc.weighty = 1.0; gbc.fill = GridBagConstraints.BOTH
        p.add(JPanel(), gbc)

        // Wire listeners
        browsButton.addActionListener { browseForSchemaFile() }
        reloadButton.addActionListener { reloadSchema() }

        reset()
        return p
    }

    private fun addSectionHeader(p: JPanel, gbc: GridBagConstraints, row: Int, title: String) {
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 4; gbc.fill = GridBagConstraints.HORIZONTAL
        val separator = JSeparator()
        p.add(separator, gbc)
        gbc.gridy = row
        gbc.insets = Insets(8, 4, 2, 4)
        p.add(JBLabel("<html><b>$title</b></html>"), gbc)
        gbc.insets = Insets(4, 4, 4, 4)
        gbc.gridwidth = 1
    }

    private fun browseForSchemaFile() {
        val fileChooser = javax.swing.JFileChooser(project.basePath).apply {
            fileSelectionMode = javax.swing.JFileChooser.FILES_ONLY
            fileFilter = javax.swing.filechooser.FileNameExtensionFilter("JSON files (*.json)", "json")
            dialogTitle = "Select bigdata-schema.json"
        }
        if (fileChooser.showOpenDialog(panel) == javax.swing.JFileChooser.APPROVE_OPTION) {
            schemaPathField.text = fileChooser.selectedFile.absolutePath
        }
    }

    private fun reloadSchema() {
        apply()
        val reloaded = MetadataService.getInstance(project).reload()
        val msg = if (reloaded) "Schema reloaded successfully." else "Schema file not found. Check the path above."
        JOptionPane.showMessageDialog(panel, msg, "BigData SQL Helper", JOptionPane.INFORMATION_MESSAGE)
    }

    override fun isModified(): Boolean {
        return schemaPathField.text != settings.schemaFilePath ||
                defaultDialectCombo.selectedItem != settings.defaultDialect ||
                formatOnSaveCheckbox.isSelected != settings.formatOnSave ||
                keywordCaseCombo.selectedItem != settings.keywordCase ||
                (indentSizeSpinner.value as Int) != settings.indentSize
    }

    override fun apply() {
        settings.schemaFilePath = schemaPathField.text.trim()
        settings.defaultDialect = defaultDialectCombo.selectedItem as String
        settings.formatOnSave = formatOnSaveCheckbox.isSelected
        settings.keywordCase = keywordCaseCombo.selectedItem as String
        settings.indentSize = indentSizeSpinner.value as Int
    }

    override fun reset() {
        schemaPathField.text = settings.schemaFilePath
        defaultDialectCombo.selectedItem = settings.defaultDialect
        formatOnSaveCheckbox.isSelected = settings.formatOnSave
        keywordCaseCombo.selectedItem = settings.keywordCase
        indentSizeSpinner.value = settings.indentSize
    }

    override fun disposeUIResources() {
        panel = null
    }
}
