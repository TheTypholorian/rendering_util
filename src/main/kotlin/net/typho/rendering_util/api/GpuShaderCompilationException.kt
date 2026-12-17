package net.typho.rendering_util.api

class GpuShaderCompilationException : RuntimeException {
    constructor() : super()

    constructor(type: GpuShaderType, name: String?, message: String) : this("Error compiling ${type.name.lowercase()} shader $name:\n${message.trim()}")

    constructor(message: String?) : super(message)

    constructor(message: String?, cause: Throwable?) : super(message, cause)

    constructor(cause: Throwable?) : super(cause)

    constructor(message: String?, cause: Throwable?, enableSuppression: Boolean, writableStackTrace: Boolean) : super(
        message,
        cause,
        enableSuppression,
        writableStackTrace
    )
}