package net.typho.rendering_util.api

interface RenderPass<I : ShaderInterface> : AutoCloseable {
    var vertexArray: GpuVertexArray
    val `interface`: I

    fun drawIndexed(type: GpuPrimitiveType, count: Int, indexType: GpuDataType)
}