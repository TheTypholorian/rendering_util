package net.typho.rendering_util.opengl

import net.typho.rendering_util.api.GpuDebugInfo
import net.typho.rendering_util.api.GpuObject

inline val GlObject?.glId: Int
    get() = this?.glId ?: 0

abstract class GlObject(
    private val glId0: Int,
    @JvmField
    protected val debugInfo: GpuDebugInfo?,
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

    final override fun close() {
        if (!isClosed) {
            if (!isExternal) {
                close0()
            }

            isClosed = true
        }
    }

    protected abstract fun close0()

    abstract override fun toString(): String

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is GlObject) return false

        if (isClosed || other.isClosed) return false
        if (glId0 != other.glId0) return false

        return true
    }

    override fun hashCode(): Int {
        return glId0
    }
}