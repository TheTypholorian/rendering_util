package net.typho.rendering_util.opengl

import net.typho.rendering_util.api.GpuDebugInfo
import net.typho.rendering_util.api.GpuShader
import net.typho.rendering_util.api.GpuVertexFormat
import net.typho.rendering_util.util.Color
import net.typho.rendering_util.util.GuiDimension
import net.typho.rendering_util.util.GuiPoint
import org.joml.*
import org.lwjgl.opengl.GL20.*
import org.lwjgl.opengl.GL43.GL_PROGRAM
import org.lwjgl.opengl.GL43.glObjectLabel

open class GlShader(
    glId0: Int,
    debugInfo: GpuDebugInfo?,
    override val format: GpuVertexFormat,
    isExternal: Boolean
) : GlObject(glId0, debugInfo, isExternal), GpuShader {
    @JvmField
    protected val uniforms = mutableMapOf<String, Uniform?>()
    @JvmField
    protected var nextTextureBinding = 0
    @JvmField
    protected val textureBindings = mutableMapOf<String, Int>()

    override fun debugName(name: () -> String) {
        if (debugInfo?.applyDebugNames == true) {
            glObjectLabel(GL_PROGRAM, glId, name())
        }
    }

    override fun close0() {
        glDeleteProgram(glId)
        debugInfo?.shaders--
    }

    override fun toString(): String {
        return "GlShader(format=$format)"
    }

    fun getUniform(name: String) = uniforms.computeIfAbsent(name) {
        val location = glGetUniformLocation(glId, name)
        if (location == -1) {
            println("Uniform '$name' does not exist in shader $this")
            null
        } else Uniform(location)
    }

    fun getTextureBindingId(name: String) = textureBindings.computeIfAbsent(name) { nextTextureBinding++ }

    inner class Uniform(
        @JvmField
        val location: Int,
        @JvmField
        var value: Any? = null
    ) {
        fun set(value: Any) {
            if (this.value != value) {
                when (value) {
                    is Int -> glUniform1i(location, value)
                    is Vector2ic -> glUniform2i(location, value.x(), value.y())
                    is Vector3ic -> glUniform3i(location, value.x(), value.y(), value.z())
                    is Vector4ic -> glUniform4i(location, value.x(), value.y(), value.z(), value.w())
                    is GuiPoint -> glUniform2i(location, value.x, value.y)
                    is GuiDimension -> glUniform2i(location, value.width, value.height)

                    is Float -> glUniform1f(location, value)
                    is Vector2fc -> glUniform2f(location, value.x(), value.y())
                    is Vector3fc -> glUniform3f(location, value.x(), value.y(), value.z())
                    is Vector4fc -> glUniform4f(location, value.x(), value.y(), value.z(), value.w())
                    is Color -> glUniform4f(location, value.redF, value.greenF, value.blueF, value.alphaF)

                    is Matrix2fc -> glUniformMatrix2fv(location, false, value.get(FloatArray(4)))
                    is Matrix3fc -> glUniformMatrix3fv(location, false, value.get(FloatArray(9)))
                    is Matrix4fc -> glUniformMatrix4fv(location, false, value.get(FloatArray(16)))

                    else -> throw IllegalArgumentException("Unrecognized uniform value $value")
                }
                this.value = value
            }
        }
    }
}