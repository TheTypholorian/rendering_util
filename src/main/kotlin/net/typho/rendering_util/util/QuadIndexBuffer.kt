package net.typho.rendering_util.util

import net.typho.rendering_util.api.GpuBuffer
import net.typho.rendering_util.api.RenderContext
import net.typho.rendering_util.opengl.GlBufferTarget
import net.typho.rendering_util.opengl.GlBufferUsage

class QuadIndexBuffer(
    @JvmField
    val context: RenderContext
) : AutoCloseable {
    var size = 1024
        private set
    var buffer = create()
        private set

    private fun create(): GpuBuffer {
        val buffer = context.createBuffer(size * 6 * Int.SIZE_BYTES, GlBufferTarget.ELEMENT_ARRAY_BUFFER, GlBufferUsage.STATIC_DRAW)
        context.uploadToBuffer(GlBufferTarget.ELEMENT_ARRAY_BUFFER, buffer.slice()) {
            // TODO potentially replace with compute shader? :aga:
            var vertex = 0

            repeat(size) {
                putInt(vertex)
                putInt(vertex + 1)
                putInt(vertex + 2)
                putInt(vertex + 2)
                putInt(vertex + 3)
                putInt(vertex)
                vertex += 4
            }
        }
        return buffer
    }

    operator fun get(quads: Int): GpuBuffer {
        if (size >= quads) {
            return buffer
        }

        val newSize = (size * 2).coerceAtLeast(quads)
        buffer.close()
        size = newSize
        buffer = create()
        return buffer
    }

    override fun close() {
        buffer.close()
    }
}