package net.typho.rendering_util.util

import net.typho.rendering_util.api.GpuDataType
import net.typho.rendering_util.api.GpuPrimitiveType
import net.typho.rendering_util.api.GpuVertexArray

data class DrawInfo(
    @JvmField
    val vertexArray: GpuVertexArray,
    @JvmField
    val uniforms: Map<String, Any>,
    @JvmField
    val primitiveType: GpuPrimitiveType,
    @JvmField
    val indexCount: Int,
    @JvmField
    val indexType: GpuDataType
)
