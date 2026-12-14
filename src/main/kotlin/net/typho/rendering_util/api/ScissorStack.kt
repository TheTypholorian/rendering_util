package net.typho.rendering_util.api

import net.typho.rendering_util.glfw.GlfwWindow
import java.awt.Rectangle

open class ScissorStack(
    @JvmField
    protected val window: GlfwWindow<*>
) {
    @JvmField
    protected val boxes = mutableListOf<Rectangle>()

    fun push(rect: Rectangle) = push(rect.x, rect.y, rect.width, rect.height)

    open fun push(x: Int, y: Int, width: Int, height: Int) {
        val parent = current()
        boxes.add(parent.intersection(Rectangle(x + parent.x, y + parent.y, width, height)))
    }

    open fun pop() {
        boxes.removeLast()
    }

    fun isEmpty() = boxes.isEmpty()

    open fun current() = boxes.lastOrNull() ?: Rectangle(window.framebufferSize)
}