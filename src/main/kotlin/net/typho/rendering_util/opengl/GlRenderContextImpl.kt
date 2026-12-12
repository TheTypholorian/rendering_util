package net.typho.rendering_util.opengl

import net.typho.rendering_util.api.GpuBuffer
import net.typho.rendering_util.api.GpuDataType
import net.typho.rendering_util.api.GpuPrimitiveType
import net.typho.rendering_util.api.GpuProgramLinkException
import net.typho.rendering_util.api.GpuResourceCounts
import net.typho.rendering_util.api.GpuShader
import net.typho.rendering_util.api.GpuShaderCompilationException
import net.typho.rendering_util.api.GpuShaderType
import net.typho.rendering_util.api.GpuTexture
import net.typho.rendering_util.api.GpuTexture2D
import net.typho.rendering_util.api.GpuTextureReadFormat
import net.typho.rendering_util.api.GpuTextureStorageFormat
import net.typho.rendering_util.api.GpuVertexArray
import net.typho.rendering_util.api.GpuVertexElement
import net.typho.rendering_util.api.GpuVertexFormat
import net.typho.rendering_util.api.RenderPass
import net.typho.rendering_util.api.RenderPipeline
import net.typho.rendering_util.api.RenderSetup
import net.typho.rendering_util.util.QuadIndexBuffer
import org.joml.Vector4fc
import org.lwjgl.glfw.GLFW.glfwSwapBuffers
import org.lwjgl.opengl.GL11.GL_TRUE
import org.lwjgl.opengl.GL15.glBufferData
import org.lwjgl.opengl.GL15.glGenBuffers
import org.lwjgl.opengl.GL20.*
import org.lwjgl.opengl.GL30.*
import org.lwjgl.opengl.GL42.glTexStorage2D
import org.lwjgl.opengl.GL44.glBufferStorage
import org.lwjgl.opengl.GLCapabilities
import java.nio.ByteBuffer

open class GlRenderContextImpl(
    @JvmField
    protected val window: Long,
    capabilities: GLCapabilities
) : GlRenderContext(capabilities) {
    override val resourceCounts = GpuResourceCounts()
    override val quadIndexBuffer by lazy { QuadIndexBuffer(this) }
    override val stateManager = GlStateManager.Impl()

    override fun swapBuffers() {
        glfwSwapBuffers(window)
    }

    override fun viewport(x: Int, y: Int, width: Int, height: Int) {
        glViewport(x, y, width, height)
    }

    override fun createBuffer(
        length: Int,
        target: GlBufferTarget,
        usage: GlBufferUsage // TODO
    ): GpuBuffer {
        resourceCounts.buffers++
        val buffer = GlBuffer(glGenBuffers(), resourceCounts, length, false)
        stateManager[target] = buffer

        if (capabilities.GL_ARB_buffer_storage) {
            glBufferStorage(target.glId, length.toLong(), GL_MAP_WRITE_BIT)
        } else {
            glBufferData(target.glId, length.toLong(), usage.glId)
        }

        return buffer
    }

    override fun mapBuffer(target: GlBufferTarget, slice: GpuBuffer.Slice): GpuBuffer.Mapped {
        stateManager[target] = slice.buffer
        val buffer = glMapBufferRange(target.glId, slice.offset.toLong(), slice.length.toLong(), GL_MAP_WRITE_BIT)
        buffer ?: throw IllegalStateException("Unable to map buffer slice $buffer")
        return GlBuffer.Mapped(target, slice, buffer)
    }

    override fun createTexture2D(width: Int, height: Int, format: GpuTextureStorageFormat): GpuTexture2D {
        resourceCounts.texture2Ds++
        val texture = GlTexture2D(glGenTextures(), resourceCounts, width, height, false)
        stateManager.texture2D = texture

        if (capabilities.GL_ARB_texture_storage) {
            glTexStorage2D(GL_TEXTURE_2D, 1, format.glId, width, height)
        } else {
            glTexImage2D(GL_TEXTURE_2D, 1, format.glId, width, height, 0, 0, 0, 0L)
        }

        return texture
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
        stateManager.texture2D = texture
        glTexSubImage2D(GL_TEXTURE_2D, 0, x, y, width, height, format.glId, format.componentType.glId, data)
    }

    override fun createVertexArray(
        format: GpuVertexFormat,
        vertexBuffer: GpuBuffer,
        indexBuffer: GpuBuffer?
    ): GpuVertexArray {
        resourceCounts.vertexArrays++
        val array = GlVertexArray(glGenVertexArrays(), resourceCounts, format, vertexBuffer, indexBuffer, false)
        stateManager.vertexArray = array
        stateManager[GlBufferTarget.ARRAY_BUFFER] = vertexBuffer
        glBindBuffer(GL_ELEMENT_ARRAY_BUFFER, (indexBuffer as GlBuffer?).glId)

        val stride = format.stride
        var offset = 0L

        format.elements.forEachIndexed { index, element ->
            when (element.interpretation) {
                GpuVertexElement.Interpretation.REGULAR -> {
                    glVertexAttribPointer(index, element.count, element.type.glId, false, stride, offset)
                }
                GpuVertexElement.Interpretation.NORMALIZED -> {
                    glVertexAttribPointer(index, element.count, element.type.glId, true, stride, offset)
                }
                GpuVertexElement.Interpretation.INTEGER -> {
                    glVertexAttribIPointer(index, element.count, element.type.glId, stride, offset)
                }
            }

            glEnableVertexAttribArray(index)
            offset += element.type.size * element.count + element.padding
        }

        return array
    }

    override fun createShader(format: GpuVertexFormat, fragmentData: List<String>, code: Map<GpuShaderType, String>): GpuShader {
        val shaders = code.mapValues { (type, code) ->
            val id = glCreateShader(type.glId)
            glShaderSource(id, code)
            glCompileShader(id)
            val status = glGetShaderi(id, GL_COMPILE_STATUS)

            if (status != GL_TRUE) {
                throw GpuShaderCompilationException(type, glGetShaderInfoLog(id))
            }

            id
        }
        val program = glCreateProgram()

        shaders.forEach { (type, id) -> glAttachShader(program, id) }
        format.elements.forEachIndexed { index, element ->
            glBindAttribLocation(program, index, element.name)
        }
        fragmentData.forEachIndexed { index, name ->
            glBindFragDataLocation(program, index, name)
        }

        glLinkProgram(program)

        val status = glGetProgrami(program, GL_LINK_STATUS)

        if (status != GL_TRUE) {
            throw GpuProgramLinkException(glGetProgramInfoLog(program))
        }

        shaders.forEach { (type, id) -> glDeleteShader(id) }

        resourceCounts.shaders++
        return GlShader(program, resourceCounts, format, false)
    }

    override fun createPipeline(setup: RenderSetup): RenderPipeline {
        return GlRenderPipeline(setup)
    }

    override fun createPass(pipeline: RenderPipeline): RenderPass {
        return GlRenderPass(this, pipeline)
    }

    override fun clear(color: Vector4fc?, depth: Double?, stencil: Int?) {
        var mask = 0

        color?.let {
            stateManager.clearColor = it
            mask = mask or GL_COLOR_BUFFER_BIT
        }

        depth?.let {
            stateManager.clearDepth = it
            mask = mask or GL_DEPTH_BUFFER_BIT
        }

        stencil?.let {
            stateManager.clearStencil = it
            mask = mask or GL_STENCIL_BUFFER_BIT
        }

        if (mask == 0) {
            throw IllegalArgumentException("Must specify at least one channel to clear")
        }

        glClear(mask)
    }

    override fun toString(): String {
        return "GlRenderContextImpl(window=$window)"
    }
}