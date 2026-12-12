package net.typho.rendering_util.vulkan

import net.typho.rendering_util.api.GpuBuffer
import net.typho.rendering_util.api.GpuDataType
import net.typho.rendering_util.api.GpuPrimitiveType
import net.typho.rendering_util.api.GpuResourceCounts
import net.typho.rendering_util.api.GpuShader
import net.typho.rendering_util.api.GpuShaderType
import net.typho.rendering_util.api.GpuTexture2D
import net.typho.rendering_util.api.GpuTextureReadFormat
import net.typho.rendering_util.api.GpuTextureStorageFormat
import net.typho.rendering_util.api.GpuVertexArray
import net.typho.rendering_util.api.GpuVertexFormat
import net.typho.rendering_util.api.RenderPass
import net.typho.rendering_util.api.RenderPipeline
import net.typho.rendering_util.api.RenderSetup
import net.typho.rendering_util.opengl.GlBufferTarget
import net.typho.rendering_util.opengl.GlBufferUsage
import net.typho.rendering_util.util.QuadIndexBuffer
import org.joml.Vector4fc
import org.lwjgl.vulkan.VkInstance
import java.nio.ByteBuffer

open class VkRenderContextImpl(
    instance: VkInstance,
    surface: Long
) : VkRenderContext(instance, surface) {
    override val resourceCounts = GpuResourceCounts()
    override val quadIndexBuffer by lazy { QuadIndexBuffer(this) }

    override fun swapBuffers() {
        TODO("Not yet implemented")
    }

    override fun viewport(x: Int, y: Int, width: Int, height: Int) {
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

    override fun createShader(
        format: GpuVertexFormat,
        fragmentData: List<String>,
        code: Map<GpuShaderType, String>
    ): GpuShader {
        TODO("Not yet implemented")
    }

    override fun createPipeline(setup: RenderSetup): RenderPipeline {
        TODO("Not yet implemented")
    }

    override fun createPass(pipeline: RenderPipeline): RenderPass {
        TODO("Not yet implemented")
    }

    override fun clear(color: Vector4fc?, depth: Double?, stencil: Int?) {
        TODO("Not yet implemented")
    }
}