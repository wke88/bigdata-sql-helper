package com.github.bigdatasql.visualize

import org.abego.treelayout.Configuration.Location
import org.abego.treelayout.NodeExtentProvider
import org.abego.treelayout.TreeForTreeLayout
import org.abego.treelayout.TreeLayout
import org.abego.treelayout.util.DefaultConfiguration
import org.abego.treelayout.util.AbstractTreeForTreeLayout
import java.awt.*
import java.awt.event.MouseAdapter
import java.awt.event.MouseEvent
import java.awt.geom.Rectangle2D
import javax.swing.JPanel
import javax.swing.ToolTipManager

/**
 * DAG visualization panel using org.abego.treelayout.
 * Renders SQL execution plan as an interactive tree diagram.
 *
 * Features:
 * - Nodes color-coded by operator type (scan=green, join=blue, agg=orange, exchange=red)
 * - Click node to show details in tooltip
 * - Zoom support (Ctrl+scroll)
 */
class ExplainPlanDagPanel : JPanel() {

    private var treeLayout: TreeLayout<ExplainPlanNode>? = null
    private var rootNode: ExplainPlanNode? = null
    private var selectedNode: ExplainPlanNode? = null
    private var scale = 1.0f
    private var offsetX = 20f
    private var offsetY = 20f

    companion object {
        const val NODE_WIDTH = 180.0
        const val NODE_HEIGHT = 56.0
        const val GAP_H = 60.0   // horizontal gap between nodes
        const val GAP_V = 24.0   // vertical gap between levels
        private val FONT_TITLE = Font("SansSerif", Font.BOLD, 11)
        private val FONT_DETAIL = Font("SansSerif", Font.PLAIN, 9)
        private val COLOR_EDGE = Color(120, 120, 120)
        private val COLOR_SELECTED = Color(255, 200, 0)
    }

    init {
        background = Color(250, 250, 250)
        ToolTipManager.sharedInstance().registerComponent(this)
        setupMouseListeners()
    }

    fun setExplainPlan(root: ExplainPlanNode) {
        rootNode = root
        layoutTree(root)
        revalidate()
        repaint()
    }

    fun clearPlan() {
        rootNode = null
        treeLayout = null
        selectedNode = null
        repaint()
    }

    private fun layoutTree(root: ExplainPlanNode) {
        val treeForLayout = object : AbstractTreeForTreeLayout<ExplainPlanNode>(root) {
            override fun getParent(node: ExplainPlanNode) = node.parent
            override fun getChildrenList(node: ExplainPlanNode) = node.children
        }

        val nodeExtentProvider = object : NodeExtentProvider<ExplainPlanNode> {
            override fun getWidth(tn: ExplainPlanNode) = NODE_WIDTH
            override fun getHeight(tn: ExplainPlanNode) = NODE_HEIGHT
        }

        val config = DefaultConfiguration<ExplainPlanNode>(GAP_H, GAP_V, Location.Top)
        treeLayout = TreeLayout(treeForLayout, nodeExtentProvider, config)

        // Update preferred size based on tree bounds
        val bounds = treeLayout!!.bounds
        preferredSize = Dimension(
            (bounds.width + 2 * offsetX).toInt(),
            (bounds.height + 2 * offsetY).toInt()
        )
    }

    override fun paintComponent(g: Graphics) {
        super.paintComponent(g)
        val g2d = g as Graphics2D
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON)

        val layout = treeLayout ?: run {
            drawEmptyState(g2d)
            return
        }

        g2d.scale(scale.toDouble(), scale.toDouble())
        g2d.translate(offsetX.toDouble(), offsetY.toDouble())

        // Draw edges first (so nodes appear on top)
        drawEdges(g2d, layout)

        // Draw nodes
        ExplainPlanParser.traverseTree(layout.tree.root) { node ->
            drawNode(g2d, node, layout)
        }
    }

    private fun drawEdges(g2d: Graphics2D, layout: TreeLayout<ExplainPlanNode>) {
        g2d.color = COLOR_EDGE
        g2d.stroke = BasicStroke(1.5f)

        ExplainPlanParser.traverseTree(layout.tree.root) { node ->
            val parentBounds = layout.nodeBounds[node] ?: return@traverseTree
            val px = parentBounds.x + parentBounds.width / 2
            val py = parentBounds.y + parentBounds.height

            node.children.forEach { child ->
                val childBounds = layout.nodeBounds[child] ?: return@forEach
                val cx = childBounds.x + childBounds.width / 2
                val cy = childBounds.y

                // Draw curved edge (cubic bezier)
                val path = java.awt.geom.Path2D.Double()
                path.moveTo(px, py)
                path.curveTo(px, py + GAP_V / 2, cx, cy - GAP_V / 2, cx, cy)
                g2d.draw(path)

                // Arrow head
                drawArrowHead(g2d, cx, cy)
            }
        }
    }

    private fun drawArrowHead(g2d: Graphics2D, x: Double, y: Double) {
        val arrowSize = 6
        g2d.fillPolygon(
            intArrayOf(x.toInt(), x.toInt() - arrowSize / 2, x.toInt() + arrowSize / 2),
            intArrayOf(y.toInt(), y.toInt() - arrowSize, y.toInt() - arrowSize),
            3
        )
    }

    private fun drawNode(g2d: Graphics2D, node: ExplainPlanNode, layout: TreeLayout<ExplainPlanNode>) {
        val bounds = layout.nodeBounds[node] ?: return
        val x = bounds.x.toInt()
        val y = bounds.y.toInt()
        val w = bounds.width.toInt()
        val h = bounds.height.toInt()
        val arc = 10

        // Background fill
        g2d.color = if (node == selectedNode) COLOR_SELECTED else node.nodeColor
        g2d.fillRoundRect(x, y, w, h, arc, arc)

        // Border
        g2d.color = if (node == selectedNode) Color.ORANGE.darker() else Color(100, 100, 100)
        g2d.stroke = BasicStroke(if (node == selectedNode) 2.5f else 1.0f)
        g2d.drawRoundRect(x, y, w, h, arc, arc)

        // Operator name text
        g2d.color = Color(30, 30, 30)
        g2d.font = FONT_TITLE
        val nameText = node.shortName
        val fm = g2d.fontMetrics
        val textX = x + (w - fm.stringWidth(nameText)) / 2
        g2d.drawString(nameText, maxOf(x + 4, textX), y + 20)

        // Details text (smaller, gray)
        if (node.details.isNotBlank()) {
            g2d.color = Color(80, 80, 80)
            g2d.font = FONT_DETAIL
            val detailText = node.details.take(28)
            val dfm = g2d.fontMetrics
            val detailX = x + (w - dfm.stringWidth(detailText)) / 2
            g2d.drawString(detailText, maxOf(x + 4, detailX), y + 38)
        }
    }

    private fun drawEmptyState(g2d: Graphics2D) {
        g2d.color = Color(180, 180, 180)
        g2d.font = Font("SansSerif", Font.ITALIC, 13)
        val text = "Paste EXPLAIN output above and click 'Analyze'"
        val fm = g2d.fontMetrics
        g2d.drawString(text, (width - fm.stringWidth(text)) / 2, height / 2)
    }

    override fun getToolTipText(e: MouseEvent): String? {
        val layout = treeLayout ?: return null
        val node = findNodeAt(e.x / scale, e.y / scale, layout) ?: return null
        return buildString {
            append("<html><b>${node.operatorName}</b>")
            if (node.details.isNotBlank()) {
                append("<br/><code>${node.details.replace(",", "<br/>")}</code>")
            }
            append("</html>")
        }
    }

    private fun setupMouseListeners() {
        addMouseListener(object : MouseAdapter() {
            override fun mouseClicked(e: MouseEvent) {
                val layout = treeLayout ?: return
                val node = findNodeAt(e.x / scale, e.y / scale, layout)
                selectedNode = node
                repaint()
            }
        })

        addMouseWheelListener { e ->
            if (e.isControlDown) {
                scale = (scale * if (e.wheelRotation < 0) 1.1f else 0.9f)
                    .coerceIn(0.3f, 3.0f)
                repaint()
            }
        }
    }

    private fun findNodeAt(x: Float, y: Float, layout: TreeLayout<ExplainPlanNode>): ExplainPlanNode? {
        var found: ExplainPlanNode? = null
        ExplainPlanParser.traverseTree(layout.tree.root) { node ->
            val bounds = layout.nodeBounds[node] ?: return@traverseTree
            val adjusted = Rectangle2D.Double(
                bounds.x + offsetX, bounds.y + offsetY,
                bounds.width, bounds.height
            )
            if (adjusted.contains(x.toDouble(), y.toDouble())) {
                found = node
            }
        }
        return found
    }
}
