package net.typho.rendering_util.api

class GpuProgramLinkException : RuntimeException {
    constructor() : super()

    constructor(name: String?, message: String) : this("Error linking program $name:\n${message.trim()}")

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