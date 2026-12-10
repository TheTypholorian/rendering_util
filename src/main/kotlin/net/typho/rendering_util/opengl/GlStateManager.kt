package net.typho.rendering_util.opengl

import net.typho.rendering_util.api.GpuBuffer
import net.typho.rendering_util.api.GpuShader
import net.typho.rendering_util.api.GpuVertexArray
import org.joml.Vector4fc
import org.lwjgl.opengl.GL11.glClearColor
import org.lwjgl.opengl.GL11.glClearDepth
import org.lwjgl.opengl.GL11.glClearStencil
import org.lwjgl.opengl.GL15.glBindBuffer
import org.lwjgl.opengl.GL20.glUseProgram
import org.lwjgl.opengl.GL30.glBindVertexArray
import java.util.EnumMap
import kotlin.properties.ReadWriteProperty
import kotlin.reflect.KProperty

interface GlStateManager {
    companion object {
        @JvmStatic
        fun <T : Any> delegate(bind: (T?) -> Unit) = object : ReadWriteProperty<Any, T?> {
            @JvmField
            var value: T? = null

            override fun getValue(thisRef: Any, property: KProperty<*>) = value

            override fun setValue(thisRef: Any, property: KProperty<*>, value: T?) {
                if (this.value != value) {
                    bind(value)
                    this.value = value
                }
            }
        }
    }

    var vertexArray: GpuVertexArray?
    var shader: GpuShader?
    var clearColor: Vector4fc?
    var clearDepth: Double?
    var clearStencil: Int?

    operator fun get(target: GlBufferTarget): GpuBuffer?

    operator fun set(target: GlBufferTarget, value: GpuBuffer?)

    open class Impl : GlStateManager {
        override var vertexArray by delegate<GpuVertexArray> { glBindVertexArray((it as GlVertexArray?).glId) }
        override var shader by delegate<GpuShader> { glUseProgram((it as GlShader?).glId) }
        override var clearColor by delegate<Vector4fc> { glClearColor(it?.x() ?: 0f, it?.y() ?: 0f, it?.z() ?: 0f, it?.w() ?: 0f) }
        override var clearDepth by delegate<Double> { glClearDepth(it ?: 0.0) }
        override var clearStencil by delegate<Int> { glClearStencil(it ?: 0) }
        @JvmField
        protected val buffers = EnumMap<GlBufferTarget, GpuBuffer?>(GlBufferTarget::class.java)

        override fun get(target: GlBufferTarget): GpuBuffer? {
            if (target == GlBufferTarget.ELEMENT_ARRAY_BUFFER) {
                vertexArray?.let { return it.indexBuffer }
            }

            return buffers[target]
        }

        override fun set(target: GlBufferTarget, value: GpuBuffer?) {
            value as GlBuffer?

            if (target == GlBufferTarget.ELEMENT_ARRAY_BUFFER && vertexArray != null) {
                throw IllegalArgumentException("Cannot bind an element array buffer while a VAO is bound")
            }

            val current = get(target)

            if (current != value) {
                glBindBuffer(target.glId, value.glId)
                buffers[target] = value
            }
        }
    }
}