package net.typho.rendering_util.opengl

import org.lwjgl.opengl.GL15.glBindBuffer
import org.lwjgl.opengl.GL20.glUseProgram
import org.lwjgl.opengl.GL30.glBindVertexArray
import java.util.EnumMap

interface GlStateManager {
    var vertexArray: GlVertexArray?
    var shader: GlShader?

    operator fun get(target: GlBufferTarget): GlBuffer?

    operator fun set(target: GlBufferTarget, value: GlBuffer?)

    open class Impl : GlStateManager {
        override var vertexArray: GlVertexArray? = null
            set(value) {
                if (field != value) {
                    glBindVertexArray(value.glId)
                    field = value
                }
            }
        override var shader: GlShader? = null
            set(value) {
                if (field != value) {
                    glUseProgram(value.glId)
                    field = value
                }
            }
        @JvmField
        protected val buffers = EnumMap<GlBufferTarget, GlBuffer?>(GlBufferTarget::class.java)

        override fun get(target: GlBufferTarget) = buffers[target]

        override fun set(target: GlBufferTarget, value: GlBuffer?) {
            val current = get(target)

            if (current != value) {
                glBindBuffer(target.glId, value.glId)
                buffers[target] = value
            }
        }
    }
}