package net.typho.rendering_util.opengl

import org.lwjgl.opengl.GL15.glBindBuffer
import java.util.EnumMap

interface GlStateManager {
    operator fun get(target: GlBufferTarget): GlBuffer?

    operator fun set(target: GlBufferTarget, value: GlBuffer?)

    open class Impl : GlStateManager {
        @JvmField
        protected val buffers = EnumMap<GlBufferTarget, GlBuffer?>(GlBufferTarget::class.java)

        override fun get(target: GlBufferTarget) = buffers[target]

        override fun set(target: GlBufferTarget, value: GlBuffer?) {
            val current = get(target)

            if (current != value) {
                glBindBuffer(target.id, value.id)
                buffers[target] = value
            }
        }
    }
}