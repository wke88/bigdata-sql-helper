package com.github.bigdatasql.visualize

import com.intellij.openapi.project.DumbAware
import com.intellij.openapi.project.Project
import com.intellij.openapi.wm.ToolWindow
import com.intellij.openapi.wm.ToolWindowFactory
import com.intellij.ui.content.ContentFactory

/**
 * Factory that creates and registers the Execution Plan Visualizer tool window.
 *
 * The tool window is anchored at the bottom of the IDE and contains a single
 * [ExplainPlanPanel] as its content. It is registered as `BigData Execution Plan`
 * in plugin.xml.
 */
class ExplainPlanToolWindowFactory : ToolWindowFactory, DumbAware {

    override fun createToolWindowContent(project: Project, toolWindow: ToolWindow) {
        val explainPlanPanel = ExplainPlanPanel(project)
        val contentFactory = ContentFactory.getInstance()
        val content = contentFactory.createContent(
            explainPlanPanel,
            "Execution Plan",
            false
        )
        toolWindow.contentManager.addContent(content)
    }

    override fun shouldBeAvailable(project: Project): Boolean = true
}
