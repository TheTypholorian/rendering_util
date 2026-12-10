package net.typho.rendering_util.opengl

import net.typho.rendering_util.api.GpuBuffer
import org.lwjgl.opengl.GL15.glDeleteBuffers

open class GlBuffer(
    glId0: Int,
    override val length: Int,
    isExternal: Boolean
) : GlObject(glId0, isExternal), GpuBuffer {
    override fun close0() {
        glDeleteBuffers(glId)
    }
}