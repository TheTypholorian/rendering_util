import sun.jvmstat.monitor.MonitoredVmUtil.mainClass

plugins {
    kotlin("jvm") version "2.4.21"
}

group = "net.typho"
version = "1.0.0"

repositories {
    mavenCentral()
}

dependencies {
    implementation(platform("org.lwjgl:lwjgl-bom:3.4.3"))

    implementation("org.lwjgl:lwjgl")
    implementation("org.lwjgl:lwjgl-freetype")
    implementation("org.lwjgl:lwjgl-glfw")
    implementation("org.lwjgl:lwjgl-opengl")
    implementation("org.lwjgl:lwjgl-renderdoc")
    implementation("org.lwjgl:lwjgl-shaderc")
    implementation("org.lwjgl:lwjgl-stb")
    implementation("org.lwjgl:lwjgl-tinyfd")
    implementation("org.lwjgl:lwjgl-vulkan")
    implementation("org.lwjgl:lwjgl::natives-windows")
    implementation("org.lwjgl:lwjgl-freetype::natives-windows")
    implementation("org.lwjgl:lwjgl-glfw::natives-windows")
    implementation("org.lwjgl:lwjgl-opengl::natives-windows")
    implementation("org.lwjgl:lwjgl-shaderc::natives-windows")
    implementation("org.lwjgl:lwjgl-stb::natives-windows")
    implementation("org.lwjgl:lwjgl-tinyfd::natives-windows")

    implementation("org.joml:joml:1.10.9")
    implementation("org.joml:joml-primitives:1.10.0")

    // used by lwjgl-glfw
    implementation("org.jspecify:jspecify:1.0.1")
}

kotlin {
    jvmToolchain(21)
}

tasks.register<Exec>("runRenderDoc") {
    group = "application"

    dependsOn("testClasses")

    val renderDoc = "C:/Program Files/RenderDoc/renderdoccmd.exe"
    val testClass = "TestKt"

    val testClasspath = sourceSets["test"].runtimeClasspath
    val javaPath = javaToolchains.launcherFor {
        languageVersion.set(JavaLanguageVersion.of(21))
    }

    commandLine(
        renderDoc,
        "capture",
        "--wait-for-exit",
        "--working-dir",
        project.projectDir.absolutePath,
        javaPath.get().executablePath.asFile.absolutePath,
        "-cp",
        testClasspath.asPath,
        testClass
    )
}