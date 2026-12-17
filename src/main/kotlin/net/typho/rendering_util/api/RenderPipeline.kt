package net.typho.rendering_util.api

interface RenderPipeline<I : ShaderInterface> {
    val setup: RenderSetup<I>
}