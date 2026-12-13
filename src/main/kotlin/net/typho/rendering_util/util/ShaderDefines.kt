package net.typho.rendering_util.util

class ShaderDefines {
    private val defines = mutableMapOf<String, Any?>()

    private fun define0(name: String, value: Any?): ShaderDefines {
        defines[name] = value
        return this
    }

    fun isEmpty() = defines.isEmpty()

    fun define(name: String) = define0(name, null)

    fun define(name: String, value: Int) = define0(name, value)

    fun define(name: String, value: Float) = define0(name, value)

    fun toList() = defines.entries.map { (name, value) -> if (value == null) name else "$name $value" }

    override fun toString(): String {
        return defines.entries.joinToString(separator = "\n") { (name, value) -> if (value == null) "#define $name" else "#define $name $value" }
    }
}
