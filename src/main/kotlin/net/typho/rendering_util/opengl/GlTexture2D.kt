package net.typho.rendering_util.opengl

import net.typho.rendering_util.api.GpuDebugInfo
import net.typho.rendering_util.api.GpuTexture2D

open class GlTexture2D(
    glId0: Int,
    debugInfo: GpuDebugInfo?,
    override val width: Int,
    override val height: Int,
    isExternal: Boolean
) : GlTexture(glId0, debugInfo, isExternal), GpuTexture2D {
    override fun toString(): String {
        return "GlTexture2D(size=${width}x${height}, ${if (isClosed) "closed" else "id=$glId"})"
    }

    override fun close0() {
        super.close0()
        debugInfo?.texture2Ds--
    }
}