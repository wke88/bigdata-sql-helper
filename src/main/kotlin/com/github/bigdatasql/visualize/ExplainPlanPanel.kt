package com.github.bigdatasql.visualize

import com.intellij.openapi.project.Project
import com.intellij.ui.components.JBScrollPane
import com.intellij.ui.components.JBTextArea
import java.awt.*
import java.awt.event.ActionEvent
import javax.swing.*
import javax.swing.border.EmptyBorder

/**
 * Main content panel for the Execution Plan tool window.
 * Provides:
 * - Text area to paste EXPLAIN output
 * - "Analyze" button to parse and visualize
 * - DAG panel showing the execution plan tree
 * - Optimization suggestions panel
 */
class ExplainPlanPanel(private val project: Project) : JPanel(BorderLayout()) {

    private val inputArea = JBTextArea(8, 60).apply {
        font = Font(Font.MONOSPACED, Font.PLAIN, 12)
        lineWrap = true
        border = EmptyBorder(8, 8, 8, 8)
        text = "-- Paste your EXPLAIN output here\n-- Example:\n--   EXPLAIN SELECT * FROM my_table WHERE id = 1"
    }

    private val dagPanel = ExplainPlanDagPanel().apply {
        preferredSize = Dimension(800, 400)
    }

    private val suggestionsPanel = SuggestionsPanel()

    private val analyzeButton = JButton("▶ Analyze Plan").apply {
        font = font.deriveFont(Font.BOLD)
        toolTipText = "Parse the EXPLAIN output and visualize the execution plan (Ctrl+Shift+E)"
    }

    private val clearButton = JButton("✕ Clear").apply {
        toolTipText = "Clear the execution plan"
    }

    private val dialectCombo = JComboBox(arrayOf("Auto-detect", "Spark SQL", "Flink SQL")).apply {
        toolTipText = "Select the SQL dialect for better parsing"
    }

    init {
        border = EmptyBorder(0, 0, 0, 0)
        setupUI()
        setupListeners()
    }

    private fun setupUI() {
        // Top: Input area with toolbar
        val inputPanel = JPanel(BorderLayout()).apply {
            val toolBar = JPanel(FlowLayout(FlowLayout.LEFT, 4, 4)).apply {
                add(JLabel("Dialect:"))
                add(dialectCombo)
                add(analyzeButton)
                add(clearButton)
            }
            add(toolBar, BorderLayout.NORTH)
            add(JBScrollPane(inputArea).apply {
                border = BorderFactory.createTitledBorder("EXPLAIN Output")
            }, BorderLayout.CENTER)
        }

        // Bottom: DAG + Suggestions
        val vizPanel = JSplitPane(JSplitPane.HORIZONTAL_SPLIT).apply {
            resizeWeight = 0.7
            leftComponent = JBScrollPane(dagPanel).apply {
                border = BorderFactory.createTitledBorder("Execution Plan DAG")
                preferredSize = Dimension(600, 400)
            }
            rightComponent = JBScrollPane(suggestionsPanel).apply {
                border = BorderFactory.createTitledBorder("Optimization Suggestions")
                preferredSize = Dimension(300, 400)
            }
        }

        // Main split
        val mainSplit = JSplitPane(JSplitPane.VERTICAL_SPLIT).apply {
            resizeWeight = 0.35
            topComponent = inputPanel
            bottomComponent = vizPanel
        }

        add(mainSplit, BorderLayout.CENTER)
    }

    private fun setupListeners() {
        analyzeButton.addActionListener {
            analyzeExplain()
        }

        clearButton.addActionListener {
            inputArea.text = ""
            dagPanel.clearPlan()
            suggestionsPanel.clearSuggestions()
        }

        // Keyboard shortcut: Ctrl+Enter to analyze
        inputArea.inputMap.put(
            KeyStroke.getKeyStroke("ctrl ENTER"), "analyze"
        )
        inputArea.actionMap.put("analyze", object : AbstractAction() {
            override fun actionPerformed(e: ActionEvent) { analyzeExplain() }
        })
    }

    private fun analyzeExplain() {
        val explainText = inputArea.text.trim()
        if (explainText.isBlank() || explainText.startsWith("--")) {
            dagPanel.clearPlan()
            suggestionsPanel.clearSuggestions()
            return
        }

        val dialectStr = dialectCombo.selectedItem as String
        val root = when (dialectStr) {
            "Spark SQL" -> ExplainPlanParser.parseSparkExplain(explainText)
            "Flink SQL" -> ExplainPlanParser.parseFlinkExplain(explainText)
            else -> ExplainPlanParser.parse(explainText) ?: ExplainPlanParser.parseSparkExplain(explainText)
        }

        dagPanel.setExplainPlan(root)

        val suggestions = ExplainPlanOptimizer.analyze(root)
        suggestionsPanel.setSuggestions(suggestions)
    }

    /**
     * Populates the EXPLAIN input area with the provided SQL text.
     * Called from [com.github.bigdatasql.actions.ShowExplainPlanAction] when opening the tool window
     * from an editor context with pre-selected text.
     */
    fun setSqlText(text: String) {
        inputArea.text = text
    }

    /**
     * Sets the active dialect selection in the combo box.
     * @param dialect One of "HiveSQL", "SparkSQL", or "FlinkSQL" (from file type names).
     */
    fun setDialect(dialect: String) {
        val comboItem = when (dialect.uppercase()) {
            "HIVESQL", "HIVE" -> "Auto-detect"
            "SPARKSQL", "SPARK" -> "Spark SQL"
            "FLINKSQL", "FLINK" -> "Flink SQL"
            else -> "Auto-detect"
        }
        dialectCombo.selectedItem = comboItem
    }
}

/**
 * Panel that shows optimization suggestions.
 */
class SuggestionsPanel : JPanel() {

    init {
        layout = BoxLayout(this, BoxLayout.Y_AXIS)
        background = Color(252, 252, 252)
        border = EmptyBorder(8, 8, 8, 8)
    }

    fun setSuggestions(suggestions: List<OptimizationSuggestion>) {
        removeAll()

        if (suggestions.isEmpty()) {
            add(JLabel("<html><font color='green'>✓ No major issues detected.</font></html>"))
        } else {
            suggestions.forEach { suggestion ->
                add(SuggestionCard(suggestion))
                add(Box.createVerticalStrut(8))
            }
        }

        revalidate()
        repaint()
    }

    fun clearSuggestions() {
        removeAll()
        revalidate()
        repaint()
    }
}

/**
 * Individual suggestion card.
 */
class SuggestionCard(suggestion: OptimizationSuggestion) : JPanel(BorderLayout()) {

    init {
        border = BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(severityColor(suggestion.severity), 2),
            EmptyBorder(8, 8, 8, 8)
        )
        background = severityBackground(suggestion.severity)
        maximumSize = Dimension(Int.MAX_VALUE, 120)

        val messageLabel = JTextPane().apply {
            isEditable = false
            isOpaque = false
            contentType = "text/html"
            text = "<html><body style='font-size:11px'>${suggestion.message}</body></html>"
        }

        add(messageLabel, BorderLayout.CENTER)

        if (suggestion.fix.isNotBlank()) {
            add(JLabel("<html><code style='color:gray'>${suggestion.fix}</code></html>").apply {
                font = font.deriveFont(Font.ITALIC, 10f)
            }, BorderLayout.SOUTH)
        }
    }

    private fun severityColor(severity: SuggestionSeverity) = when (severity) {
        SuggestionSeverity.ERROR -> Color(220, 80, 80)
        SuggestionSeverity.WARNING -> Color(220, 160, 40)
        SuggestionSeverity.INFO -> Color(80, 120, 200)
    }

    private fun severityBackground(severity: SuggestionSeverity) = when (severity) {
        SuggestionSeverity.ERROR -> Color(255, 240, 240)
        SuggestionSeverity.WARNING -> Color(255, 250, 235)
        SuggestionSeverity.INFO -> Color(240, 248, 255)
    }
}
