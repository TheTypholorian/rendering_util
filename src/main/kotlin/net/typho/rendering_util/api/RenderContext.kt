package net.typho.rendering_util.api

import net.typho.rendering_util.opengl.GlBufferTarget
import net.typho.rendering_util.opengl.GlBufferUsage
import org.joml.Vector4f
import org.joml.Vector4fc
import java.awt.Color
import java.nio.ByteBuffer

interface RenderContext : AutoCloseable {
    fun swapBuffers()

    fun viewport(x: Int, y: Int, width: Int, height: Int)

    fun createBuffer(length: Int, target: GlBufferTarget, usage: GlBufferUsage): GpuBuffer

    fun mapBuffer(target: GlBufferTarget, slice: GpuBuffer.Slice): GpuBuffer.Mapped

    fun uploadToBuffer(target: GlBufferTarget, slice: GpuBuffer.Slice, data: ByteBuffer.() -> Unit) {
        mapBuffer(target, slice).use {
            data(it.data)
        }
    }

    fun createTexture2D(width: Int, height: Int, format: GpuTextureFormat): GpuTexture2D

    fun uploadToTexture(texture: GpuTexture2D, format: GpuTextureFormat, x: Int, y: Int, width: Int, height: Int, data: ByteBuffer)

    fun uploadToTexture(texture: GpuTexture2D, format: GpuTextureFormat, data: ByteBuffer) = uploadToTexture(texture, format, 0, 0, texture.width, texture.height, data)

    fun createVertexArray(format: GpuVertexFormat, vertexBuffer: GpuBuffer, indexBuffer: GpuBuffer?): GpuVertexArray

    fun createShader(format: GpuVertexFormat, fragmentData: List<String>, code: Map<GpuShaderType, String>): GpuShader

    fun setUniform(name: String, value: Any)

    fun clearColor(argb: Int) = clearColor(Color(argb, true))

    fun clearColor(color: Color) = clearColor(Vector4f(color.red / 255f, color.green / 255f, color.blue / 255f, color.alpha / 255f))

    fun clearColor(color: Vector4fc) = clear(color, null, null)

    fun clearDepth(depth: Double) = clear(null, depth, null)

    fun clearStencil(stencil: Int) = clear(null, null, stencil)

    fun clear(color: Vector4fc?, depth: Double?, stencil: Int?)

    fun drawIndexed(shader: GpuShader, vertexArray: GpuVertexArray, type: GpuPrimitiveType, count: Int, indexType: GpuDataType)
}