package net.typho.rendering_util.vulkan

import net.typho.rendering_util.opengl.GlfwHintBuilder
import org.lwjgl.glfw.GLFW.*

open class VkContextBuilder : GlfwHintBuilder<VkContextBuilder>() {
    init {
        hint(GLFW_CLIENT_API, GLFW_NO_API)
    }

    public override fun applyHints() = super.applyHints()
}