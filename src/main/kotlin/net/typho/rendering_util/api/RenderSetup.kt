package net.typho.rendering_util.api

data class RenderSetup<I : ShaderInterface>(
    @JvmField
    val shader: GpuShader<I>
)
