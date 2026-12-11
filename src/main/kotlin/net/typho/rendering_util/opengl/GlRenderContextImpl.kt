package net.typho.rendering_util.opengl

import net.typho.rendering_util.api.GpuBuffer
import net.typho.rendering_util.api.GpuDataType
import net.typho.rendering_util.api.GpuPrimitiveType
import net.typho.rendering_util.api.GpuProgramLinkException
import net.typho.rendering_util.api.GpuShader
import net.typho.rendering_util.api.GpuShaderCompilationException
import net.typho.rendering_util.api.GpuShaderType
import net.typho.rendering_util.api.GpuVertexArray
import net.typho.rendering_util.api.GpuVertexElement
import net.typho.rendering_util.api.GpuVertexFormat
import net.typho.rendering_util.glfw.GlfwWindow
import org.joml.Vector4fc
import org.lwjgl.glfw.GLFW.glfwSwapBuffers
import org.lwjgl.opengl.GL11.GL_TRUE
import org.lwjgl.opengl.GL15.glBufferData
import org.lwjgl.opengl.GL15.glGenBuffers
import org.lwjgl.opengl.GL20.*
import org.lwjgl.opengl.GL30.GL_MAP_WRITE_BIT
import org.lwjgl.opengl.GL30.glBindFragDataLocation
import org.lwjgl.opengl.GL30.glGenVertexArrays
import org.lwjgl.opengl.GL30.glMapBufferRange
import org.lwjgl.opengl.GL30.glVertexAttribIPointer
import org.lwjgl.opengl.GL44.glBufferStorage
import org.lwjgl.opengl.GLCapabilities

open class GlRenderContextImpl(
    @JvmField
    protected val window: Long,
    capabilities: GLCapabilities
) : GlRenderContext(capabilities) {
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
        val buffer = GlBuffer(glGenBuffers(), length, false)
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

    override fun createVertexArray(
        format: GpuVertexFormat,
        vertexBuffer: GpuBuffer,
        indexBuffer: GpuBuffer?
    ): GpuVertexArray {
        val array = GlVertexArray(glGenVertexArrays(), format, vertexBuffer, null, false)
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

    override fun drawIndexed(
        shader: GpuShader,
        vertexArray: GpuVertexArray,
        type: GpuPrimitiveType,
        count: Int,
        indexType: GpuDataType
    ) {
        stateManager.shader = shader
        stateManager.vertexArray = vertexArray
        glDrawElements(type.glId, count, indexType.glId, 0L)
    }
}