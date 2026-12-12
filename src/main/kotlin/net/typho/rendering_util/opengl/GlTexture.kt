package net.typho.rendering_util.opengl

import net.typho.rendering_util.api.GpuResourceCounts
import net.typho.rendering_util.api.GpuTexture
import org.lwjgl.opengl.GL11.glDeleteTextures

abstract class GlTexture(
    glId0: Int,
    resourceCounts: GpuResourceCounts?,
    isExternal: Boolean
) : GlObject(glId0, resourceCounts, isExternal), GpuTexture {
    override fun close0() {
        glDeleteTextures(glId)
    }
}