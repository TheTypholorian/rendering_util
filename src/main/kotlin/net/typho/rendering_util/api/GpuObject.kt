package net.typho.rendering_util.api

interface GpuObject : AutoCloseable {
    fun debugName(name: () -> String)
}