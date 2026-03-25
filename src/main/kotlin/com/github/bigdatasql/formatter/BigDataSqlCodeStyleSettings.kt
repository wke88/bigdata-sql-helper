package com.github.bigdatasql.formatter

import com.github.bigdatasql.dialect.flink.FlinkSqlLanguage
import com.github.bigdatasql.dialect.hive.HiveSqlLanguage
import com.github.bigdatasql.dialect.spark.SparkSqlLanguage
import com.intellij.application.options.CodeStyleAbstractConfigurable
import com.intellij.application.options.CodeStyleAbstractPanel
import com.intellij.application.options.TabbedLanguageCodeStylePanel
import com.intellij.lang.Language
import com.intellij.psi.codeStyle.*

/**
 * Code style settings provider for BigData SQL.
 * Appears in Settings > Editor > Code Style > BigData SQL
 */
class BigDataSqlCodeStyleSettingsProvider : CodeStyleSettingsProvider() {

    override fun createCustomSettings(settings: CodeStyleSettings): CustomCodeStyleSettings =
        BigDataSqlCodeStyleSettings(settings)

    override fun getConfigurableDisplayName() = "BigData SQL"

    override fun createConfigurable(
        settings: CodeStyleSettings,
        modelSettings: CodeStyleSettings
    ) = object : CodeStyleAbstractConfigurable(settings, modelSettings, "BigData SQL") {
        override fun createPanel(settings: CodeStyleSettings): CodeStyleAbstractPanel =
            BigDataSqlCodeStylePanel(HiveSqlLanguage.INSTANCE, currentSettings, settings)
    }
}

/**
 * Language-specific settings provider (for the tabbed panel in Code Style settings)
 */
class BigDataSqlLanguageCodeStyleSettingsProvider : LanguageCodeStyleSettingsProvider() {

    override fun getLanguage(): Language = HiveSqlLanguage.INSTANCE

    override fun getCodeSample(settingsType: SettingsType): String = """
-- Sample BigData SQL
WITH top_customers AS (
    SELECT customer_id, SUM(amount) AS total
    FROM orders
    WHERE status = 'completed'
    GROUP BY customer_id
    HAVING SUM(amount) > 1000
)
SELECT c.name, t.total
FROM customers c
INNER JOIN top_customers t ON c.id = t.customer_id
ORDER BY t.total DESC
LIMIT 10;
    """.trimIndent()
}

/**
 * Tabbed code style panel for BigData SQL settings.
 */
class BigDataSqlCodeStylePanel(
    language: Language,
    currentSettings: CodeStyleSettings,
    settings: CodeStyleSettings
) : TabbedLanguageCodeStylePanel(language, currentSettings, settings)

/**
 * Custom code style settings (stored per project).
 */
class BigDataSqlCodeStyleSettings(settings: CodeStyleSettings) :
    CustomCodeStyleSettings("BigDataSqlCodeStyleSettings", settings) {

    @JvmField
    var INDENT_SIZE = 4

    @JvmField
    var KEYWORD_CASE = KeywordCase.UPPER.ordinal

    @JvmField
    var COMMA_STYLE = CommaStyle.AFTER.ordinal

    enum class KeywordCase { UPPER, LOWER, ORIGINAL }
    enum class CommaStyle { BEFORE, AFTER }
}
