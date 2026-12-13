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
import org.lwjgl.glfw.GLFWVulkan.glfwCreateWindowSurface
import org.lwjgl.opengl.GL
import org.lwjgl.system.MemoryStack
import org.lwjgl.vulkan.KHRSurface.vkGetPhysicalDeviceSurfaceSupportKHR
import org.lwjgl.vulkan.VK10.*
import org.lwjgl.vulkan.VkDevice
import org.lwjgl.vulkan.VkDeviceCreateInfo
import org.lwjgl.vulkan.VkDeviceQueueCreateInfo
import org.lwjgl.vulkan.VkExtensionProperties
import org.lwjgl.vulkan.VkInstance
import org.lwjgl.vulkan.VkPhysicalDevice
import org.lwjgl.vulkan.VkPhysicalDeviceFeatures
import org.lwjgl.vulkan.VkPhysicalDeviceProperties
import org.lwjgl.vulkan.VkQueue
import org.lwjgl.vulkan.VkQueueFamilyProperties

interface RenderContextSupplier<C : RenderContext?> {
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

    open class OpenGL(
        @JvmField
        val config: GlContextBuilder
    ) : RenderContextSupplier<GlRenderContext> {
        override fun setup() {
            config.applyHints()
        }

        override fun create(handle: Long): GlRenderContext {
            GLFW.glfwMakeContextCurrent(handle)
            return GlRenderContextImpl(handle, config.debug, GL.createCapabilities())
        }
    }

    open class Vulkan(
        @JvmField
        val config: VkContextBuilder
    ) : RenderContextSupplier<VkRenderContext> {
        init {
            GlfwInit.ensureInitialized()
            val buffer = GLFWVulkan.glfwGetRequiredInstanceExtensions()!!

            repeat(buffer.capacity()) {
                config.extension(buffer.stringUTF8)
            }

            config.extension("VK_KHR_swapchain")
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
                val surfaceResult = glfwCreateWindowSurface(instance, handle, null, pSurface)

                if (surfaceResult != VK_SUCCESS) {
                    throw IllegalStateException("Error creating surface: $surfaceResult")
                }

                val pPhysicalDeviceCount = stack.mallocInt(1)
                vkEnumeratePhysicalDevices(instance, pPhysicalDeviceCount, null)
                val pPhysicalDevices = stack.mallocPointer(pPhysicalDeviceCount[0])
                vkEnumeratePhysicalDevices(instance, pPhysicalDeviceCount, pPhysicalDevices)

                var physicalDevice: VkPhysicalDevice? = null

                for (i in 0 until pPhysicalDeviceCount[0]) {
                    val option = VkPhysicalDevice(pPhysicalDevices.get(), instance)

                    val properties = VkPhysicalDeviceProperties.malloc(stack)
                    vkGetPhysicalDeviceProperties(option, properties)
                    val features = VkPhysicalDeviceFeatures.malloc(stack)
                    vkGetPhysicalDeviceFeatures(option, features)

                    val extensionCount = stack.mallocInt(1)
                    vkEnumerateDeviceExtensionProperties(option, null as CharSequence?, extensionCount, null)
                    val extensions = VkExtensionProperties.calloc(extensionCount[0], stack)
                    vkEnumerateDeviceExtensionProperties(option, null as CharSequence?, extensionCount, extensions)

                    // TODO check for queue families in here instead

                    if (config.deviceValidator.isSuitable(option, properties, features, extensions, stack)) {
                        physicalDevice = option
                        break
                    }
                }

                physicalDevice ?: throw IllegalStateException("No GPUs support Vulkan on your device. Try updating your graphics drivers or switching to OpenGL.")

                val pQueueFamilyCount = stack.mallocInt(1)
                vkGetPhysicalDeviceQueueFamilyProperties(physicalDevice, pQueueFamilyCount, null)
                val pQueueFamilies = VkQueueFamilyProperties.malloc(pQueueFamilyCount[0])
                vkGetPhysicalDeviceQueueFamilyProperties(physicalDevice, pQueueFamilyCount, pQueueFamilies)

                val graphicsFamily = pQueueFamilies.indexOfFirst { (it.queueFlags() and VK_QUEUE_GRAPHICS_BIT) != 0 }
                val pSupported = stack.mallocInt(1)
                val presentFamily = pQueueFamilies.withIndex().indexOfFirst { (index, value) ->
                    vkGetPhysicalDeviceSurfaceSupportKHR(physicalDevice, index, pSurface[0], pSupported)
                    pSupported[0] != 0
                }

                val deviceQueueCreateInfo = VkDeviceQueueCreateInfo.calloc(2, stack)

                deviceQueueCreateInfo[0]
                    .`sType$Default`()
                    .queueFamilyIndex(graphicsFamily)
                    .pQueuePriorities(stack.floats(1f))
                deviceQueueCreateInfo[1]
                    .`sType$Default`()
                    .queueFamilyIndex(graphicsFamily)
                    .pQueuePriorities(stack.floats(1f))

                val deviceFeatures = VkPhysicalDeviceFeatures.calloc(stack) // TODO
                val deviceCreateInfo = VkDeviceCreateInfo.calloc(stack)
                    .`sType$Default`()
                    .pQueueCreateInfos(deviceQueueCreateInfo)
                    .pEnabledFeatures(deviceFeatures)
                    .ppEnabledExtensionNames(instanceInfo.ppEnabledExtensionNames())
                    .ppEnabledLayerNames(instanceInfo.ppEnabledLayerNames())
                val pDevice = stack.mallocPointer(1)
                val deviceResult = vkCreateDevice(physicalDevice, deviceCreateInfo, null, pDevice)

                if (deviceResult != VK_SUCCESS) {
                    throw IllegalStateException("Error creating device: $deviceResult")
                }

                val device = VkDevice(pDevice[0], physicalDevice, deviceCreateInfo)

                val pQueue = stack.mallocPointer(1)

                vkGetDeviceQueue(device, graphicsFamily, 0, pQueue)
                val graphicsQueue = VkQueue(pQueue[0], device)

                vkGetDeviceQueue(device, presentFamily, 0, pQueue)
                val presentQueue = VkQueue(pQueue[0], device)

                return VkRenderContextImpl(config.debug, instance, pSurface[0])
            }
        }
    }
}