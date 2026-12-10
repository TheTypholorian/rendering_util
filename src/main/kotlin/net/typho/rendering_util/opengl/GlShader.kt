package net.typho.rendering_util.opengl

import net.typho.rendering_util.api.GpuShader
import net.typho.rendering_util.api.GpuVertexFormat
import org.lwjgl.opengl.GL20.glDeleteProgram

class GlShader(
    glId0: Int,
    override val format: GpuVertexFormat,
    isExternal: Boolean
) : GlObject(glId0, isExternal), GpuShader {
    override fun close0() {
        glDeleteProgram(glId)
    }

    override fun toString(): String {
        return "GlShader(format=$format)"
    }
}