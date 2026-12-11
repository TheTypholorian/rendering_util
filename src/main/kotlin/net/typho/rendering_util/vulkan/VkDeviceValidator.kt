package net.typho.rendering_util.vulkan

import org.lwjgl.system.MemoryStack
import org.lwjgl.vulkan.VkExtensionProperties
import org.lwjgl.vulkan.VkPhysicalDevice
import org.lwjgl.vulkan.VkPhysicalDeviceFeatures
import org.lwjgl.vulkan.VkPhysicalDeviceProperties

fun interface VkDeviceValidator {
    fun isSuitable(
        device: VkPhysicalDevice,
        properties: VkPhysicalDeviceProperties,
        features: VkPhysicalDeviceFeatures,
        extensions: VkExtensionProperties.Buffer,
        stack: MemoryStack
    ): Boolean
}