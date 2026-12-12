package net.typho.rendering_util.api

import net.typho.rendering_util.opengl.GlNamed
import org.lwjgl.opengl.GL11.*
import org.lwjgl.opengl.GL30.GL_HALF_FLOAT

enum class GpuDataType(
    @JvmField
    val size: Int,
    @JvmField
    val integer: Boolean,
    override val glId: Int
) : GlNamed {
    BYTE(Byte.SIZE_BYTES, true, GL_BYTE),
    UNSIGNED_BYTE(Byte.SIZE_BYTES, true, GL_UNSIGNED_BYTE),
    SHORT(Short.SIZE_BYTES, true, GL_SHORT),
    UNSIGNED_SHORT(Short.SIZE_BYTES, true, GL_UNSIGNED_SHORT),
    INT(Int.SIZE_BYTES, true, GL_INT),
    UNSIGNED_INT(Int.SIZE_BYTES, true, GL_UNSIGNED_INT),
    HALF_FLOAT(2, false, GL_HALF_FLOAT),
    FLOAT(Float.SIZE_BYTES, false, GL_FLOAT),
    DOUBLE(Double.SIZE_BYTES, false, GL_DOUBLE)
}