package net.typho.rendering_util.opengl

import net.typho.rendering_util.api.GpuBuffer
import net.typho.rendering_util.api.GpuResourceCounts
import org.lwjgl.opengl.GL15.glDeleteBuffers
import org.lwjgl.opengl.GL15.glUnmapBuffer
import java.nio.ByteBuffer

open class GlBuffer(
    glId0: Int,
    resourceCounts: GpuResourceCounts?,
    override val length: Int,
    isExternal: Boolean
) : GlObject(glId0, resourceCounts, isExternal), GpuBuffer {
    override fun close0() {
        glDeleteBuffers(glId)
        resourceCounts?.buffers--
    }

    override fun toString(): String {
        return "GlBuffer(length=$length, ${if (isClosed) "closed" else "id=$glId"})"
    }

    open class Mapped(
        @JvmField
        val target: GlBufferTarget,
        override val slice: GpuBuffer.Slice,
        override val data: ByteBuffer
    ) : GpuBuffer.Mapped {
        override fun close() {
            glUnmapBuffer(target.glId)
        }
    }
}