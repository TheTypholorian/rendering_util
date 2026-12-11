package net.typho.rendering_util.opengl

import net.typho.rendering_util.glfw.toGlfwInt
import org.lwjgl.glfw.GLFW.glfwWindowHint
import org.lwjgl.glfw.GLFW.glfwWindowHintString

abstract class GlfwHintBuilder<B : GlfwHintBuilder<B>> {
    @JvmField
    protected val hints = mutableMapOf<Int, Any>()

    protected open fun applyHints() {
        hints.forEach { (hint, value) ->
            when (value) {
                is Boolean -> glfwWindowHint(hint, value.toGlfwInt())
                is Int -> glfwWindowHint(hint, value)
                is String -> glfwWindowHintString(hint, value)
                else -> throw IllegalStateException("Unsupported hint value $value for hint $hint")
            }
        }
    }

    protected open fun hint(hint: Int, value: Boolean): B {
        hints[hint] = value
        @Suppress("UNCHECKED_CAST")
        return this as B
    }

    protected open fun hint(hint: Int, value: Int): B {
        hints[hint] = value
        @Suppress("UNCHECKED_CAST")
        return this as B
    }

    protected open fun hint(hint: Int, value: String): B {
        hints[hint] = value
        @Suppress("UNCHECKED_CAST")
        return this as B
    }
}