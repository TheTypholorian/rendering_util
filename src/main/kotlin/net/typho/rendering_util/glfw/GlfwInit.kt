package net.typho.rendering_util.glfw

import org.lwjgl.glfw.GLFW.glfwInit
import org.lwjgl.glfw.GLFW.glfwTerminate
import org.lwjgl.glfw.GLFWErrorCallback

object GlfwInit : AutoCloseable {
    init {
        GLFWErrorCallback.createPrint(System.err).set()

        if (!glfwInit()) {
            throw IllegalStateException("GLFW initialize failed")
        }
    }

    fun ensureInitialized() {
    }

    override fun close() {
        GlfwCursors.close()
        glfwTerminate()
    }
}