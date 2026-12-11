package net.typho.rendering_util.glfw

import net.typho.rendering_util.api.RenderContext
import net.typho.rendering_util.opengl.GlContextBuilder
import net.typho.rendering_util.opengl.GlRenderContext
import net.typho.rendering_util.opengl.GlRenderContextImpl
import net.typho.rendering_util.vulkan.VkContextBuilder
import net.typho.rendering_util.vulkan.VkRenderContext
import net.typho.rendering_util.vulkan.VkRenderContextImpl
import org.lwjgl.glfw.GLFW
import org.lwjgl.glfw.GLFWVulkan
import org.lwjgl.opengl.GL
import org.lwjgl.system.MemoryStack
import org.lwjgl.vulkan.VK10.*
import org.lwjgl.vulkan.VkDeviceCreateInfo
import org.lwjgl.vulkan.VkDeviceQueueCreateInfo
import org.lwjgl.vulkan.VkInstance
import org.lwjgl.vulkan.VkPhysicalDevice
import org.lwjgl.vulkan.VkPhysicalDeviceFeatures
import org.lwjgl.vulkan.VkPhysicalDeviceProperties
import org.lwjgl.vulkan.VkQueueFamilyProperties

sealed interface RenderContextSupplier<C : RenderContext?> {
    val share: Long?
        get() = null

    fun setup()

    fun create(handle: Long): C

    object NoApi : RenderContextSupplier<RenderContext?> {
        override fun setup() {
            GLFW.glfwWindowHint(GLFW.GLFW_CLIENT_API, GLFW.GLFW_NO_API)
        }

        override fun create(handle: Long) = null
    }

    class OpenGL(
        @JvmField
        val config: GlContextBuilder
    ) : RenderContextSupplier<GlRenderContext> {
        override fun setup() {
            config.applyHints()
        }

        override fun create(handle: Long): GlRenderContext {
            GLFW.glfwMakeContextCurrent(handle)
            return GlRenderContextImpl(handle, GL.createCapabilities())
        }
    }

    class Vulkan(
        @JvmField
        val config: VkContextBuilder
    ) : RenderContextSupplier<VkRenderContext> {
        init {
            GlfwInit.ensureInitialized()
            val buffer = GLFWVulkan.glfwGetRequiredInstanceExtensions()!!

            repeat(buffer.capacity()) {
                config.extension(buffer.stringUTF8)
            }
        }

        override fun setup() {
            config.applyHints()
        }

        override fun create(handle: Long): VkRenderContext {
            MemoryStack.stackPush().use { stack ->
                val instanceInfo = config.createInstanceInfo(stack)

                val pInstance = stack.mallocPointer(1)
                val instanceResult = vkCreateInstance(instanceInfo, null, pInstance)

                if (instanceResult != VK_SUCCESS) {
                    throw IllegalStateException("Error creating VkInstance: $instanceResult")
                }

                val instance = VkInstance(pInstance[0], instanceInfo)

                val pSurface = stack.mallocLong(1)
                val surfaceResult = GLFWVulkan.glfwCreateWindowSurface(
                    instance,
                    handle,
                    null,
                    pSurface
                )

                if (surfaceResult != VK_SUCCESS) {
                    throw IllegalStateException("Error creating window surface: $surfaceResult")
                }

                val pPhysicalDeviceCount = stack.mallocInt(1)
                vkEnumeratePhysicalDevices(instance, pPhysicalDeviceCount, null)
                val pPhysicalDevices = stack.mallocPointer(pPhysicalDeviceCount[0])
                vkEnumeratePhysicalDevices(instance, pPhysicalDeviceCount, pPhysicalDevices)

                var choice: VkPhysicalDevice? = null

                for (i in 0 until pPhysicalDeviceCount[0]) {
                    val device = VkPhysicalDevice(pPhysicalDevices.get(), instance)

                    val properties = VkPhysicalDeviceProperties.malloc(stack)
                    vkGetPhysicalDeviceProperties(device, properties)
                    val features = VkPhysicalDeviceFeatures.malloc(stack)
                    vkGetPhysicalDeviceFeatures(device, features)

                    if (config.deviceValidator.isSuitable(device, properties, features)) {
                        choice = device
                        break
                    }
                }

                choice ?: throw IllegalStateException("No GPUs support Vulkan on your device. Try updating your graphics drivers or switching to OpenGL.")

                val pQueueFamilyCount = stack.mallocInt(1)
                vkGetPhysicalDeviceQueueFamilyProperties(choice, pQueueFamilyCount, null)
                val pQueueFamilies = VkQueueFamilyProperties.malloc(pQueueFamilyCount[0])
                vkGetPhysicalDeviceQueueFamilyProperties(choice, pQueueFamilyCount, pQueueFamilies)

                val queue = pQueueFamilies.indexOfFirst { (it.queueFlags() and VK_QUEUE_GRAPHICS_BIT) != 0 }

                val deviceQueueCreateInfo = VkDeviceQueueCreateInfo.calloc(1, stack)
                    .`sType$Default`()
                    .queueFamilyIndex(queue)
                    .pQueuePriorities(stack.floats(1f))
                val deviceFeatures = VkPhysicalDeviceFeatures.calloc(stack) // TODO
                val deviceCreateInfo = VkDeviceCreateInfo.calloc(stack)
                    .`sType$Default`()
                    .pQueueCreateInfos(deviceQueueCreateInfo)
                    .pEnabledFeatures(deviceFeatures)

                return VkRenderContextImpl(instance, pSurface[0])
            }
        }
    }
}