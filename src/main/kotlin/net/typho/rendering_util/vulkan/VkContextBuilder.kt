package net.typho.rendering_util.vulkan

import net.typho.rendering_util.opengl.GlfwHintBuilder
import org.lwjgl.glfw.GLFW.GLFW_CLIENT_API
import org.lwjgl.glfw.GLFW.GLFW_NO_API
import org.lwjgl.system.MemoryStack
import org.lwjgl.vulkan.VK10.VK_API_VERSION_1_0
import org.lwjgl.vulkan.VkApplicationInfo
import org.lwjgl.vulkan.VkInstanceCreateInfo

open class VkContextBuilder : GlfwHintBuilder<VkContextBuilder>() {
    init {
        hint(GLFW_CLIENT_API, GLFW_NO_API)
    }

    @JvmField
    protected var applicationName: String? = null
    @JvmField
    protected var applicationVersion: Int? = null
    @JvmField
    protected var engineName: String? = null
    @JvmField
    protected var engineVersion: Int? = null
    @JvmField
    protected var apiVersion = VK_API_VERSION_1_0

    @JvmField
    protected val validationLayers = mutableSetOf<String>()
    @JvmField
    protected val extensions = mutableSetOf<String>()

    var debug = false
        protected set

    var deviceValidator = VkDeviceValidator { device, properties, features, extensions, stack ->
        extensions.map { it.extensionNameString() }.containsAll(this.extensions)
    }
    	protected set

    public override fun applyHints() = super.applyHints()

    fun applicationName(name: String): VkContextBuilder {
        applicationName = name
        return this
    }

    fun applicationVersion(version: Int): VkContextBuilder {
        applicationVersion = version
        return this
    }

    fun engineName(name: String): VkContextBuilder {
        engineName = name
        return this
    }

    fun engineVersion(version: Int): VkContextBuilder {
        engineVersion = version
        return this
    }

    fun apiVersion(version: Int): VkContextBuilder {
        apiVersion = version
        return this
    }

    fun validationLayer(layer: String): VkContextBuilder {
        validationLayers.add(layer)
        return this
    }

    fun extension(extension: String): VkContextBuilder {
        extensions.add(extension)
        return this
    }

    fun validateDevice(validator: VkDeviceValidator): VkContextBuilder {
        val old = deviceValidator
        deviceValidator = VkDeviceValidator { device, properties, features, extensions, stack ->
            old.isSuitable(device, properties, features, extensions, stack) && validator.isSuitable(device, properties, features, extensions, stack)
        }
        return this
    }

    fun debug(value: Boolean): VkContextBuilder {
        debug = value
        return this
    }

    open fun createInstanceInfo(stack: MemoryStack) = VkInstanceCreateInfo.calloc(stack).apply {
        `sType$Default`()
        pApplicationInfo(VkApplicationInfo.calloc(stack).apply {
            `sType$Default`()
            applicationName?.let { pApplicationName(stack.UTF8(it)) }
            applicationVersion?.let { applicationVersion(it) }
            engineName?.let { pEngineName(stack.UTF8(it)) }
            engineVersion?.let { engineVersion(it) }
            apiVersion(apiVersion)
        })

        if (validationLayers.isNotEmpty()) {
            val pointers = stack.mallocPointer(validationLayers.size)
            validationLayers.forEach { pointers.put(stack.UTF8(it)) }
            ppEnabledLayerNames(pointers.flip())
        }

        if (extensions.isNotEmpty()) {
            val pointers = stack.mallocPointer(extensions.size)
            extensions.forEach { pointers.put(stack.UTF8(it)) }
            ppEnabledExtensionNames(pointers.flip())
        }
    }
}