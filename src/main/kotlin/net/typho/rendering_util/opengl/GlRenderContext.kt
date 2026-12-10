package net.typho.rendering_util.opengl

import net.typho.rendering_util.api.GpuBuffer
import net.typho.rendering_util.api.GpuShaderType
import net.typho.rendering_util.api.GpuVertexFormat
import net.typho.rendering_util.api.RenderContext
import org.lwjgl.opengl.GL15.glBufferSubData
import org.lwjgl.opengl.GL15.nglBufferSubData
import org.lwjgl.opengl.GLCapabilities
import java.nio.ByteBuffer
import java.nio.ByteOrder

abstract class GlRenderContext(
    @JvmField
    val capabilities: GLCapabilities
) : RenderContext {
    abstract val stateManager: GlStateManager

    abstract override fun createBuffer(length: Int, target: GlBufferTarget, usage: GlBufferUsage): GlBuffer

    abstract override fun createVertexArray(vertexBuffer: GpuBuffer, format: GpuVertexFormat, indexBuffer: GpuBuffer?): GlVertexArray

    abstract override fun createShader(
        format: GpuVertexFormat,
        fragmentData: List<String>,
        code: Map<GpuShaderType, String>
    ): GlShader

    fun upload(buffer: GlBuffer, target: GlBufferTarget, pointer: Long) = upload(buffer, target, pointer, 0L, buffer.length.toLong())

    fun upload(buffer: GlBuffer, target: GlBufferTarget, pointer: Long, dstOffset: Long, length: Long) {
        stateManager[target] = buffer
        nglBufferSubData(target.glId, dstOffset, length, pointer)
    }

    @JvmOverloads
    fun upload(buffer: GlBuffer, target: GlBufferTarget, data: ByteBuffer, dstOffset: Long = 0L) {
        stateManager[target] = buffer
        glBufferSubData(target.glId, dstOffset, data)
    }

    fun upload(buffer: GlBuffer, target: GlBufferTarget, data: ByteBuffer.() -> Unit) = upload(buffer, target, data, 0L, buffer.length)

    fun upload(buffer: GlBuffer, target: GlBufferTarget, data: ByteBuffer.() -> Unit, dstOffset: Long, length: Int) {
        val byteBuffer = ByteBuffer.allocateDirect(length).order(ByteOrder.nativeOrder())
        data(byteBuffer)
        upload(buffer, target, byteBuffer.flip(), dstOffset)
    }
}