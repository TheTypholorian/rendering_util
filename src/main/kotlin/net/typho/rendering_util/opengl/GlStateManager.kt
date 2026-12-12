package net.typho.rendering_util.opengl

import net.typho.rendering_util.api.GpuBuffer
import net.typho.rendering_util.api.GpuShader
import net.typho.rendering_util.api.GpuTexture
import net.typho.rendering_util.api.GpuTexture2D
import net.typho.rendering_util.api.GpuVertexArray
import org.joml.Vector4fc
import org.lwjgl.opengl.GL11.GL_TEXTURE_2D
import org.lwjgl.opengl.GL11.glBindTexture
import org.lwjgl.opengl.GL11.glClearColor
import org.lwjgl.opengl.GL11.glClearDepth
import org.lwjgl.opengl.GL11.glClearStencil
import org.lwjgl.opengl.GL11.glGetInteger
import org.lwjgl.opengl.GL13.GL_TEXTURE0
import org.lwjgl.opengl.GL13.glActiveTexture
import org.lwjgl.opengl.GL15.glBindBuffer
import org.lwjgl.opengl.GL20.GL_MAX_COMBINED_TEXTURE_IMAGE_UNITS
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

        @JvmStatic
        fun <T : Any> delegate(value: T, bind: (T) -> Unit) = object : ReadWriteProperty<Any, T> {
            @JvmField
            var value = value

            override fun getValue(thisRef: Any, property: KProperty<*>) = value

            override fun setValue(thisRef: Any, property: KProperty<*>, value: T) {
                if (this.value != value) {
                    bind(value)
                    this.value = value
                }
            }
        }

        @JvmStatic
        inline fun <reified T : Any> arrayDelegate(
            size: Int,
            crossinline currentIndex: () -> Int,
            crossinline bind: (T?) -> Unit
        ) = object : ReadWriteProperty<Any, T?> {
            @JvmField
            val values = arrayOfNulls<T>(size)

            override fun getValue(thisRef: Any, property: KProperty<*>) = values[currentIndex()]

            override fun setValue(thisRef: Any, property: KProperty<*>, value: T?) {
                val index = currentIndex()

                if (values[index] != value) {
                    bind(value)
                    values[index] = value
                }
            }
        }
    }

    var vertexArray: GpuVertexArray?
    var shader: GpuShader?
    var clearColor: Vector4fc?
    var clearDepth: Double?
    var clearStencil: Int?
    var activeTextureSlot: Int
    var texture2D: GpuTexture2D?

    operator fun get(target: GlBufferTarget): GpuBuffer?

    operator fun set(target: GlBufferTarget, value: GpuBuffer?)

    open class Impl : GlStateManager {
        override var vertexArray by delegate<GpuVertexArray> { glBindVertexArray((it as GlVertexArray?).glId) }
        override var shader by delegate<GpuShader> { glUseProgram((it as GlShader?).glId) }
        override var clearColor by delegate<Vector4fc> { glClearColor(it?.x() ?: 0f, it?.y() ?: 0f, it?.z() ?: 0f, it?.w() ?: 0f) }
        override var clearDepth by delegate<Double> { glClearDepth(it ?: 0.0) }
        override var clearStencil by delegate<Int> { glClearStencil(it ?: 0) }
        override var activeTextureSlot by delegate(0) { glActiveTexture(GL_TEXTURE0 + it) }
        @JvmField
        val maxTextureUnits = glGetInteger(GL_MAX_COMBINED_TEXTURE_IMAGE_UNITS)
        override var texture2D by arrayDelegate<GpuTexture2D>(maxTextureUnits, ::activeTextureSlot) { glBindTexture(GL_TEXTURE_2D, (it as GlTexture2D).glId) }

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