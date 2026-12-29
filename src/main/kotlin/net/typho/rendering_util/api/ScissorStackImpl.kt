package net.typho.rendering_util.api

import net.typho.rendering_util.glfw.GlfwWindow
import net.typho.standard_util.gui.GuiRect

open class ScissorStackImpl(
    @JvmField
    protected val window: GlfwWindow<*>
) : ScissorStack {
    data class Element(
        @JvmField
        val rect: GuiRect,
        @JvmField
        val visible: GuiRect
    )

    @JvmField
    protected val stack = mutableListOf<Element>()

    override val size: Int
        get() = stack.size

    override fun push(rect: GuiRect) {
        val parent = current()
        val rect = rect + parent.pos
        stack.add(Element(rect, parent.intersection(rect)))
    }

    override fun pop() {
        stack.removeLast()
    }

    override fun last() = stack.lastOrNull()?.rect

    override fun current() = stack.lastOrNull()?.visible ?: GuiRect.Size(window.framebufferSize)
}