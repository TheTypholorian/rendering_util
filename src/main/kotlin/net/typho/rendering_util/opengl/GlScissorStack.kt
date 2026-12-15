package net.typho.rendering_util.opengl

import net.typho.rendering_util.api.ScissorStack
import net.typho.rendering_util.glfw.GlfwWindow
import org.lwjgl.opengl.GL11.*

open class GlScissorStack(
    window: GlfwWindow<*>,
    @JvmField
    val context: GlRenderContext
) : ScissorStack(window) {
    init {
        glEnable(GL_SCISSOR_TEST)
    }

    override fun push(x: Int, y: Int, width: Int, height: Int) {
        super.push(x, y, width, height)
        val current = current()
        glScissor(current.minX, current.minY, current.width, current.height)
    }

    override fun pop() {
        super.pop()
        val current = current()
        glScissor(current.minX, current.minY, current.width, current.height)
    }
}