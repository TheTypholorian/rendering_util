package net.typho.rendering_util.opengl

import net.typho.rendering_util.api.GpuBuffer
import net.typho.rendering_util.api.GpuVertexArray
import net.typho.rendering_util.api.GpuVertexFormat
import org.lwjgl.opengl.GL30.glDeleteVertexArrays

open class GlVertexArray(
    glId0: Int,
    override val format: GpuVertexFormat,
    override val vertexBuffer: GpuBuffer,
    indexBuffer: GpuBuffer?,
    isExternal: Boolean
) : GlObject(glId0, isExternal), GpuVertexArray {
    override var indexBuffer = indexBuffer
        internal set

    override fun close0() {
        vertexBuffer.close()
        indexBuffer?.close()
        glDeleteVertexArrays(glId)
    }

    override fun toString(): String {
        return "GlVertexArray(format=$format, vertexBuffer=$vertexBuffer, indexBuffer=$indexBuffer)"
    }
}