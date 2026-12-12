package net.typho.rendering_util.api

import net.typho.rendering_util.opengl.GlNamed
import org.lwjgl.opengl.GL11.*
import org.lwjgl.opengl.GL30.*

enum class GpuTextureReadFormat(
    override val glId: Int,
    @JvmField
    val componentType: GpuDataType,
    @JvmField
    val componentCount: Int
) : GlNamed {
    R_BYTE(GL_RED, GpuDataType.BYTE, 1),
    RG_BYTE(GL_RG, GpuDataType.BYTE, 2),
    RGB_BYTE(GL_RGB, GpuDataType.BYTE, 3),
    RGBA_BYTE(GL_RGBA, GpuDataType.BYTE, 4),
    BGR_BYTE(GL_BGR, GpuDataType.BYTE, 3),
    BGRA_BYTE(GL_BGRA, GpuDataType.BYTE, 4),

    R_UBYTE(GL_RED, GpuDataType.UNSIGNED_BYTE, 1),
    RG_UBYTE(GL_RG, GpuDataType.UNSIGNED_BYTE, 2),
    RGB_UBYTE(GL_RGB, GpuDataType.UNSIGNED_BYTE, 3),
    RGBA_UBYTE(GL_RGBA, GpuDataType.UNSIGNED_BYTE, 4),
    BGR_UBYTE(GL_BGR, GpuDataType.UNSIGNED_BYTE, 3),
    BGRA_UBYTE(GL_BGRA, GpuDataType.UNSIGNED_BYTE, 4),

    R_SHORT(GL_RED, GpuDataType.SHORT, 1),
    RG_SHORT(GL_RG, GpuDataType.SHORT, 2),
    RGB_SHORT(GL_RGB, GpuDataType.SHORT, 3),
    RGBA_SHORT(GL_RGBA, GpuDataType.SHORT, 4),
    BGR_SHORT(GL_BGR, GpuDataType.SHORT, 3),
    BGRA_SHORT(GL_BGRA, GpuDataType.SHORT, 4),

    R_USHORT(GL_RED, GpuDataType.UNSIGNED_SHORT, 1),
    RG_USHORT(GL_RG, GpuDataType.UNSIGNED_SHORT, 2),
    RGB_USHORT(GL_RGB, GpuDataType.UNSIGNED_SHORT, 3),
    RGBA_USHORT(GL_RGBA, GpuDataType.UNSIGNED_SHORT, 4),
    BGR_USHORT(GL_BGR, GpuDataType.UNSIGNED_SHORT, 3),
    BGRA_USHORT(GL_BGRA, GpuDataType.UNSIGNED_SHORT, 4),

    R_INT(GL_RED, GpuDataType.INT, 1),
    RG_INT(GL_RG, GpuDataType.INT, 2),
    RGB_INT(GL_RGB, GpuDataType.INT, 3),
    RGBA_INT(GL_RGBA, GpuDataType.INT, 4),
    BGR_INT(GL_BGR, GpuDataType.INT, 3),
    BGRA_INT(GL_BGRA, GpuDataType.INT, 4),

    R_UINT(GL_RED, GpuDataType.UNSIGNED_INT, 1),
    RG_UINT(GL_RG, GpuDataType.UNSIGNED_INT, 2),
    RGB_UINT(GL_RGB, GpuDataType.UNSIGNED_INT, 3),
    RGBA_UINT(GL_RGBA, GpuDataType.UNSIGNED_INT, 4),
    BGR_UINT(GL_BGR, GpuDataType.UNSIGNED_INT, 3),
    BGRA_UINT(GL_BGRA, GpuDataType.UNSIGNED_INT, 4),

    R_FLOAT(GL_RED, GpuDataType.FLOAT, 1),
    RG_FLOAT(GL_RG, GpuDataType.FLOAT, 2),
    RGB_FLOAT(GL_RGB, GpuDataType.FLOAT, 3),
    RGBA_FLOAT(GL_RGBA, GpuDataType.FLOAT, 4),
    BGR_FLOAT(GL_BGR, GpuDataType.FLOAT, 3),
    BGRA_FLOAT(GL_BGRA, GpuDataType.FLOAT, 4)
}