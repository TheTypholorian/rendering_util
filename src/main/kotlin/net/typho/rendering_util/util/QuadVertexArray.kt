package net.typho.rendering_util.util

import net.typho.rendering_util.api.GpuBuffer
import net.typho.rendering_util.api.GpuVertexArray
import net.typho.rendering_util.api.GpuVertexFormat
import net.typho.rendering_util.api.RenderContext
import net.typho.rendering_util.opengl.GlBufferTarget
import net.typho.rendering_util.opengl.GlBufferUsage

class QuadVertexArray private constructor(
    @JvmField
    val format: GpuVertexFormat,
    @JvmField
    val vertexBuffer: GpuBuffer,
    @JvmField
    val indexCount: Int,
    @JvmField
    val indexBuffer: QuadIndexBuffer,
    private var vertexArray: GpuVertexArray?
) : AutoCloseable {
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

    constructor(
        format: GpuVertexFormat,
        vertexBuffer: GpuBuffer,
        indexCount: Int,
        indexBuffer: QuadIndexBuffer
    ) : this(format, vertexBuffer, indexCount, indexBuffer, null)

    fun get(): GpuVertexArray {
        val vertexArray = vertexArray

        if (vertexArray == null) {
            return createVertexArray().also { this.vertexArray = it }
        } else if (vertexArray.indexBuffer != indexBuffer.buffer) {
            vertexArray.close()
            this.vertexArray = createVertexArray()
        }

        return vertexArray
    }

    private fun createVertexArray(): GpuVertexArray {
        return indexBuffer.context.createVertexArray(format, vertexBuffer, indexBuffer[indexCount])
    }

    fun reallocate(vertexBytes: Int, indexCount: Int): QuadVertexArray? {
        if (vertexBuffer.length < vertexBytes) {
            close()
            return null
        }

        return QuadVertexArray(format, vertexBuffer, indexCount, indexBuffer, vertexArray)
    }

    override fun close() {
        vertexArray?.close()
        vertexBuffer.close()
    }
}