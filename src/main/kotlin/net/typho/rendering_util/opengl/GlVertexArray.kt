package net.typho.rendering_util.opengl

import net.typho.rendering_util.api.GpuVertexArray
import net.typho.rendering_util.api.GpuVertexFormat

open class GlVertexArray(
    glId0: Int,
    override val format: GpuVertexFormat,
    override val vertexBuffer: GlBuffer,
    indexBuffer: GlBuffer?,
    isExternal: Boolean
) : GlObject(glId0, isExternal), GpuVertexArray {
    override var indexBuffer = indexBuffer
        internal set

    override fun close0() {
        vertexBuffer.close()
        indexBuffer?.close()
    }
}