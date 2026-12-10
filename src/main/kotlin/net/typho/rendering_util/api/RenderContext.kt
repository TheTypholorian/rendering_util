package net.typho.rendering_util.api

import net.typho.rendering_util.opengl.GlBufferTarget
import net.typho.rendering_util.opengl.GlBufferUsage

interface RenderContext {
    fun createBuffer(length: Int, target: GlBufferTarget, usage: GlBufferUsage): GpuBuffer

    fun createVertexArray(vertexBuffer: GpuBuffer, format: GpuVertexFormat, indexBuffer: GpuBuffer?): GpuVertexArray

    fun createShader(format: GpuVertexFormat, fragmentData: List<String>, code: Map<GpuShaderType, String>): GpuShader
}