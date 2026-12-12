package net.typho.rendering_util.util

import java.nio.*

fun ByteArray.wrapDirectBuffer() = ByteBuffer.allocateDirect(size).put(0, this)

fun CharArray.wrapDirectBuffer() = ByteBuffer.allocateDirect(size * Char.SIZE_BYTES).asCharBuffer().put(0, this)

fun DoubleArray.wrapDirectBuffer() = ByteBuffer.allocateDirect(size * Double.SIZE_BYTES).asDoubleBuffer().put(0, this)

fun FloatArray.wrapDirectBuffer() = ByteBuffer.allocateDirect(size * Float.SIZE_BYTES).asFloatBuffer().put(0, this)

fun IntArray.wrapDirectBuffer() = ByteBuffer.allocateDirect(size * Int.SIZE_BYTES).asIntBuffer().put(0, this)

fun LongArray.wrapDirectBuffer() = ByteBuffer.allocateDirect(size * Long.SIZE_BYTES).asLongBuffer().put(0, this)

fun ShortArray.wrapDirectBuffer() = ByteBuffer.allocateDirect(size * Short.SIZE_BYTES).asShortBuffer().put(0, this)