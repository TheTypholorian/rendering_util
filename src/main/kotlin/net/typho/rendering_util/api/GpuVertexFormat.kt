package net.typho.rendering_util.api

data class GpuVertexFormat(
    @JvmField
    val elements: List<GpuVertexElement>
) {
    companion object {
        @JvmField
        val text = GpuVertexFormat(
            GpuVertexElement("a_Position", GpuDataType.FLOAT, 2),
            GpuVertexElement("a_TexCoord", GpuDataType.FLOAT, 2),
            GpuVertexElement("a_Color", GpuDataType.UNSIGNED_BYTE, 4, interpretation = GpuVertexElement.Interpretation.NORMALIZED),
        )
    }

    val stride: Int
        get() = elements.sumOf { it.type.size * it.count + it.padding }

    constructor(vararg elements: GpuVertexElement) : this(listOf(*elements))

    @JvmName("getBufferSize")
    operator fun times(vertices: Int) = stride * vertices
}