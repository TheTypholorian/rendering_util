package net.typho.rendering_util.opengl

import net.typho.rendering_util.api.GpuDebugInfo
import net.typho.rendering_util.api.GpuTexture
import org.lwjgl.opengl.GL11.GL_TEXTURE
import org.lwjgl.opengl.GL11.glDeleteTextures
import org.lwjgl.opengl.GL43.glObjectLabel

abstract class GlTexture(
    glId0: Int,
    debugInfo: GpuDebugInfo?,
    isExternal: Boolean
) : GlObject(glId0, debugInfo, isExternal), GpuTexture {
    override fun debugName(name: () -> String) {
        if (debugInfo?.applyDebugNames == true) {
            glObjectLabel(GL_TEXTURE, glId, name())
        }
    }

    override fun close0() {
        glDeleteTextures(glId)
    }
}