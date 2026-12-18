package net.typho.rendering_util.api

interface ShaderInterface : AutoCloseable {
    fun interface Constructor<I : ShaderInterface> {
        fun create(context: RenderContext, shader: GpuShader<out I>): I
    }
}