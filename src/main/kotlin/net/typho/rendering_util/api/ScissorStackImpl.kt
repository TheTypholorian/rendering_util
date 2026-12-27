package net.typho.rendering_util.api

import net.typho.rendering_util.glfw.GlfwWindow
import net.typho.rendering_util.util.GuiRect

open class ScissorStackImpl(
    @JvmField
    protected val window: GlfwWindow<*>
) : ScissorStack {
    @JvmField
    protected val stack = mutableListOf<GuiRect>()

    override val size: Int
        get() = stack.size

    override fun push(rect: GuiRect) {
        val parent = current()
        stack.add(parent.intersection(rect + parent.pos))
    }

    override fun pop() {
        stack.removeLast()
    }

    override fun current() = stack.lastOrNull() ?: GuiRect.Size(window.framebufferSize)
}