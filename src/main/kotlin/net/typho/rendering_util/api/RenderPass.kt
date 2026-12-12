package net.typho.rendering_util.api

import net.typho.rendering_util.util.DrawInfo

interface RenderPass : AutoCloseable {
    val pipeline: RenderPipeline
    var vertexArray: GpuVertexArray

    fun setUniform(name: String, value: Any)

    fun drawIndexed(type: GpuPrimitiveType, count: Int, indexType: GpuDataType)

    fun draw(info: DrawInfo) {
        vertexArray = info.vertexArray
        info.uniforms.forEach { (name, value) -> setUniform(name, value) }
        drawIndexed(info.primitiveType, info.indexCount, info.indexType)
    }
}