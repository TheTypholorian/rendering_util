package net.typho.rendering_util.opengl

import net.typho.rendering_util.api.ScissorStackImpl
import net.typho.rendering_util.glfw.GlfwWindow
import net.typho.rendering_util.util.GuiRect
import org.lwjgl.opengl.GL11.*

open class GlScissorStack(
    window: GlfwWindow<*>,
    @JvmField
    val context: GlRenderContext
) : ScissorStackImpl(window) {
    init {
        glEnable(GL_SCISSOR_TEST)
    }

    override fun push(rect: GuiRect) {
        super.push(rect)
        val current = current()
        glScissor(current.minX, window.framebufferSize.height - current.maxY, current.width, current.height)
    }

    override fun pop() {
        super.pop()
        val current = current()
        glScissor(current.minX, window.framebufferSize.height - current.maxY, current.width, current.height)
    }
}