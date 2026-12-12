package net.typho.rendering_util.api

import net.typho.rendering_util.opengl.GlNamed
import org.lwjgl.opengl.GL11.*
import org.lwjgl.opengl.GL14.*
import org.lwjgl.opengl.GL30.*
import org.lwjgl.opengl.GL31.*
import org.lwjgl.opengl.GL33.*

enum class GpuTextureFormat(
    override val glId: Int,
    @JvmField
    val componentType: GpuDataType,
    @JvmField
    val componentCount: Int,
    @JvmField
    val hasDepth: Boolean = false,
    @JvmField
    val hasStencil: Boolean = false
) : GlNamed {
    R8_UNORM(GL_R8, GpuDataType.UNSIGNED_BYTE, 1),
    R8_SNORM(GL_R8_SNORM, GpuDataType.BYTE, 1),
    RG8_UNORM(GL_RG8, GpuDataType.UNSIGNED_BYTE, 2),
    RG8_SNORM(GL_RG8_SNORM, GpuDataType.BYTE, 2),
    RGB8_UNORM(GL_RGB8, GpuDataType.UNSIGNED_BYTE, 3),
    RGB8_SNORM(GL_RGB8_SNORM, GpuDataType.BYTE, 3),
    RGBA8_UNORM(GL_RGBA8, GpuDataType.UNSIGNED_BYTE, 4),
    RGBA8_SNORM(GL_RGBA8_SNORM, GpuDataType.BYTE, 4),
    R16_UNORM(GL_R16, GpuDataType.UNSIGNED_SHORT, 1),
    R16_SNORM(GL_R16_SNORM, GpuDataType.SHORT, 1),
    RG16_UNORM(GL_RG16, GpuDataType.UNSIGNED_SHORT, 2),
    RG16_SNORM(GL_RG16_SNORM, GpuDataType.SHORT, 2),
    RGB16_UNORM(GL_RGB16, GpuDataType.UNSIGNED_SHORT, 3),
    RGB16_SNORM(GL_RGB16_SNORM, GpuDataType.SHORT, 3),
    RGBA16_UNORM(GL_RGBA16, GpuDataType.UNSIGNED_SHORT, 4),
    RGBA16_SNORM(GL_RGBA16_SNORM, GpuDataType.SHORT, 4),
    R8_UINT(GL_R8UI, GpuDataType.UNSIGNED_BYTE, 1),
    R8_SINT(GL_R8I, GpuDataType.BYTE, 1),
    RG8_UINT(GL_RG8UI, GpuDataType.UNSIGNED_BYTE, 2),
    RG8_SINT(GL_RG8I, GpuDataType.BYTE, 2),
    RGB8_UINT(GL_RGB8UI, GpuDataType.UNSIGNED_BYTE, 3),
    RGB8_SINT(GL_RGB8I, GpuDataType.BYTE, 3),
    RGBA8_UINT(GL_RGBA8UI, GpuDataType.UNSIGNED_BYTE, 4),
    RGBA8_SINT(GL_RGBA8I, GpuDataType.BYTE, 4),
    R16_UINT(GL_R16UI, GpuDataType.UNSIGNED_SHORT, 1),
    R16_SINT(GL_R16I, GpuDataType.SHORT, 1),
    RG16_UINT(GL_RG16UI, GpuDataType.UNSIGNED_SHORT, 2),
    RG16_SINT(GL_RG16I, GpuDataType.SHORT, 2),
    RGB16_UINT(GL_RGB16UI, GpuDataType.UNSIGNED_SHORT, 3),
    RGB16_SINT(GL_RGB16I, GpuDataType.SHORT, 3),
    RGBA16_UINT(GL_RGBA16UI, GpuDataType.UNSIGNED_SHORT, 4),
    RGBA16_SINT(GL_RGBA16I, GpuDataType.SHORT, 4),
    R32_UINT(GL_R32UI, GpuDataType.UNSIGNED_INT, 1),
    R32_SINT(GL_R32I, GpuDataType.INT, 1),
    RG32_UINT(GL_RG32UI, GpuDataType.UNSIGNED_INT, 2),
    RG32_SINT(GL_RG32I, GpuDataType.INT, 2),
    RGB32_UINT(GL_RGB32UI, GpuDataType.UNSIGNED_INT, 3),
    RGB32_SINT(GL_RGB32I, GpuDataType.INT, 3),
    RGBA32_UINT(GL_RGBA32UI, GpuDataType.UNSIGNED_INT, 4),
    RGBA32_SINT(GL_RGBA32I, GpuDataType.INT, 4),
    R16_FLOAT(GL_R16F, GpuDataType.HALF_FLOAT, 1),
    RG16_FLOAT(GL_RG16F, GpuDataType.HALF_FLOAT, 2),
    RGB16_FLOAT(GL_RGB16F, GpuDataType.HALF_FLOAT, 3),
    RGBA16_FLOAT(GL_RGBA16F, GpuDataType.HALF_FLOAT, 4),
    R32_FLOAT(GL_R32F, GpuDataType.FLOAT, 1),
    RG32_FLOAT(GL_RG32F, GpuDataType.FLOAT, 2),
    RGB32_FLOAT(GL_RGB32F, GpuDataType.FLOAT, 3),
    RGBA32_FLOAT(GL_RGBA32F, GpuDataType.FLOAT, 4)
}