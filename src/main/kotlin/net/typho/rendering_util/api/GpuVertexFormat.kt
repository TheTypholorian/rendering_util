package net.typho.rendering_util.api

data class GpuVertexFormat(
    @JvmField
    val elements: List<GpuVertexElement>
) {
    val stride: Int
        get() = elements.sumOf { it.type.size * it.count + it.padding }

    constructor(vararg elements: GpuVertexElement) : this(listOf(*elements))

    @JvmName("getBufferSize")
    operator fun times(vertices: Int) = stride * vertices

    override fun toString(): String {
        return elements.joinToString(separator = " ")
    }
}