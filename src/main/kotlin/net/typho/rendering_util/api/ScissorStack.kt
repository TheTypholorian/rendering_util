package net.typho.rendering_util.api

import net.typho.rendering_util.glfw.GlfwWindow
import net.typho.rendering_util.util.GuiRect

open class ScissorStack(
    @JvmField
    protected val window: GlfwWindow<*>
) {
    @JvmField
    protected val boxes = mutableListOf<GuiRect>()

    fun push(rect: GuiRect) = push(rect.minX, rect.minY, rect.width, rect.height)

    open fun push(x: Int, y: Int, width: Int, height: Int) {
        val parent = current()
        boxes.add(parent.intersection(GuiRect.PosSize(x + parent.minX, y + parent.minY, width, height)))
    }

    open fun pop() {
        boxes.removeLast()
    }

    fun isEmpty() = boxes.isEmpty()

    open fun current() = boxes.lastOrNull() ?: GuiRect.Size(window.framebufferSize)
}