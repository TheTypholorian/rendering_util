package net.typho.rendering_util.api

import net.typho.standard_util.buffer.skip
import net.typho.standard_util.buffer.skipFloat
import org.joml.*
import java.nio.ByteBuffer

sealed interface UniformType<V : Any> {
    val alignment: Int
    val size: Int
    val default: V

    fun put(buffer: ByteBuffer, value: V)

    @Suppress("UNCHECKED_CAST")
    fun putUnchecked(buffer: ByteBuffer, value: Any) {
        put(buffer, value as V)
    }

    object Int1 : UniformType<Int> {
        override val alignment = Int.SIZE_BYTES
        override val size = Int.SIZE_BYTES
        override val default = 0

        override fun put(buffer: ByteBuffer, value: Int) {
            buffer.putInt(value)
        }
    }

    object Int2 : UniformType<Vector2ic> {
        override val alignment = 2 * Int.SIZE_BYTES
        override val size = 2 * Int.SIZE_BYTES
        override val default = Vector2i()

        override fun put(buffer: ByteBuffer, value: Vector2ic) {
            buffer.putInt(value.x()).putInt(value.y())
        }
    }

    object Int3 : UniformType<Vector3ic> {
        override val alignment = 4 * Int.SIZE_BYTES
        override val size = 3 * Int.SIZE_BYTES
        override val default = Vector3i()

        override fun put(buffer: ByteBuffer, value: Vector3ic) {
            buffer.putInt(value.x()).putInt(value.y()).putInt(value.z())
        }
    }

    object Int4 : UniformType<Vector4ic> {
        override val alignment = 4 * Int.SIZE_BYTES
        override val size = 4 * Int.SIZE_BYTES
        override val default = Vector4i()

        override fun put(buffer: ByteBuffer, value: Vector4ic) {
            buffer.putInt(value.x()).putInt(value.y()).putInt(value.z()).putInt(value.w())
        }
    }

    object Float1 : UniformType<Float> {
        override val alignment = Float.SIZE_BYTES
        override val size = Float.SIZE_BYTES
        override val default = 0f

        override fun put(buffer: ByteBuffer, value: Float) {
            buffer.putFloat(value)
        }
    }

    object Float2 : UniformType<Vector2fc> {
        override val alignment = 2 * Float.SIZE_BYTES
        override val size = 2 * Float.SIZE_BYTES
        override val default = Vector2f()

        override fun put(buffer: ByteBuffer, value: Vector2fc) {
            buffer.putFloat(value.x()).putFloat(value.y())
        }
    }

    object Float3 : UniformType<Vector3fc> {
        override val alignment = 4 * Float.SIZE_BYTES
        override val size = 4 * Float.SIZE_BYTES
        override val default = Vector3f()

        override fun put(buffer: ByteBuffer, value: Vector3fc) {
            buffer.putFloat(value.x()).putFloat(value.y()).putFloat(value.z())
        }
    }

    object Float4 : UniformType<Vector4fc> {
        override val alignment = 4 * Float.SIZE_BYTES
        override val size = 4 * Float.SIZE_BYTES
        override val default = Vector4f()

        override fun put(buffer: ByteBuffer, value: Vector4fc) {
            buffer.putFloat(value.x()).putFloat(value.y()).putFloat(value.z()).putFloat(value.w())
        }
    }

    object Matrix2 : UniformType<Matrix2fc> {
        override val alignment = 4 * Float.SIZE_BYTES
        override val size = 8 * Float.SIZE_BYTES
        override val default = Matrix2f()

        override fun put(buffer: ByteBuffer, value: Matrix2fc) {
            buffer.putFloat(value.m00()).putFloat(value.m01()).skipFloat(2)
            buffer.putFloat(value.m10()).putFloat(value.m11()).skipFloat(2)
        }
    }

    object Matrix3 : UniformType<Matrix3fc> {
        override val alignment = 4 * Float.SIZE_BYTES
        override val size = 12 * Float.SIZE_BYTES
        override val default = Matrix3f()

        override fun put(buffer: ByteBuffer, value: Matrix3fc) {
            buffer.putFloat(value.m00()).putFloat(value.m01()).putFloat(value.m02()).skipFloat()
            buffer.putFloat(value.m10()).putFloat(value.m11()).putFloat(value.m12()).skipFloat()
            buffer.putFloat(value.m20()).putFloat(value.m21()).putFloat(value.m22()).skipFloat()
        }
    }

    object Matrix4 : UniformType<Matrix4fc> {
        override val alignment = 16 * Float.SIZE_BYTES
        override val size = 16 * Float.SIZE_BYTES
        override val default = Matrix4f()

        override fun put(buffer: ByteBuffer, value: Matrix4fc) {
            value.get(buffer)
            buffer.skip(alignment)
        }
    }
}