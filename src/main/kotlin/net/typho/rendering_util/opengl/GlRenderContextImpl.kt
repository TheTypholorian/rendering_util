package net.typho.rendering_util.opengl

import net.typho.rendering_util.api.GpuBuffer
import org.lwjgl.opengl.GL15.glBufferData
import org.lwjgl.opengl.GL15.glGenBuffers
import org.lwjgl.opengl.GL44.glBufferStorage
import org.lwjgl.opengl.GLCapabilities

class GlRenderContextImpl(
    capabilities: GLCapabilities
) : GlRenderContext(capabilities) {
    override val stateManager = GlStateManager.Impl()

    override fun createBuffer(
        length: Int,
        target: GlBufferTarget,
        usage: GlBufferUsage
    ): GpuBuffer {
        val buffer = GlBuffer(glGenBuffers(), length, false)
        stateManager[target] = buffer

        if (capabilities.GL_ARB_buffer_storage) {
            glBufferStorage(target.id, length.toLong(), usage.id)
        } else {
            glBufferData(target.id, length.toLong(), usage.id)
        }

        return buffer
    }
}