package net.typho.rendering_util.opengl

import net.typho.rendering_util.api.*
import org.lwjgl.opengl.GL20.glDeleteProgram
import org.lwjgl.opengl.GL31.*
import org.lwjgl.opengl.GL43.GL_PROGRAM
import org.lwjgl.opengl.GL43.glObjectLabel

open class GlShader<I : ShaderInterface>(
    glId0: Int,
    @JvmField
    protected val context: GlRenderContext,
    debugInfo: GpuDebugInfo?,
    override val format: GpuVertexFormat,
    `interface`: ShaderInterface.Constructor<I>,
    isExternal: Boolean
) : GlObject(glId0, debugInfo, isExternal), GpuShader<I> {
    @JvmField
    protected val uniforms = mutableMapOf<String, Pair<GpuUniformBuffer, Int>>()
    @JvmField
    protected var nextUniformBinding = 0
    @JvmField
    protected var nextTextureBinding = 0
    @JvmField
    protected val textureBindings = mutableMapOf<String, GpuShader.TextureBindingPoint>()
    override val `interface` = `interface`.create(context, this)

    override fun debugName(name: () -> String) {
        if (debugInfo?.applyDebugNames == true) {
            glObjectLabel(GL_PROGRAM, glId, name())
        }
    }

    override fun close0() {
        `interface`.close()
        glDeleteProgram(glId)
        debugInfo?.shaders--
    }

    override fun toString(): String {
        return "GlShader(format=$format)"
    }

    override fun updateUniforms() {
        uniforms.values.forEach { (buffer, index) ->
            buffer.update()
            val buffer = buffer.buffer as GlBuffer
            glBindBufferRange(GL_UNIFORM_BUFFER, index, buffer.glId, 0, buffer.length.toLong()) // TODO
        }
    }

    override fun <U : GpuUniformBuffer> attachUniform(name: String, buffer: U): U {
        if (uniforms.containsKey(name)) {
            throw IllegalStateException("Uniform '$name' already exists")
        }

        val blockIndex = glGetUniformBlockIndex(glId, name)

        if (blockIndex == GL_INVALID_INDEX) {
            throw IllegalStateException("Uniform '$name' does not exist") // TODO
        }

        val id = nextUniformBinding++
        glUniformBlockBinding(glId, blockIndex, id)
        uniforms[name] = buffer to id

        return buffer
    }

    override fun attachTexture(name: String) = textureBindings.computeIfAbsent(name) {
        val uniform = glGetUniformLocation(glId, name)

        if (uniform == -1) {
            throw IllegalStateException("Texture '$name' does not exist") // TODO
        }

        context.stateManager.shader = this // TODO
        val id = nextTextureBinding++
        glUniform1i(uniform, id)

        GpuShader.TextureBindingPoint { texture ->
            context.stateManager.activeTextureSlot = id
            context.stateManager.texture2D = texture
        }
    }
}