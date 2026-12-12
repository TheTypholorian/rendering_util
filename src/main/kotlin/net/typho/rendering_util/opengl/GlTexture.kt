package net.typho.rendering_util.opengl

import net.typho.rendering_util.api.GpuTexture
import org.lwjgl.opengl.GL11.glDeleteTextures

abstract class GlTexture(
    glId0: Int,
    isExternal: Boolean
) : GlObject(glId0, isExternal), GpuTexture {
    override fun close0() {
        glDeleteTextures(glId)
    }
}