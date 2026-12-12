package net.typho.rendering_util.opengl

import net.typho.rendering_util.api.GpuResourceCounts
import net.typho.rendering_util.api.GpuTexture2D

open class GlTexture2D(
    glId0: Int,
    resourceCounts: GpuResourceCounts?,
    override val width: Int,
    override val height: Int,
    isExternal: Boolean
) : GlTexture(glId0, resourceCounts, isExternal), GpuTexture2D {
    override fun toString(): String {
        return "GlTexture2D(size=${width}x${height}, ${if (isClosed) "closed" else "id=$glId"})"
    }

    override fun close0() {
        super.close0()
        resourceCounts?.texture2Ds--
    }
}