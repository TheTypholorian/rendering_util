package net.typho.rendering_util.opengl

import net.typho.rendering_util.api.GpuObject

inline val GlObject?.glId: Int
    get() = this?.glId ?: 0

abstract class GlObject(
    private val glId0: Int,
    @JvmField
    val isExternal: Boolean
) : GpuObject, GlNamed {
    override val glId: Int
        get() {
            if (isClosed) {
                throw IllegalStateException("$this is already closed")
            }

            return glId0
        }
    var isClosed = false
        protected set

    override fun close() {
        if (!isClosed) {
            if (!isExternal) {
                close0()
            }

            isClosed = true
        }
    }

    protected abstract fun close0()
}