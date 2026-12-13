package net.typho.rendering_util.util

import net.typho.rendering_util.api.GpuBuffer
import net.typho.rendering_util.api.GpuVertexArray
import net.typho.rendering_util.api.GpuVertexFormat
import net.typho.rendering_util.api.RenderContext
import net.typho.rendering_util.opengl.GlBufferTarget
import net.typho.rendering_util.opengl.GlBufferUsage

class QuadVertexArray(
    @JvmField
    val format: GpuVertexFormat,
    @JvmField
    val vertexBuffer: GpuBuffer,
    @JvmField
    val indexCount: Int,
    @JvmField
    val indexBuffer: QuadIndexBuffer
) : AutoCloseable {
    private var vertexArray = createVertexArray()

    constructor(
        context: RenderContext,
        format: GpuVertexFormat,
        usage: GlBufferUsage,
        quadCount: Int
    ) : this(
        format,
        context.createBuffer(format * quadCount * 4, GlBufferTarget.ARRAY_BUFFER, usage),
        quadCount * 6,
        context.quadIndexBuffer
    )

    fun get(): GpuVertexArray {
        if (vertexArray.indexBuffer != indexBuffer.buffer) {
            vertexArray.close()
            vertexArray = createVertexArray()
        }

        return vertexArray
    }

    private fun createVertexArray(): GpuVertexArray {
        return indexBuffer.context.createVertexArray(format, vertexBuffer, indexBuffer[indexCount])
    }

    override fun close() {
        vertexArray.close()
        vertexBuffer.close()
    }
}