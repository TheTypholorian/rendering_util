package net.typho.rendering_util.glfw

import net.typho.rendering_util.RenderContext
import org.lwjgl.glfw.GLFW.*
import org.lwjgl.glfw.*
import org.lwjgl.system.MemoryUtil
import org.lwjgl.system.MemoryUtil.NULL
import org.lwjgl.system.jni.JNINativeInterface
import java.awt.Dimension
import java.awt.Insets
import java.awt.Point
import kotlin.properties.ReadWriteProperty
import kotlin.reflect.KProperty

open class GlfwWindow<C : RenderContext?>(
    @JvmField
    val handle: Long,
    @JvmField
    val context: C
) : AutoCloseable {
    companion object {
        @JvmStatic
        fun <C : RenderContext?> get(handle: Long) = MemoryUtil.memGlobalRefToObject<GlfwWindow<C>>(glfwGetWindowUserPointer(handle))

        @JvmStatic
        fun noApi(size: Dimension, title: String) = Builder(size, title, RenderContextSupplier.None)

        @JvmStatic
        fun opengl(
            size: Dimension,
            title: String
        ) = Builder(size, title, RenderContextSupplier.OpenGL())
    }

    open var shouldClose: Boolean
        get() = glfwWindowShouldClose(handle)
        set(value) = glfwSetWindowShouldClose(handle, value)
    open var title: String
        get() = glfwGetWindowTitle(handle) ?: ""
        set(value) = glfwSetWindowTitle(handle, value)
    open var pos: Point
        get() {
            val x = IntArray(1)
            val y = IntArray(1)
            glfwGetWindowPos(handle, x, y)
            return Point(x[0], y[0])
        }
        set(value) = glfwSetWindowPos(handle, value.x, value.y)
    open var size: Dimension
        get() {
            val width = IntArray(1)
            val height = IntArray(1)
            glfwGetWindowSize(handle, width, height)
            return Dimension(width[0], height[0])
        }
        set(value) = glfwSetWindowSize(handle, value.width, value.height)
    open val framebufferSize: Dimension
        get() {
            val width = IntArray(1)
            val height = IntArray(1)
            glfwGetFramebufferSize(handle, width, height)
            return Dimension(width[0], height[0])
        }
    open val frameSize: Insets
        get() {
            val left = IntArray(1)
            val top = IntArray(1)
            val right = IntArray(1)
            val bottom = IntArray(1)
            glfwGetWindowFrameSize(handle, left, top, right, bottom)
            return Insets(top[0], left[0], bottom[0], right[0])
        }
    open val contentScale: Pair<Float, Float>
        get() {
            val x = FloatArray(1)
            val y = FloatArray(1)
            glfwGetWindowContentScale(handle, x, y)
            return x[0] to y[0]
        }
    open var opacity: Float
        get() = glfwGetWindowOpacity(handle)
        set(value) = glfwSetWindowOpacity(handle, value)
    open val monitor: Long
        get() = glfwGetWindowMonitor(handle)
    open val focused by boolAttribDelegate(GLFW_FOCUSED)
    open var iconified: Boolean
        get() = getBoolAttrib(GLFW_ICONIFIED)
        set(value) = if (value) iconify() else restore()
    open var resizable by boolAttribDelegate(GLFW_RESIZABLE)
    open var visible: Boolean
        get() = getBoolAttrib(GLFW_VISIBLE)
        set(value) = if (value) show() else hide()
    open var decorated by boolAttribDelegate(GLFW_DECORATED)
    open var autoIconify by boolAttribDelegate(GLFW_AUTO_ICONIFY)
    open var floating by boolAttribDelegate(GLFW_FLOATING)
    open var maximized: Boolean
        get() = getBoolAttrib(GLFW_MAXIMIZED)
        set(value) = if (value) maximize() else restore()
    open val transparentFramebuffer by boolAttribDelegate(GLFW_TRANSPARENT_FRAMEBUFFER)
    open val hovered by boolAttribDelegate(GLFW_HOVERED)
    open var focusOnShow by boolAttribDelegate(GLFW_FOCUS_ON_SHOW)
    open var mousePassthrough by boolAttribDelegate(GLFW_MOUSE_PASSTHROUGH)
    open val clientApi by attribDelegate(GLFW_CLIENT_API)
    open val contextVersionMajor by attribDelegate(GLFW_CONTEXT_VERSION_MAJOR)
    open val contextVersionMinor by attribDelegate(GLFW_CONTEXT_VERSION_MINOR)
    open val contextRevision by attribDelegate(GLFW_CONTEXT_REVISION)
    open val contextRobustness by attribDelegate(GLFW_CONTEXT_ROBUSTNESS)
    open val openglForwardCompat by attribDelegate(GLFW_OPENGL_FORWARD_COMPAT)
    open val contextDebug by attribDelegate(GLFW_CONTEXT_DEBUG)
    open val openglProfile by attribDelegate(GLFW_OPENGL_PROFILE)
    open val contextReleaseBehavior by attribDelegate(GLFW_CONTEXT_RELEASE_BEHAVIOR)
    open val contextNoError by attribDelegate(GLFW_CONTEXT_NO_ERROR)
    open val contextCreationApi by attribDelegate(GLFW_CONTEXT_CREATION_API)
    @JvmField
    protected val globalSelfRef = JNINativeInterface.NewGlobalRef(this)

    init {
        glfwSetWindowUserPointer(handle, globalSelfRef)
    }

    protected open fun attribDelegate(attrib: Int) = object : ReadWriteProperty<Any, Int> {
        override fun getValue(thisRef: Any, property: KProperty<*>) = getAttrib(attrib)

        override fun setValue(thisRef: Any, property: KProperty<*>, value: Int) = setAttrib(attrib, value)
    }

    protected open fun boolAttribDelegate(attrib: Int) = object : ReadWriteProperty<Any, Boolean> {
        override fun getValue(thisRef: Any, property: KProperty<*>) = getBoolAttrib(attrib)

        override fun setValue(thisRef: Any, property: KProperty<*>, value: Boolean) = setBoolAttrib(attrib, value)
    }

    open fun setIcon(images: GLFWImage.Buffer?) = glfwSetWindowIcon(handle, images)

    open fun setSizeLimits(
        minWidth: Int,
        minHeight: Int,
        maxWidth: Int,
        maxHeight: Int
    ) = glfwSetWindowSizeLimits(handle, minWidth, minHeight, maxWidth, maxHeight)

    open fun setAspectRatio(
        numerator: Int,
        denominator: Int
    ) = glfwSetWindowAspectRatio(handle, numerator, denominator)

    open fun setMonitor(
        monitor: Long,
        x: Int,
        y: Int,
        width: Int,
        height: Int,
        refreshRate: Int
    ) = glfwSetWindowMonitor(handle, monitor, x, y, width, height, refreshRate)

    open fun getAttrib(attrib: Int) = glfwGetWindowAttrib(handle, attrib)

    open fun getBoolAttrib(attrib: Int) = getAttrib(attrib).fromGlfwBoolean()

    open fun setAttrib(attrib: Int, value: Int) = glfwSetWindowAttrib(handle, attrib, value)

    open fun setBoolAttrib(attrib: Int, value: Boolean) = setAttrib(attrib, value.toGlfwInt())

    open fun iconify() = glfwIconifyWindow(handle)

    open fun restore() = glfwRestoreWindow(handle)

    open fun maximize() = glfwMaximizeWindow(handle)

    open fun show() = glfwShowWindow(handle)

    open fun hide() = glfwHideWindow(handle)

    open fun focus() = glfwFocusWindow(handle)

    open fun requestAttention() = glfwRequestWindowAttention(handle)

    fun setPosCallback(callback: GLFWWindowPosCallbackI) = glfwSetWindowPosCallback(handle, callback)

    fun setSizeCallback(callback: GLFWWindowSizeCallbackI) = glfwSetWindowSizeCallback(handle, callback)

    fun setCloseCallback(callback: GLFWWindowCloseCallbackI) = glfwSetWindowCloseCallback(handle, callback)

    fun setRefreshCallback(callback: GLFWWindowRefreshCallbackI) = glfwSetWindowRefreshCallback(handle, callback)

    fun setFocusCallback(callback: GLFWWindowFocusCallbackI) = glfwSetWindowFocusCallback(handle, callback)

    fun setIconifyCallback(callback: GLFWWindowIconifyCallbackI) = glfwSetWindowIconifyCallback(handle, callback)

    fun setMaximizeCallback(callback: GLFWWindowMaximizeCallbackI) = glfwSetWindowMaximizeCallback(handle, callback)

    fun setFramebufferSizeCallback(callback: GLFWFramebufferSizeCallbackI) = glfwSetFramebufferSizeCallback(handle, callback)

    fun setContentScaleCallback(callback: GLFWWindowContentScaleCallbackI) = glfwSetWindowContentScaleCallback(handle, callback)

    fun setKeyCallback(callback: GLFWKeyCallbackI) = glfwSetKeyCallback(handle, callback)

    fun setCharCallback(callback: GLFWCharCallbackI) = glfwSetCharCallback(handle, callback)

    fun setCharModsCallback(callback: GLFWCharModsCallbackI) = glfwSetCharModsCallback(handle, callback)

    fun setPreeditCallback(callback: GLFWPreeditCallbackI) = glfwSetPreeditCallback(handle, callback)

    fun setIMEStatusCallback(callback: GLFWIMEStatusCallbackI) = glfwSetIMEStatusCallback(handle, callback)

    fun setPreeditCandidateCallback(callback: GLFWPreeditCandidateCallbackI) = glfwSetPreeditCandidateCallback(handle, callback)

    fun setMouseButtonCallback(callback: GLFWMouseButtonCallbackI) = glfwSetMouseButtonCallback(handle, callback)

    fun setCursorPosCallback(callback: GLFWCursorPosCallbackI) = glfwSetCursorPosCallback(handle, callback)

    fun setCursorEnterCallback(callback: GLFWCursorEnterCallbackI) = glfwSetCursorEnterCallback(handle, callback)

    fun setScrollCallback(callback: GLFWScrollCallbackI) = glfwSetScrollCallback(handle, callback)

    fun setDropCallback(callback: GLFWDropCallbackI) = glfwSetDropCallback(handle, callback)

    fun pollEvents() = glfwPollEvents()

    fun swapBuffers() {
        makeContextCurrent()
        glfwSwapBuffers(handle)
    }

    fun setSwapInterval(interval: Int) {
        makeContextCurrent()
        glfwSwapInterval(interval)
    }

    fun isCurrentContext() = glfwGetCurrentContext() == handle

    fun makeContextCurrent() {
        glfwMakeContextCurrent(handle)
    }

    override fun close() {
        JNINativeInterface.DeleteGlobalRef(globalSelfRef)
        glfwDestroyWindow(handle)
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is GlfwWindow<*>) return false

        if (handle != other.handle) return false

        return true
    }

    override fun hashCode(): Int {
        return handle.hashCode()
    }

    sealed interface RenderContextSupplier<C : RenderContext?> {
        val share: Long?
            get() = null

        fun setup(builder: Builder<C>)

        fun create(handle: Long): C

        object None : RenderContextSupplier<RenderContext?> {
            override fun setup(builder: Builder<RenderContext?>) {
                builder.hint(GLFW_CLIENT_API, GLFW_NO_API)
            }

            override fun create(handle: Long) = null
        }

        class OpenGL : RenderContextSupplier<GlRenderContext> {
        }
    }

    open class Builder<C : RenderContext?>(
        @JvmField
        protected var size: Dimension,
        @JvmField
        protected var title: String,
        @JvmField
        protected val context: RenderContextSupplier<C>
    ) {
        @JvmField
        protected val hints = mutableMapOf<Int, Any>()
        @JvmField
        protected var monitor = 0L

        open fun hint(hint: Int, value: Boolean): Builder<C> {
            hints[hint] = value
            return this
        }

        open fun hint(hint: Int, value: Int): Builder<C> {
            hints[hint] = value
            return this
        }

        open fun hint(hint: Int, value: String): Builder<C> {
            hints[hint] = value
            return this
        }

        open fun focused(value: Boolean) = hint(GLFW_FOCUSED, value)

        open fun iconified(value: Boolean) = hint(GLFW_ICONIFIED, value)

        open fun resizable(value: Boolean) = hint(GLFW_RESIZABLE, value)

        open fun visible(value: Boolean) = hint(GLFW_VISIBLE, value)

        open fun decorated(value: Boolean) = hint(GLFW_DECORATED, value)

        /**
         * Minimize fullscreen window when focus is lost
         */
        open fun autoIconify(value: Boolean) = hint(GLFW_AUTO_ICONIFY, value)

        /**
         * Show window above other windows
         */
        open fun floating(value: Boolean) = hint(GLFW_FLOATING, value)

        open fun maximized(value: Boolean) = hint(GLFW_MAXIMIZED, value)

        /**
         * Center cursor on fullscreen
         */
        open fun centerCursor(value: Boolean) = hint(GLFW_CENTER_CURSOR, value)

        open fun transparentFramebuffer(value: Boolean) = hint(GLFW_TRANSPARENT_FRAMEBUFFER, value)

        /**
         * Request focus when window shown
         */
        open fun focusOnShow(value: Boolean) = hint(GLFW_FOCUS_ON_SHOW, value)

        /**
         * Allow mouse input to pass through the window
         */
        open fun mousePassthrough(value: Boolean) = hint(GLFW_MOUSE_PASSTHROUGH, value)

        open fun positionX(value: Int) = hint(GLFW_POSITION_X, value)

        open fun positionY(value: Int) = hint(GLFW_POSITION_Y, value)

        open fun position(x: Int, y: Int) = positionX(x).positionY(y)

        open fun position(pos: Point) = position(pos.x, pos.y)

        open fun redBits(value: Int) = hint(GLFW_RED_BITS, value)

        open fun greenBits(value: Int) = hint(GLFW_GREEN_BITS, value)

        open fun blueBits(value: Int) = hint(GLFW_BLUE_BITS, value)

        open fun alphaBits(value: Int) = hint(GLFW_ALPHA_BITS, value)

        open fun depthBits(value: Int) = hint(GLFW_DEPTH_BITS, value)

        open fun stencilBits(value: Int) = hint(GLFW_STENCIL_BITS, value)

        open fun accumRedBits(value: Int) = hint(GLFW_ACCUM_RED_BITS, value)

        open fun accumGreenBits(value: Int) = hint(GLFW_ACCUM_GREEN_BITS, value)

        open fun accumBlueBits(value: Int) = hint(GLFW_ACCUM_BLUE_BITS, value)

        open fun accumAlphaBits(value: Int) = hint(GLFW_ACCUM_ALPHA_BITS, value)

        open fun auxBuffers(value: Int) = hint(GLFW_AUX_BUFFERS, value)

        open fun stereo(value: Boolean) = hint(GLFW_STEREO, value)

        open fun samplers(value: Int) = hint(GLFW_SAMPLES, value)

        open fun srgbCapable(value: Boolean) = hint(GLFW_SRGB_CAPABLE, value)

        open fun refreshRate(value: Int) = hint(GLFW_REFRESH_RATE, value)

        open fun doubleBuffer(value: Boolean) = hint(GLFW_DOUBLEBUFFER, value)

        open fun clientApi(value: Int) = hint(GLFW_CLIENT_API, value)

        open fun contextVersionMajor(value: Int) = hint(GLFW_CONTEXT_VERSION_MAJOR, value)

        open fun contextVersionMinor(value: Int) = hint(GLFW_CONTEXT_VERSION_MINOR, value)

        open fun contextVersion(major: Int, minor: Int) = contextVersionMajor(major).contextVersionMinor(minor)

        open fun contextRobustness(value: Int) = hint(GLFW_CONTEXT_ROBUSTNESS, value)

        open fun openglForwardCompat(value: Boolean) = hint(GLFW_OPENGL_FORWARD_COMPAT, value)

        open fun contextDebug(value: Boolean) = hint(GLFW_CONTEXT_DEBUG, value)

        open fun openglProfile(value: Int) = hint(GLFW_OPENGL_PROFILE, value)

        open fun contextReleaseBehavior(value: Int) = hint(GLFW_CONTEXT_RELEASE_BEHAVIOR, value)

        open fun contextNoError(value: Boolean) = hint(GLFW_CONTEXT_NO_ERROR, value)

        open fun contextCreationApi(value: Int) = hint(GLFW_CONTEXT_CREATION_API, value)

        open fun scaleToMonitor(value: Boolean) = hint(GLFW_SCALE_TO_MONITOR, value)

        open fun scaleFramebuffer(value: Boolean) = hint(GLFW_SCALE_FRAMEBUFFER, value)

        open fun cocoaFrameName(value: String) = hint(GLFW_COCOA_FRAME_NAME, value)

        open fun cocoaGraphicsSwitching(value: Boolean) = hint(GLFW_COCOA_GRAPHICS_SWITCHING, value)

        open fun x11ClassName(value: String) = hint(GLFW_X11_CLASS_NAME, value)

        open fun x11InstanceName(value: String) = hint(GLFW_X11_INSTANCE_NAME, value)

        open fun win32ShowDefault(value: Int) = hint(GLFW_WIN32_SHOWDEFAULT, value)

        open fun waylandAppId(value: String) = hint(GLFW_WAYLAND_APP_ID, value)

        open fun size(size: Dimension): Builder<C> {
            this.size = size
            return this
        }

        open fun size(width: Int, height: Int) = size(Dimension(width, height))

        open fun title(title: String): Builder<C> {
            this.title = title
            return this
        }

        open fun monitor(monitor: Long): Builder<C> {
            this.monitor = monitor
            return this
        }

        open fun build(): GlfwWindow<C> {
            GlfwInit.initialize()

            glfwDefaultWindowHints()

            context.setup(this)

            hints.forEach { (hint, value) ->
                when (value) {
                    is Boolean -> glfwWindowHint(hint, value.toGlfwInt())
                    is Int -> glfwWindowHint(hint, value)
                    is String -> glfwWindowHintString(hint, value)
                    else -> throw IllegalStateException("Unsupported hint value $value for hint $hint")
                }
            }

            val handle = glfwCreateWindow(size.width, size.height, title, monitor, context.share ?: 0L)

            if (handle == NULL) {
                throw NullPointerException("Couldn't create glfw window")
            }

            return GlfwWindow(handle, context.create(handle))
        }
    }
}