package net.typho.rendering_util.opengl

import net.typho.rendering_util.api.GpuBuffer
import net.typho.rendering_util.api.GpuProgramLinkException
import net.typho.rendering_util.api.GpuShaderCompilationException
import net.typho.rendering_util.api.GpuShaderType
import net.typho.rendering_util.api.GpuVertexElement
import net.typho.rendering_util.api.GpuVertexFormat
import org.joml.Vector4fc
import org.lwjgl.opengl.GL11.GL_TRUE
import org.lwjgl.opengl.GL15.glBufferData
import org.lwjgl.opengl.GL15.glGenBuffers
import org.lwjgl.opengl.GL20.*
import org.lwjgl.opengl.GL30.glBindFragDataLocation
import org.lwjgl.opengl.GL30.glGenVertexArrays
import org.lwjgl.opengl.GL30.glVertexAttribIPointer
import org.lwjgl.opengl.GL44.GL_DYNAMIC_STORAGE_BIT
import org.lwjgl.opengl.GL44.glBufferStorage
import org.lwjgl.opengl.GLCapabilities

class GlRenderContextImpl(
    capabilities: GLCapabilities
) : GlRenderContext(capabilities) {
    override val stateManager = GlStateManager.Impl()

    override fun createBuffer(
        length: Int,
        target: GlBufferTarget,
        usage: GlBufferUsage
    ): GlBuffer {
        val buffer = GlBuffer(glGenBuffers(), length, false)
        stateManager[target] = buffer

        if (capabilities.GL_ARB_buffer_storage) {
            glBufferStorage(target.glId, length.toLong(), GL_DYNAMIC_STORAGE_BIT) // TODO
        } else {
            glBufferData(target.glId, length.toLong(), usage.glId)
        }

        return buffer
    }

    override fun createVertexArray(
        vertexBuffer: GpuBuffer,
        format: GpuVertexFormat,
        indexBuffer: GpuBuffer?
    ): GlVertexArray {
        val array = GlVertexArray(glGenVertexArrays(), format, vertexBuffer as GlBuffer, null, false)
        stateManager.vertexArray = array
        stateManager[GlBufferTarget.ARRAY_BUFFER] = vertexBuffer
        stateManager[GlBufferTarget.ELEMENT_ARRAY_BUFFER] = indexBuffer as GlBuffer?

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

    override fun createShader(format: GpuVertexFormat, fragmentData: List<String>, code: Map<GpuShaderType, String>): GlShader {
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

        return GlShader(program, format, false)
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
}