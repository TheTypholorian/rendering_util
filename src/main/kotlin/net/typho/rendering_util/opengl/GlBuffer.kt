package net.typho.rendering_util.opengl

import net.typho.rendering_util.api.GpuBuffer
import net.typho.rendering_util.api.GpuDebugInfo
import org.lwjgl.opengl.GL15.glDeleteBuffers
import org.lwjgl.opengl.GL15.glUnmapBuffer
import org.lwjgl.opengl.GL43.GL_BUFFER
import org.lwjgl.opengl.GL43.glObjectLabel
import java.nio.ByteBuffer

open class GlBuffer(
    glId0: Int,
    debugInfo: GpuDebugInfo?,
    override val length: Int,
    isExternal: Boolean
) : GlObject(glId0, debugInfo, isExternal), GpuBuffer {
    override fun close0() {
        glDeleteBuffers(glId)
        debugInfo?.buffers--
    }

    override fun debugName(name: () -> String) {
        if (debugInfo?.applyDebugNames == true) {
            glObjectLabel(GL_BUFFER, glId, name())
        }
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
        var isClosed = false
            protected set

        override fun close() {
            if (!isClosed) {
                glUnmapBuffer(target.glId)
                isClosed = true
            }
        }
    }
}