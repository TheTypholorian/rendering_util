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
    R8I(GL_RED, GpuDataType.BYTE, 1),
    RG8I(GL_RG, GpuDataType.BYTE, 2),
    RGB8I(GL_RGB, GpuDataType.BYTE, 3),
    RGBA8I(GL_RGBA, GpuDataType.BYTE, 4),
    BGR8I(GL_BGR, GpuDataType.BYTE, 3),
    BGRA8I(GL_BGRA, GpuDataType.BYTE, 4),

    R8UI(GL_RED, GpuDataType.UNSIGNED_BYTE, 1),
    RG8UI(GL_RG, GpuDataType.UNSIGNED_BYTE, 2),
    RGB8UI(GL_RGB, GpuDataType.UNSIGNED_BYTE, 3),
    RGBA8UI(GL_RGBA, GpuDataType.UNSIGNED_BYTE, 4),
    BGR8UI(GL_BGR, GpuDataType.UNSIGNED_BYTE, 3),
    BGRA8UI(GL_BGRA, GpuDataType.UNSIGNED_BYTE, 4),

    R16I(GL_RED, GpuDataType.SHORT, 1),
    RG16I(GL_RG, GpuDataType.SHORT, 2),
    RGB16I(GL_RGB, GpuDataType.SHORT, 3),
    RGBA16I(GL_RGBA, GpuDataType.SHORT, 4),
    BGR16I(GL_BGR, GpuDataType.SHORT, 3),
    BGRA16I(GL_BGRA, GpuDataType.SHORT, 4),

    R16UI(GL_RED, GpuDataType.UNSIGNED_SHORT, 1),
    RG16UI(GL_RG, GpuDataType.UNSIGNED_SHORT, 2),
    RGB16UI(GL_RGB, GpuDataType.UNSIGNED_SHORT, 3),
    RGBA16UI(GL_RGBA, GpuDataType.UNSIGNED_SHORT, 4),
    BGR16UI(GL_BGR, GpuDataType.UNSIGNED_SHORT, 3),
    BGRA16UI(GL_BGRA, GpuDataType.UNSIGNED_SHORT, 4),

    R32I(GL_RED, GpuDataType.INT, 1),
    RG32I(GL_RG, GpuDataType.INT, 2),
    RGB32I(GL_RGB, GpuDataType.INT, 3),
    RGBA32I(GL_RGBA, GpuDataType.INT, 4),
    BGR32I(GL_BGR, GpuDataType.INT, 3),
    BGRA32I(GL_BGRA, GpuDataType.INT, 4),

    R32UI(GL_RED, GpuDataType.UNSIGNED_INT, 1),
    RG32UI(GL_RG, GpuDataType.UNSIGNED_INT, 2),
    RGB32UI(GL_RGB, GpuDataType.UNSIGNED_INT, 3),
    RGBA32UI(GL_RGBA, GpuDataType.UNSIGNED_INT, 4),
    BGR32UI(GL_BGR, GpuDataType.UNSIGNED_INT, 3),
    BGRA32UI(GL_BGRA, GpuDataType.UNSIGNED_INT, 4),

    R32F(GL_RED, GpuDataType.FLOAT, 1),
    RG32F(GL_RG, GpuDataType.FLOAT, 2),
    RGB32F(GL_RGB, GpuDataType.FLOAT, 3),
    RGBA32F(GL_RGBA, GpuDataType.FLOAT, 4),
    BGR32F(GL_BGR, GpuDataType.FLOAT, 3),
    BGRA32F(GL_BGRA, GpuDataType.FLOAT, 4)
}