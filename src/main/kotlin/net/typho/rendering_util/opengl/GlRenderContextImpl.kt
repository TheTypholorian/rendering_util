package net.typho.rendering_util.opengl

import net.typho.rendering_util.api.*
import net.typho.rendering_util.glfw.GlfwWindow
import net.typho.rendering_util.util.QuadIndexBuffer
import net.typho.standard_util.gui.Color
import org.lwjgl.glfw.GLFW.glfwSwapBuffers
import org.lwjgl.opengl.GL11.GL_TRUE
import org.lwjgl.opengl.GL15.glBufferData
import org.lwjgl.opengl.GL15.glGenBuffers
import org.lwjgl.opengl.GL20.*
import org.lwjgl.opengl.GL30.*
import org.lwjgl.opengl.GL42.glTexStorage2D
import org.lwjgl.opengl.GL43.*
import org.lwjgl.opengl.GL44.glBufferStorage
import org.lwjgl.opengl.GLCapabilities
import org.lwjgl.system.MemoryUtil
import java.awt.SystemColor.window
import java.nio.ByteBuffer
import java.nio.IntBuffer

open class GlRenderContextImpl(
    debug: Boolean,
    capabilities: GLCapabilities
) : GlRenderContext(capabilities) {
    override val debugInfo = GpuDebugInfo(debug && capabilities.GL_EXT_debug_label)
    override val quadIndexBuffer by lazy { QuadIndexBuffer(this) }
    override val stateManager = GlStateManager.Impl()

    init {
        if (debug && capabilities.GL_KHR_debug) {
            glEnable(GL_DEBUG_OUTPUT)
            glEnable(GL_DEBUG_OUTPUT_SYNCHRONOUS)
            glDebugMessageControl(
                GL_DONT_CARE,
                GL_DONT_CARE,
                GL_DEBUG_SEVERITY_NOTIFICATION,
                null as IntBuffer?,
                false
            )
            glDebugMessageCallback({ source, type, id, severity, length, message, userParam ->
                if (severity == GL_DEBUG_SEVERITY_NOTIFICATION || id == 131218) {
                    return@glDebugMessageCallback
                }

                val source = when (source) {
                    GL_DEBUG_SOURCE_API -> "API"
                    GL_DEBUG_SOURCE_WINDOW_SYSTEM -> "Window System"
                    GL_DEBUG_SOURCE_SHADER_COMPILER -> "Shader Compiler"
                    GL_DEBUG_SOURCE_THIRD_PARTY -> "Third Party"
                    GL_DEBUG_SOURCE_APPLICATION -> "Application"
                    GL_DEBUG_SOURCE_OTHER -> "Other"
                    else -> "Unknown ($source)"
                }
                val type = when (type) {
                    GL_DEBUG_TYPE_ERROR -> "Error"
                    GL_DEBUG_TYPE_DEPRECATED_BEHAVIOR -> "Deprecated"
                    GL_DEBUG_TYPE_UNDEFINED_BEHAVIOR -> "Undefined Behavior"
                    GL_DEBUG_TYPE_PORTABILITY -> "Portability"
                    GL_DEBUG_TYPE_PERFORMANCE -> "Performance"
                    GL_DEBUG_TYPE_MARKER -> "Marker"
                    GL_DEBUG_TYPE_PUSH_GROUP -> "Push Debug Group"
                    GL_DEBUG_TYPE_POP_GROUP -> "Pop Debug Group"
                    GL_DEBUG_TYPE_OTHER -> "Other"
                    else -> "Unknown ($type)"
                }
                val severity = when (severity) {
                    GL_DEBUG_SEVERITY_HIGH -> "High"
                    GL_DEBUG_SEVERITY_MEDIUM -> "Medium"
                    GL_DEBUG_SEVERITY_LOW -> "Low"
                    else -> "Unknown ($severity)"
                }
                val message = MemoryUtil.memUTF8(message, length)

                System.err.println("[OpenGL Debug] (Source: $source, Type: $type, Severity: $severity): $message")

                val stackTrace = Thread.currentThread().stackTrace
                var index = -1

                for (i in 2 until stackTrace.size) {
                    val element = stackTrace[i]

                    if (!element.className.startsWith("org.lwjgl")) {
                        index = i
                        break
                    }
                }

                val trimmed = if (index == -1) stackTrace else stackTrace.copyOfRange(index, stackTrace.size)

                trimmed.forEach { System.err.println("\tat $it") }
            }, 0L)
        }
    }

    override fun swapBuffers(window: GlfwWindow<*>) {
        glfwSwapBuffers(window.handle)
    }

    override fun viewport(x: Int, y: Int, width: Int, height: Int) {
        glViewport(x, y, width, height)
    }

    override fun createScissor(window: GlfwWindow<*>) = GlScissorStack(window, this)

    override fun createBuffer(
        length: Int,
        target: GlBufferTarget,
        usage: GlBufferUsage // TODO
    ): GpuBuffer {
        debugInfo.buffers++
        val buffer = GlBuffer(glGenBuffers(), debugInfo, length, false)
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
        buffer ?: throw IllegalStateException("Unable to map buffer slice $slice")
        return GlBuffer.Mapped(target, slice, buffer)
    }

    override fun createTexture2D(width: Int, height: Int, format: GpuTextureStorageFormat): GpuTexture2D {
        debugInfo.texture2Ds++
        val texture = GlTexture2D(glGenTextures(), debugInfo, width, height, false)
        stateManager.texture2D = texture

        if (capabilities.GL_ARB_texture_storage) {
            glTexStorage2D(GL_TEXTURE_2D, 1, format.glId, width, height)
        } else {
            glTexImage2D(GL_TEXTURE_2D, 1, format.glId, width, height, 0, 0, 0, 0L)
        }

        // TODO samplers
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_NEAREST)
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_NEAREST)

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
        debugInfo.vertexArrays++
        val array = GlVertexArray(glGenVertexArrays(), debugInfo, format, vertexBuffer, indexBuffer, false)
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

    override fun <I : ShaderInterface> createShader(
        format: GpuVertexFormat,
        fragmentData: List<String>,
        code: Map<GpuShaderType, String>,
        `interface`: ShaderInterface.Constructor<I>,
        name: String?
    ): GpuShader<I> {
        val shaders = code.mapValues { (type, code) ->
            val id = glCreateShader(type.glId)
            glShaderSource(id, code)
            glCompileShader(id)
            val status = glGetShaderi(id, GL_COMPILE_STATUS)

            if (status != GL_TRUE) {
                throw GpuShaderCompilationException(type, name, glGetShaderInfoLog(id))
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
            throw GpuProgramLinkException(name, glGetProgramInfoLog(program))
        }

        shaders.forEach { (type, id) -> glDeleteShader(id) }

        debugInfo.shaders++
        return GlShader(program, this, debugInfo, format, `interface`, false)
    }

    override fun <I : ShaderInterface> createPipeline(setup: RenderSetup<I>): RenderPipeline<I> {
        return GlRenderPipeline(setup)
    }

    override fun <I : ShaderInterface> createPass(pipeline: RenderPipeline<I>): RenderPass<I> {
        return GlRenderPass(this, pipeline)
    }

    override fun clear(color: Color?, depth: Double?, stencil: Int?) {
        var mask = 0

        color?.let {
            glClearColor(it.redF, it.greenF, it.blueF, it.alphaF)
            mask = mask or GL_COLOR_BUFFER_BIT
        }

        depth?.let {
            glClearDepth(it)
            mask = mask or GL_DEPTH_BUFFER_BIT
        }

        stencil?.let {
            glClearStencil(it)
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