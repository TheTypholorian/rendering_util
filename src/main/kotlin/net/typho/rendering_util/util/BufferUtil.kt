package net.typho.rendering_util.util

import java.nio.*

fun ByteArray.wrapDirectBuffer() = ByteBuffer.allocateDirect(size).put(0, this)

fun CharArray.wrapDirectBuffer() = ByteBuffer.allocateDirect(size * Char.SIZE_BYTES).asCharBuffer().put(0, this)

fun DoubleArray.wrapDirectBuffer() = ByteBuffer.allocateDirect(size * Double.SIZE_BYTES).asDoubleBuffer().put(0, this)

fun FloatArray.wrapDirectBuffer() = ByteBuffer.allocateDirect(size * Float.SIZE_BYTES).asFloatBuffer().put(0, this)

fun IntArray.wrapDirectBuffer() = ByteBuffer.allocateDirect(size * Int.SIZE_BYTES).asIntBuffer().put(0, this)

fun LongArray.wrapDirectBuffer() = ByteBuffer.allocateDirect(size * Long.SIZE_BYTES).asLongBuffer().put(0, this)

fun ShortArray.wrapDirectBuffer() = ByteBuffer.allocateDirect(size * Short.SIZE_BYTES).asShortBuffer().put(0, this)

@JvmOverloads
fun ByteBuffer.skip(amount: Int = 1) = position(position() + amount)

fun ByteBuffer.skipChar(amount: Int) = position(position() + amount * Char.SIZE_BYTES)

fun ByteBuffer.skipChar() = position(position() + Char.SIZE_BYTES)

fun ByteBuffer.skipDouble(amount: Int) = position(position() + amount * Double.SIZE_BYTES)

fun ByteBuffer.skipDouble() = position(position() + Double.SIZE_BYTES)

fun ByteBuffer.skipFloat(amount: Int) = position(position() + amount * Float.SIZE_BYTES)

fun ByteBuffer.skipFloat() = position(position() + Float.SIZE_BYTES)

fun ByteBuffer.skipInt(amount: Int) = position(position() + amount * Int.SIZE_BYTES)

fun ByteBuffer.skipInt() = position(position() + Int.SIZE_BYTES)

fun ByteBuffer.skipLong(amount: Int) = position(position() + amount * Long.SIZE_BYTES)

fun ByteBuffer.skipLong() = position(position() + Long.SIZE_BYTES)

fun ByteBuffer.skipShort(amount: Int) = position(position() + amount * Short.SIZE_BYTES)

fun ByteBuffer.skipShort() = position(position() + Short.SIZE_BYTES)

@JvmOverloads
fun CharBuffer.skip(amount: Int = 1) = position(position() + amount)

@JvmOverloads
fun DoubleBuffer.skip(amount: Int = 1) = position(position() + amount)

@JvmOverloads
fun FloatBuffer.skip(amount: Int = 1) = position(position() + amount)

@JvmOverloads
fun IntBuffer.skip(amount: Int = 1) = position(position() + amount)

@JvmOverloads
fun LongBuffer.skip(amount: Int = 1) = position(position() + amount)

@JvmOverloads
fun ShortBuffer.skip(amount: Int = 1) = position(position() + amount)

fun ByteBuffer.putPackedInt(value: Int): ByteBuffer {
    val old = order()
    return order(ByteOrder.BIG_ENDIAN).putInt(value).order(old)
}

fun ByteBuffer.putPackedInt(index: Int, value: Int): ByteBuffer {
    val old = order()
    return order(ByteOrder.BIG_ENDIAN).putInt(index, value).order(old)
}

fun ByteBuffer.putColor(color: Color): ByteBuffer {
    color.putRGBA(this, position())
    position(position() + 4)
    return this
}

fun ByteBuffer.putColor(index: Int, color: Color): ByteBuffer {
    color.putRGBA(this, index)
    return this
}