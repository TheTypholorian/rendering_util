package net.typho.rendering_util.opengl

import net.typho.rendering_util.api.RenderPipeline
import net.typho.rendering_util.api.RenderSetup
import net.typho.rendering_util.api.ShaderInterface

open class GlRenderPipeline<I : ShaderInterface>(
    override val setup: RenderSetup<I>
) : RenderPipeline<I> {
}