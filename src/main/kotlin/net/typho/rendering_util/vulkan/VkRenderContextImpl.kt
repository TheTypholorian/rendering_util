package net.typho.rendering_util.vulkan

import net.typho.rendering_util.api.*
import net.typho.rendering_util.glfw.GlfwWindow
import net.typho.rendering_util.opengl.GlBufferTarget
import net.typho.rendering_util.opengl.GlBufferUsage
import net.typho.rendering_util.util.Color
import net.typho.rendering_util.util.QuadIndexBuffer
import org.lwjgl.vulkan.VkInstance
import java.nio.ByteBuffer

open class VkRenderContextImpl(
    debug: Boolean,
    instance: VkInstance,
    surface: Long
) : VkRenderContext(instance, surface) {
    override val debugInfo = GpuDebugInfo(debug)
    override val quadIndexBuffer by lazy { QuadIndexBuffer(this) }

    override fun swapBuffers(window: GlfwWindow<*>) {
        TODO("Not yet implemented")
    }

    override fun viewport(x: Int, y: Int, width: Int, height: Int) {
        TODO("Not yet implemented")
    }

    override fun createScissor(window: GlfwWindow<*>): ScissorStack {
        TODO("Not yet implemented")
    }

    override fun createBuffer(
        length: Int,
        target: GlBufferTarget,
        usage: GlBufferUsage
    ): GpuBuffer {
        TODO("Not yet implemented")
    }

    override fun mapBuffer(
        target: GlBufferTarget,
        slice: GpuBuffer.Slice
    ): GpuBuffer.Mapped {
        TODO("Not yet implemented")
    }

    override fun createTexture2D(
        width: Int,
        height: Int,
        format: GpuTextureStorageFormat
    ): GpuTexture2D {
        TODO("Not yet implemented")
    }

    override fun uploadToTexture(
        texture: GpuTexture2D,
        format: GpuTextureReadFormat,
        x: Int,
        y: Int,
        width: Int,
        height: Int,
        data: ByteBuffer
    ) {
        TODO("Not yet implemented")
    }

    override fun createVertexArray(
        format: GpuVertexFormat,
        vertexBuffer: GpuBuffer,
        indexBuffer: GpuBuffer?
    ): GpuVertexArray {
        TODO("Not yet implemented")
    }

    override fun <I : ShaderInterface> createShader(
        format: GpuVertexFormat,
        fragmentData: List<String>,
        code: Map<GpuShaderType, String>,
        `interface`: ShaderInterface.Constructor<I>,
        name: String?
    ): GpuShader<I> {
        TODO("Not yet implemented")
    }

    override fun createPipeline(setup: RenderSetup): RenderPipeline {
        TODO("Not yet implemented")
    }

    override fun createPass(pipeline: RenderPipeline): RenderPass {
        TODO("Not yet implemented")
    }

    override fun clear(color: Color?, depth: Double?, stencil: Int?) {
        TODO("Not yet implemented")
    }
}