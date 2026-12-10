package net.typho.rendering_util.api

import net.typho.rendering_util.opengl.GlBufferTarget
import net.typho.rendering_util.opengl.GlBufferUsage
import org.joml.Vector4f
import org.joml.Vector4fc
import java.awt.Color

interface RenderContext {
    fun createBuffer(length: Int, target: GlBufferTarget, usage: GlBufferUsage): GpuBuffer

    fun createVertexArray(vertexBuffer: GpuBuffer, format: GpuVertexFormat, indexBuffer: GpuBuffer?): GpuVertexArray

    fun createShader(format: GpuVertexFormat, fragmentData: List<String>, code: Map<GpuShaderType, String>): GpuShader

    fun clearColor(argb: Int) = clearColor(Color(argb, true))

    fun clearColor(color: Color) = clearColor(Vector4f(color.red / 255f, color.green / 255f, color.blue / 255f, color.alpha / 255f))

    fun clearColor(color: Vector4fc) = clear(color, null, null)

    fun clearDepth(depth: Double) = clear(null, depth, null)

    fun clearStencil(stencil: Int) = clear(null, null, stencil)

    fun clear(color: Vector4fc?, depth: Double?, stencil: Int?)
}