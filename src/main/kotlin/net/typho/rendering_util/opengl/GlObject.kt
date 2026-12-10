package net.typho.rendering_util.opengl

import net.typho.rendering_util.api.GpuObject

abstract class GlObject(
    @JvmField
    val id: Int,
    @JvmField
    val isExternal: Boolean
) : GpuObject {
    var isClosed = false
        protected set

    override fun close() {
        if (!isClosed && !isExternal) {
            close0()
            isClosed = true
        }
    }

    protected abstract fun close0()
}