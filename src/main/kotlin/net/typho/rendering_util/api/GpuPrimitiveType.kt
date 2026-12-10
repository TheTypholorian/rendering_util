package net.typho.rendering_util.api

import net.typho.rendering_util.opengl.GlNamed
import org.lwjgl.opengl.GL11.*

enum class GpuPrimitiveType(
    override val glId: Int
) : GlNamed {
    POINTS(GL_POINTS),
    LINES(GL_LINES),
    LINE_STRIP(GL_LINE_STRIP),
    LINE_LOOP(GL_LINE_LOOP),
    TRIANGLES(GL_TRIANGLES),
    TRIANGLE_STRIP(GL_TRIANGLE_STRIP),
    TRIANGLE_FAN(GL_TRIANGLE_FAN)
}