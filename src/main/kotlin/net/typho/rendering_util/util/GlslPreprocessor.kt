package net.typho.rendering_util.util

open class GlslPreprocessor(
    @JvmField
    val code: String,
    @JvmField
    val codePath: String,
    @JvmField
    val defines: ShaderDefines,
    @JvmField
    val importLookup: (name: String) -> String
) {
    @JvmField
    protected var fileIndex = 1

    protected open fun stripVersion(code: String): String {
        val index = code.indexOfFirst { !it.isWhitespace() }

        return if (index >= 0 && code.startsWith("#version", index)) {
            code.replaceRange(index, index, "//")
        } else {
            code
        }
    }

    protected open fun applyIncludes(code: String, path: String): String {
        return buildString {
            val baseIndex = fileIndex

            code.lineSequence().forEachIndexed { index, line ->
                val tokens = line.trim().split(Regex("\\s+"))

                if (tokens.size == 2 && tokens[0] == "#include") {
                    val import = tokens[1]
                    val importPath = when {
                        // relative
                        import.first() == '"' && import.last() == '"' -> "${path.substringBeforeLast('/')}/${import.substring(1, import.length - 1)}"
                        // absolute
                        import.first() == '<' && import.last() == '>' -> import.substring(1, import.length - 1)
                        else -> throw IllegalStateException("Illegal import '$line', must be '#include \"...\"' for relative paths and '#include <...>' for absolute paths.")
                    }

                    append("#line 1 ${++fileIndex}\n")
                    append(applyIncludes(stripVersion(importLookup(importPath)), importPath))
                    append("#line ${index + 1} $baseIndex\n")
                } else {
                    append(line)
                    append('\n')
                }
            }
        }
    }

    protected open fun applyDefines(code: String, fileIndex: Int): String {
        if (code.isBlank() || defines.isEmpty()) {
            return code
        }

        var trimIndex = code.indexOfFirst { !it.isWhitespace() }

        if (trimIndex == -1) {
            trimIndex = 0
        }

        val index = if (code.startsWith("#version", startIndex = trimIndex)) {
            val endLineIndex = code.indexOf('\n', startIndex = trimIndex)
            if (endLineIndex == -1) {
                code.length
            } else {
                endLineIndex
            }
        } else 0
        val beforeDefines = code.substring(0, index)

        return beforeDefines + "\n" + defines + "\n#line ${beforeDefines.count { it == '\n' } + 1} $fileIndex" + code.substring(index)
    }

    fun apply() = applyDefines(applyIncludes(code, codePath), 1)
}