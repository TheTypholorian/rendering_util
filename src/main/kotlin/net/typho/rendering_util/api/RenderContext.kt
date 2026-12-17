package net.typho.rendering_util.api

import net.typho.rendering_util.glfw.GlfwWindow
import net.typho.rendering_util.opengl.GlBufferTarget
import net.typho.rendering_util.opengl.GlBufferUsage
import net.typho.rendering_util.util.Color
import net.typho.rendering_util.util.QuadIndexBuffer
import net.typho.rendering_util.util.wrapDirectBuffer
import org.lwjgl.stb.STBImage.*
import java.io.IOException
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.file.Path
import kotlin.io.path.readBytes

interface RenderContext : AutoCloseable {
    val debugInfo: GpuDebugInfo
    val quadIndexBuffer: QuadIndexBuffer

    override fun close() {
        quadIndexBuffer.close()
        debugInfo.ensureEmpty("Not all gpu resources in context $this were freed before closing")
    }

    fun swapBuffers(window: GlfwWindow<*>)

    fun viewport(x: Int, y: Int, width: Int, height: Int)

    /**
     * Should only be called once per window, so state can be cached in the ScissorStack instance.
     */
    fun createScissor(window: GlfwWindow<*>): ScissorStack

    fun createBuffer(length: Int, target: GlBufferTarget, usage: GlBufferUsage): GpuBuffer

    fun mapBuffer(target: GlBufferTarget, slice: GpuBuffer.Slice): GpuBuffer.Mapped

    fun uploadToBuffer(target: GlBufferTarget, slice: GpuBuffer.Slice, data: ByteBuffer.() -> Unit) {
        mapBuffer(target, slice).use {
            data(it.data)
        }
    }

    fun createTexture2D(width: Int, height: Int, format: GpuTextureStorageFormat): GpuTexture2D

    fun createTextureFromFile(buffer: ByteBuffer, format: GpuTextureStorageFormat): GpuTexture2D {
        val width = IntArray(1)
        val height = IntArray(1)
        val channels = IntArray(1)
        stbi_set_flip_vertically_on_load(true)
        val data = stbi_load_from_memory(buffer, width, height, channels, 4) ?: throw IOException("Error reading image from file: ${stbi_failure_reason()?.trim()}")
        val texture = createTexture2D(width[0], height[0], format)
        uploadToTexture(texture, GpuTextureReadFormat.RGBA_UBYTE, data)
        stbi_image_free(data)
        return texture
    }

    fun createTextureFromFile(path: Path, format: GpuTextureStorageFormat): GpuTexture2D {
        return createTextureFromFile(path.readBytes().wrapDirectBuffer(), format)
    }

    // TODO texture layers
    fun uploadToTexture(texture: GpuTexture2D, format: GpuTextureReadFormat, x: Int, y: Int, width: Int, height: Int, data: ByteBuffer)

    fun uploadToTexture(texture: GpuTexture2D, format: GpuTextureReadFormat, data: ByteBuffer) = uploadToTexture(texture, format, 0, 0, texture.width, texture.height, data)

    fun uploadToTexture(texture: GpuTexture2D, format: GpuTextureReadFormat, x: Int, y: Int, width: Int, height: Int, data: ByteBuffer.() -> Unit) {
        val buffer = ByteBuffer.allocateDirect(width * height * format.componentCount * format.componentType.size).order(ByteOrder.nativeOrder())
        data(buffer)
        uploadToTexture(texture, format, x, y, width, height, buffer.flip())
    }

    fun uploadToTexture(texture: GpuTexture2D, format: GpuTextureReadFormat, data: ByteBuffer.() -> Unit) = uploadToTexture(texture, format, 0, 0, texture.width, texture.height, data)

    fun createVertexArray(format: GpuVertexFormat, vertexBuffer: GpuBuffer, indexBuffer: GpuBuffer?): GpuVertexArray

    fun <I : ShaderInterface> createShader(format: GpuVertexFormat, fragmentData: List<String>, code: Map<GpuShaderType, String>, `interface`: ShaderInterface.Constructor<I>, name: String?): GpuShader<I>

    fun <I : ShaderInterface> createPipeline(setup: RenderSetup<I>): RenderPipeline<I>

    fun <I : ShaderInterface> createPass(pipeline: RenderPipeline<I>): RenderPass<I>

    fun clearColor(color: Color) = clear(color, null, null)

    fun clearDepth(depth: Double) = clear(null, depth, null)

    fun clearStencil(stencil: Int) = clear(null, null, stencil)

    fun clear(color: Color?, depth: Double?, stencil: Int?)
}