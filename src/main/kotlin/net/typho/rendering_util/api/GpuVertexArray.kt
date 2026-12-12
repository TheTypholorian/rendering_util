package net.typho.rendering_util.api

interface GpuVertexArray : GpuObject {
    val format: GpuVertexFormat

    // TODO multiple vertex buffers
    // TODO mutable vertex arrays
    val vertexBuffer: GpuBuffer
    val indexBuffer: GpuBuffer?
}