package net.typho.rendering_util.api

import net.typho.rendering_util.opengl.GlNamed
import org.lwjgl.opengl.GL20.GL_FRAGMENT_SHADER
import org.lwjgl.opengl.GL20.GL_VERTEX_SHADER
import org.lwjgl.opengl.GL32.GL_GEOMETRY_SHADER
import org.lwjgl.opengl.GL40.GL_TESS_CONTROL_SHADER
import org.lwjgl.opengl.GL40.GL_TESS_EVALUATION_SHADER
import org.lwjgl.opengl.GL43.GL_COMPUTE_SHADER

enum class GpuShaderType(
    override val glId: Int
) : GlNamed {
    VERTEX(GL_VERTEX_SHADER),
    FRAGMENT(GL_FRAGMENT_SHADER),
    GEOMETRY(GL_GEOMETRY_SHADER),
    TESS_EVALUATION(GL_TESS_EVALUATION_SHADER),
    TESS_CONTROL(GL_TESS_CONTROL_SHADER),
    COMPUTE(GL_COMPUTE_SHADER),
}