package net.typho.rendering_util

interface RenderContext : AutoCloseable {
    companion object {
        @JvmField
        val current = ThreadLocal<RenderContext>()
    }

    fun bind()
}