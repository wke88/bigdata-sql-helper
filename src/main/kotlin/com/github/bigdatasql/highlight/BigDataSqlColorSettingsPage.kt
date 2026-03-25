package com.github.bigdatasql.highlight

import com.intellij.application.options.colors.ColorSettingsUtil
import com.intellij.openapi.editor.colors.TextAttributesKey
import com.intellij.openapi.fileTypes.SyntaxHighlighter
import com.intellij.openapi.options.colors.AttributesDescriptor
import com.intellij.openapi.options.colors.ColorDescriptor
import com.intellij.openapi.options.colors.ColorSettingsPage
import com.github.bigdatasql.dialect.hive.HiveSqlLanguage
import javax.swing.Icon

/**
 * Color settings page for the IDE color scheme settings.
 * Allows users to customize BigData SQL syntax colors.
 */
class BigDataSqlColorSettingsPage : ColorSettingsPage {

    companion object {
        private val ATTRIBUTES = arrayOf(
            AttributesDescriptor("Keyword", BigDataSqlSyntaxHighlighter.KEYWORD),
            AttributesDescriptor("Function", BigDataSqlSyntaxHighlighter.FUNCTION),
            AttributesDescriptor("String", BigDataSqlSyntaxHighlighter.STRING),
            AttributesDescriptor("Number", BigDataSqlSyntaxHighlighter.NUMBER),
            AttributesDescriptor("Line comment", BigDataSqlSyntaxHighlighter.LINE_COMMENT),
            AttributesDescriptor("Block comment", BigDataSqlSyntaxHighlighter.BLOCK_COMMENT),
            AttributesDescriptor("Operation sign", BigDataSqlSyntaxHighlighter.OPERATION_SIGN),
            AttributesDescriptor("Parentheses", BigDataSqlSyntaxHighlighter.PARENTHESES),
            AttributesDescriptor("Brackets", BigDataSqlSyntaxHighlighter.BRACKETS),
            AttributesDescriptor("Comma", BigDataSqlSyntaxHighlighter.COMMA),
            AttributesDescriptor("Dot", BigDataSqlSyntaxHighlighter.DOT),
            AttributesDescriptor("Identifier", BigDataSqlSyntaxHighlighter.IDENTIFIER),
            AttributesDescriptor("Bad character", BigDataSqlSyntaxHighlighter.BAD_CHARACTER),
        )

        private val DEMO_TEXT = """
-- BigData SQL Helper — Color Settings Demo
/* Block comment example */

WITH customer_orders AS (
    SELECT
        c.customer_id,
        c.name AS customer_name,
        COUNT(o.order_id) AS order_count,
        SUM(o.amount) AS total_amount
    FROM customers c
    INNER JOIN orders o ON c.customer_id = o.customer_id
    WHERE o.created_date >= DATE '2024-01-01'
    GROUP BY c.customer_id, c.name
    HAVING COUNT(o.order_id) > 5
)
SELECT *
FROM customer_orders
ORDER BY total_amount DESC
LIMIT 100;

-- Hive-specific: LATERAL VIEW with EXPLODE
SELECT t.id, tag
FROM my_table t
LATERAL VIEW EXPLODE(tags_array) tag_table AS tag
WHERE t.status = 'active';

-- Window functions
SELECT
    user_id,
    event_time,
    ROW_NUMBER() OVER (PARTITION BY user_id ORDER BY event_time) AS rn
FROM events
WHERE event_type = 'click';
        """.trimIndent()
    }

    override fun getAttributeDescriptors(): Array<AttributesDescriptor> = ATTRIBUTES

    override fun getColorDescriptors(): Array<ColorDescriptor> = ColorDescriptor.EMPTY_ARRAY

    override fun getDisplayName(): String = "BigData SQL"

    override fun getIcon(): Icon = com.github.bigdatasql.BigDataSqlIcons.HIVE_FILE

    override fun getHighlighter(): SyntaxHighlighter =
        BigDataSqlSyntaxHighlighterFactory.createHighlighterForLanguage(HiveSqlLanguage.INSTANCE)

    override fun getDemoText(): String = DEMO_TEXT

    override fun getAdditionalHighlightingTagToDescriptorMap(): Map<String, TextAttributesKey>? = null
}
