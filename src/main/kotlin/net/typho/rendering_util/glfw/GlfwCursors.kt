package net.typho.rendering_util.glfw

import org.lwjgl.glfw.GLFW.*

object GlfwCursors : AutoCloseable {
    @JvmField
    val default = glfwCreateStandardCursor(GLFW_ARROW_CURSOR)
    @JvmField
    val textCaret = glfwCreateStandardCursor(GLFW_IBEAM_CURSOR)
    @JvmField
    val crosshair = glfwCreateStandardCursor(GLFW_CROSSHAIR_CURSOR)
    @JvmField
    val hand = glfwCreateStandardCursor(GLFW_HAND_CURSOR)
    @JvmField
    val hResize = glfwCreateStandardCursor(GLFW_HRESIZE_CURSOR)
    @JvmField
    val vResize = glfwCreateStandardCursor(GLFW_VRESIZE_CURSOR)
    @JvmField
    val nwResize = glfwCreateStandardCursor(GLFW_RESIZE_NWSE_CURSOR)
    @JvmField
    val neResize = glfwCreateStandardCursor(GLFW_RESIZE_NESW_CURSOR)
    @JvmField
    val allResize = glfwCreateStandardCursor(GLFW_RESIZE_ALL_CURSOR)
    @JvmField
    val notAllowed = glfwCreateStandardCursor(GLFW_NOT_ALLOWED_CURSOR)

    override fun close() {
        glfwDestroyCursor(default)
        glfwDestroyCursor(textCaret)
        glfwDestroyCursor(crosshair)
        glfwDestroyCursor(hand)
        glfwDestroyCursor(hResize)
        glfwDestroyCursor(vResize)
        glfwDestroyCursor(nwResize)
        glfwDestroyCursor(neResize)
        glfwDestroyCursor(allResize)
        glfwDestroyCursor(notAllowed)
    }
}