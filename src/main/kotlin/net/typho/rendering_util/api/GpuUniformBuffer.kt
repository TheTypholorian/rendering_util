package net.typho.rendering_util.api

import net.typho.rendering_util.opengl.GlBufferTarget
import net.typho.rendering_util.opengl.GlBufferUsage
import org.joml.*

abstract class GpuUniformBuffer(
    private val context: RenderContext,
    usage: GlBufferUsage,
    private vararg val fields: UniformType<*>
) : AutoCloseable {
    var dirty = true
        private set
    private val offsets = IntArray(fields.size)
    private val values = Array(fields.size) { fields[it].default }
    @JvmField
    val buffer: GpuBuffer

    init {
        var offset = 0

        fun align(alignment: Int) = ((offset + alignment - 1) / alignment) * alignment

        fields.forEachIndexed { index, type ->
            val aligned = align(type.alignment)
            offsets[index] = aligned
            offset = aligned + type.size
        }

        buffer = context.createBuffer(align(16), GlBufferTarget.ARRAY_BUFFER, usage)
    }

    fun update() {
        if (dirty) {
            context.uploadToBuffer(GlBufferTarget.ARRAY_BUFFER, buffer.slice()) {
                fields.forEachIndexed { index, type ->
                    position(offsets[index])
                    type.putUnchecked(this, values[index])
                }
            }
            dirty = false
        }
    }

    protected operator fun set(index: Int, value: Any) {
        if (values[index] != value) {
            values[index] = value
            dirty = true
        }
    }

    protected fun setMutableMatrix(index: Int, value: Matrix2fc) {
        if (values[index] != value) {
            values[index] = Matrix2f(value)
            dirty = true
        }
    }

    protected fun setMutableMatrix(index: Int, value: Matrix3fc) {
        if (values[index] != value) {
            values[index] = Matrix3f(value)
            dirty = true
        }
    }

    protected fun setMutableMatrix(index: Int, value: Matrix4fc) {
        if (values[index] != value) {
            values[index] = Matrix4f(value)
            dirty = true
        }
    }

    override fun close() {
        buffer.close()
    }
}