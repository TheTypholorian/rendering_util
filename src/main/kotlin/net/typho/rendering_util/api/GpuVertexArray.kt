package net.typho.rendering_util.api

interface GpuVertexArray : GpuObject {
    val format: GpuVertexFormat

    // TODO multiple vertex buffers
    val vertexBuffer: GpuBuffer
    val indexBuffer: GpuBuffer?
}