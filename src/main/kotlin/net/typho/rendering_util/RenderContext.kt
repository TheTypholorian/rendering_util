package net.typho.rendering_util

import net.typho.rendering_util.api.GpuBuffer
import net.typho.rendering_util.opengl.GlBufferTarget
import net.typho.rendering_util.opengl.GlBufferUsage

abstract class RenderContext {
    abstract fun createBuffer(length: Int, target: GlBufferTarget, usage: GlBufferUsage): GpuBuffer
}