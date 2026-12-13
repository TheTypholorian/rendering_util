package net.typho.rendering_util.opengl

import net.typho.rendering_util.api.GpuBuffer
import net.typho.rendering_util.api.GpuDebugInfo
import net.typho.rendering_util.api.GpuVertexArray
import net.typho.rendering_util.api.GpuVertexFormat
import org.lwjgl.opengl.GL11.GL_VERTEX_ARRAY
import org.lwjgl.opengl.GL30.glDeleteVertexArrays
import org.lwjgl.opengl.GL43.glObjectLabel

open class GlVertexArray(
    glId0: Int,
    debugInfo: GpuDebugInfo?,
    override val format: GpuVertexFormat,
    override val vertexBuffer: GpuBuffer,
    indexBuffer: GpuBuffer?,
    isExternal: Boolean
) : GlObject(glId0, debugInfo, isExternal), GpuVertexArray {
    override var indexBuffer = indexBuffer
        internal set

    override fun debugName(name: () -> String) {
        if (debugInfo?.applyDebugNames == true) {
            glObjectLabel(GL_VERTEX_ARRAY, glId, name())
        }
    }

    override fun close0() {
        vertexBuffer.close()
        indexBuffer?.close()
        glDeleteVertexArrays(glId)
        debugInfo?.vertexArrays--
    }

    override fun toString(): String {
        return "GlVertexArray(format=$format, vertexBuffer=$vertexBuffer, indexBuffer=$indexBuffer)"
    }
}