package net.typho.rendering_util.glfw

import net.typho.rendering_util.RenderContext
import org.lwjgl.glfw.GLFW.glfwDestroyWindow
import org.lwjgl.glfw.GLFW.glfwMakeContextCurrent

class GlfwRenderContext(
    @JvmField
    val handle: Long
) : RenderContext {
    override fun bind() {
        glfwMakeContextCurrent(handle)
    }

    override fun close() {
        glfwDestroyWindow(handle)
    }
}