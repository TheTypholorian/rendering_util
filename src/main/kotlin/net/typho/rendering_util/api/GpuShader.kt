package net.typho.rendering_util.api

interface GpuShader : AutoCloseable {
    val format: GpuVertexFormat
}