package net.typho.rendering_util.opengl

import net.typho.rendering_util.api.RenderContext
import org.lwjgl.opengl.GLCapabilities

abstract class GlRenderContext(
    @JvmField
    val capabilities: GLCapabilities
) : RenderContext {
    abstract val stateManager: GlStateManager

    // opengl context is managed by glfw so we don't need to do anything extra to destroy it
    override fun close() {
    }
}