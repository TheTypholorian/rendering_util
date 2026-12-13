package net.typho.rendering_util.api

interface RenderPass : AutoCloseable {
    val pipeline: RenderPipeline
    var vertexArray: GpuVertexArray

    fun setUniform(name: String, value: Any)

    fun drawIndexed(type: GpuPrimitiveType, count: Int, indexType: GpuDataType)
}