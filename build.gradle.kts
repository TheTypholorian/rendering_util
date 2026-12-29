plugins {
    kotlin("jvm") version "2.4.21"
}

group = "net.typho"
version = "1.0.0"

repositories {
    mavenCentral()
    maven("https://typho.net/maven")
}

dependencies {
    api(platform("org.lwjgl:lwjgl-bom:3.4.3"))

    api("org.lwjgl:lwjgl")
    api("org.lwjgl:lwjgl-freetype")
    api("org.lwjgl:lwjgl-glfw")
    api("org.lwjgl:lwjgl-opengl")
    api("org.lwjgl:lwjgl-renderdoc")
    api("org.lwjgl:lwjgl-shaderc")
    api("org.lwjgl:lwjgl-stb")
    api("org.lwjgl:lwjgl-tinyfd")
    api("org.lwjgl:lwjgl-vulkan")
    api("org.lwjgl:lwjgl::natives-windows")
    api("org.lwjgl:lwjgl-freetype::natives-windows")
    api("org.lwjgl:lwjgl-glfw::natives-windows")
    api("org.lwjgl:lwjgl-opengl::natives-windows")
    api("org.lwjgl:lwjgl-shaderc::natives-windows")
    api("org.lwjgl:lwjgl-stb::natives-windows")
    api("org.lwjgl:lwjgl-tinyfd::natives-windows")

    api("org.joml:joml:1.10.9")
    api("org.joml:joml-primitives:1.10.0")

    // used by lwjgl-glfw
    api("org.jspecify:jspecify:1.0.1")

    api("net.typho:standard_util:1.2.3")
}

kotlin {
    jvmToolchain(21)
}