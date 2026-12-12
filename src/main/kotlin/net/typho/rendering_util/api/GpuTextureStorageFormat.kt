package net.typho.rendering_util.api

import net.typho.rendering_util.opengl.GlNamed
import org.lwjgl.opengl.GL11.*
import org.lwjgl.opengl.GL30.*
import org.lwjgl.opengl.GL31.*

enum class GpuTextureStorageFormat(
    override val glId: Int,
    @JvmField
    val componentCount: Int
) : GlNamed {
    R8(GL_R8, 1),
    RG8(GL_RG8, 2),
    RGB8(GL_RGB8, 3),
    RGBA8(GL_RGBA8, 4),
    R8_SNORM(GL_R8_SNORM, 1),
    RG8_SNORM(GL_RG8_SNORM, 2),
    RGB8_SNORM(GL_RGB8_SNORM, 3),
    RGBA8_SNORM(GL_RGBA8_SNORM, 4),

    R16(GL_R16, 1),
    RG16(GL_RG16, 2),
    RGB16(GL_RGB16, 3),
    RGBA16(GL_RGBA16, 4),
    R16_SNORM(GL_R16_SNORM, 1),
    RG16_SNORM(GL_RG16_SNORM, 2),
    RGB16_SNORM(GL_RGB16_SNORM, 3),
    RGBA16_SNORM(GL_RGBA16_SNORM, 4),

    R8UI(GL_R8UI, 1),
    RG8UI(GL_RG8UI, 2),
    RGB8UI(GL_RGB8UI, 3),
    RGBA8UI(GL_RGBA8UI, 4),
    R8I(GL_R8I, 1),
    RG8I(GL_RG8I, 2),
    RGB8I(GL_RGB8I, 3),
    RGBA8I(GL_RGBA8I, 4),

    R16UI(GL_R16UI, 1),
    RG16UI(GL_RG16UI, 2),
    RGB16UI(GL_RGB16UI, 3),
    RGBA16UI(GL_RGBA16UI, 4),
    R16I(GL_R16I, 1),
    RG16I(GL_RG16I, 2),
    RGB16I(GL_RGB16I, 3),
    RGBA16I(GL_RGBA16I, 4),

    R32UI(GL_R32UI, 1),
    RG32UI(GL_RG32UI, 2),
    RGB32UI(GL_RGB32UI, 3),
    RGBA32UI(GL_RGBA32UI, 4),
    R32I(GL_R32I, 1),
    RG32I(GL_RG32I, 2),
    RGB32I(GL_RGB32I, 3),
    RGBA32I(GL_RGBA32I, 4),

    R16F(GL_R16F, 1),
    RG16F(GL_RG16F, 2),
    RGB16F(GL_RGB16F, 3),
    RGBA16F(GL_RGBA16F, 4),

    R32F(GL_R32F, 1),
    RG32F(GL_RG32F, 2),
    RGB32F(GL_RGB32F, 3),
    RGBA32F(GL_RGBA32F, 4)
}