package net.typho.rendering_util.opengl

import net.typho.rendering_util.api.GpuBuffer
import net.typho.rendering_util.api.GpuResourceCounts
import net.typho.rendering_util.api.GpuVertexArray
import net.typho.rendering_util.api.GpuVertexFormat
import org.lwjgl.opengl.GL30.glDeleteVertexArrays

open class GlVertexArray(
    glId0: Int,
    resourceCounts: GpuResourceCounts?,
    override val format: GpuVertexFormat,
    override val vertexBuffer: GpuBuffer,
    indexBuffer: GpuBuffer?,
    isExternal: Boolean
) : GlObject(glId0, resourceCounts, isExternal), GpuVertexArray {
    override var indexBuffer = indexBuffer
        internal set

    override fun close0() {
        vertexBuffer.close()
        indexBuffer?.close()
        glDeleteVertexArrays(glId)
        resourceCounts?.vertexArrays--
    }

    override fun toString(): String {
        return "GlVertexArray(format=$format, vertexBuffer=$vertexBuffer, indexBuffer=$indexBuffer)"
    }
}