package net.typho.rendering_util.opengl

import org.lwjgl.glfw.GLFW.*

open class GlContextBuilder : GlfwHintBuilder<GlContextBuilder>() {
    init {
        embeddedSystems(false)
        profile(GLFW_OPENGL_CORE_PROFILE)
        version(3, 3)
    }

    var debug = false
        protected set

    public override fun applyHints() = super.applyHints()

    open fun embeddedSystems(value: Boolean) = hint(GLFW_CLIENT_API, if (value) GLFW_OPENGL_ES_API else GLFW_OPENGL_API)

    open fun versionMajor(value: Int) = hint(GLFW_CONTEXT_VERSION_MAJOR, value)

    open fun versionMinor(value: Int) = hint(GLFW_CONTEXT_VERSION_MINOR, value)

    open fun version(major: Int, minor: Int) = versionMajor(major).versionMinor(minor)

    open fun robustness(value: Int) = hint(GLFW_CONTEXT_ROBUSTNESS, value)

    open fun forwardCompat(value: Boolean) = hint(GLFW_OPENGL_FORWARD_COMPAT, value)

    open fun debug(value: Boolean) = hint(GLFW_CONTEXT_DEBUG, value).also { debug = value }

    open fun profile(value: Int) = hint(GLFW_OPENGL_PROFILE, value)

    open fun releaseBehavior(value: Int) = hint(GLFW_CONTEXT_RELEASE_BEHAVIOR, value)

    open fun noError(value: Boolean) = hint(GLFW_CONTEXT_NO_ERROR, value)

    open fun creationApi(value: Int) = hint(GLFW_CONTEXT_CREATION_API, value)
}