package io.github.ktlint.core.ruleset.standard

import io.github.ktlint.core.rule.engine.core.api.RuleId
import io.github.ktlint.core.rule.engine.core.api.editorconfig.CodeStyleValue
import java.io.File

/**
 * A single validatable code snippet within a [DocumentationExample], separated from others by a blank line. Each [SubExample] can have its
 * own `.editconfig` settings that are relevant for the code snippet.
 *
 */
internal data class SubExample(
    val code: String,
    val maxLineLength: Int?,
    /** The line number in the markdown file of the first line of [code]. */
    val lineNumber: Int,
    val editorConfigProperties: Map<String, String> = emptyMap(),
    /**
     * The violations listed in a trailing "// Reports violations below:" comment block, or null when the sub-example has no such block.
     * Line numbers are relative to [code], which does not include the comment block.
     */
    val expectedViolations: List<ExpectedViolation>? = null,
)

internal data class ExpectedViolation(
    val line: Int,
    val col: Int,
    val detail: String,
    val ruleId: String,
)

/**
 * A documentation example is always contained in a single mkdoc tab container for which the tab name starts with either
 * "[:material-heart:](#)" for code that is valid (e.g. has no ktlint violations) or "[:material-heart-off-outline:](#)" for code that
 * contains at least one ktlint violation. A single [DocumentationExample] consists of one or more [SubExample]. [SubExample]'s are
 * separated by a blank line. Each [SubExample] can set relevant `.editorconfig` settings.
 */
internal data class DocumentationExample(
    val ruleId: RuleId,
    val lintResultExpectation: LintResultExpectation,
    val codeStyle: CodeStyleValue,
    val subExamples: List<SubExample>,
    val sourceFile: String,
    val tabLabel: String,
) {
    /** The line number in the markdown file of the first line of the first sub-example. */
    val lineNumber: Int get() = subExamples.first().lineNumber

    override fun toString() = "${ruleId.value} - ${codeStyle.name.lowercase()} - $sourceFile ($tabLabel)"
}

internal enum class LintResultExpectation {
    NO_VIOLATIONS,
    WITH_VIOLATIONS,
}

/**
 * Extracts Kotlin code examples from the ktlint snapshot documentation markdown files. Each extracted example is
 * associated with its rule id and labelled as either an allowed or a disallowed example.
 *
 * The rule id line in the documentation comes AFTER the code examples (at the end of each rule section). The extractor
 * uses a pending-list approach: examples are collected without a rule id until the "Rule id:" line is encountered, at
 * which point the pending list is flushed with the now-known rule id.
 */
internal object DocumentationExampleExtractor {
    private val RULE_ID_REGEX = Regex("""^Rule id: `([^`]+)`$""")
    private val SECTION_HEADING_REGEX = Regex("""^#{1,6} .+""")
    private val TAB_REGEX = Regex("""^=== "(.+)"$""")
    private val INDENTED_CODE_FENCE_START = Regex("""^ {4}```kotlin.*""")
    private const val INDENTED_CODE_FENCE_END = "    ```"
    private val MAX_LINE_LENGTH_MARKER = Regex("""^\s*//.*at the X character on the right\s+X$""")
    private const val REPORTS_VIOLATIONS_MARKER = "// Reports violations below:"
    private val EXPECTED_VIOLATION_REGEX = Regex("""^//\s+line (\d+), col (\d+): (.*) \[([^]]+)]$""")
    private val EDITORCONFIG_PROPERTY_REGEX = Regex("""^//\s+((?:ij_|ktlint_)\w+)\s*=\s*(.+)$""")
    private val DO_NOT_SPLIT_MARKER = Regex("""^\s*<!-- ktlint-doc: do-not-split-in-sub-examples-on-blank-line -->\s*$""")
    private val CODE_STYLE_STRINGS = CodeStyleValue.entries.map { it.name }

    fun extractFrom(markdownFile: File): List<DocumentationExample> {
        val finalExamples = mutableListOf<DocumentationExample>()
        val pendingExamples = mutableListOf<PendingExample>()

        var currentTabLabel: String? = null
        var currentTabLine = 0
        var currentLintResultExpectation: LintResultExpectation? = null
        var doNotSplit = false
        var inCodeBlock = false
        val currentCodeLines = mutableListOf<String>()
        var codeStartLine = 0

        for ((index, line) in markdownFile.readLines().withIndex()) {
            // New section heading — reset tab state; pending examples wait for the Rule id line
            if (SECTION_HEADING_REGEX.matches(line)) {
                if (pendingExamples.isNotEmpty()) {
                    // This heading started before we saw a Rule id for the pending examples;
                    // drop them (malformed markdown or intro section without a rule).
                    pendingExamples.clear()
                }
                currentTabLabel = null
                currentLintResultExpectation = null
                continue
            }

            // Rule id line — assign the rule id to all pending examples and flush
            val ruleIdMatch = RULE_ID_REGEX.find(line.trim())
            if (ruleIdMatch != null) {
                val ruleId = RuleId(ruleIdMatch.groupValues[1])
                pendingExamples.forEach { it.ruleId = ruleId }
                finalExamples.addAll(pendingExamples.mapNotNull { it.toExample() })
                pendingExamples.clear()
                // Reset tab state so code blocks in the "Suppress or disable" section are ignored
                currentTabLabel = null
                currentLintResultExpectation = null
                continue
            }

            // Tab header line
            val tabMatch = TAB_REGEX.find(line)
            if (tabMatch != null && !inCodeBlock) {
                val label = tabMatch.groupValues[1]
                currentTabLabel = label
                currentTabLine = index + 1
                currentLintResultExpectation = lintResultExpectation(label)
                doNotSplit = false
                continue
            }

            // Invisible (HTML comment) marker between the tab header and the code fence: do not split the code into sub-examples
            if (!inCodeBlock && currentLintResultExpectation != null && DO_NOT_SPLIT_MARKER.matches(line)) {
                doNotSplit = true
                continue
            }

            // Code block start — only enter if we are inside a recognised example tab
            if (!inCodeBlock && INDENTED_CODE_FENCE_START.matches(line)) {
                if (currentLintResultExpectation != null) {
                    inCodeBlock = true
                    currentCodeLines.clear()
                    // Line numbers are 1-based; the code starts on the line after the fence
                    codeStartLine = index + 2
                }
                continue
            }

            // Code block end
            if (inCodeBlock && line == INDENTED_CODE_FENCE_END) {
                inCodeBlock = false
                val code = currentCodeLines.joinToString("\n")
                if (code.isNotBlank()) {
                    val tabLabel = currentTabLabel!!
                    val subExamples =
                        if (doNotSplit) {
                            listOf(singleSubExample(code, codeStartLine))
                        } else {
                            splitIntoSubExamples(code, codeStartLine)
                        }
                    val codeStyles =
                        try {
                            codeStylesFor(tabLabel)
                        } catch (e: IllegalStateException) {
                            error(
                                "${e.message} on line $currentTabLine in file ${markdownFile.path}",
                            )
                        }
                    for (codeStyle in codeStyles) {
                        pendingExamples.add(
                            PendingExample(
                                lintResultExpectation = currentLintResultExpectation!!,
                                codeStyle = codeStyle,
                                subExamples = subExamples,
                                sourceFile = markdownFile.name,
                                tabLabel = tabLabel,
                            ),
                        )
                    }
                }
                // A tab section ends with the end for the first code block. Any code block found between the end of the current tab and the
                // next tab has to be ignored as we won't know whether this code should or should not produce any lint violation.
                currentCodeLines.clear()
                currentTabLabel = null
                currentLintResultExpectation = null
                doNotSplit = false
                continue
            }

            // Accumulate code block content, stripping the leading 4-space markdown indentation
            if (inCodeBlock) {
                currentCodeLines.add(if (line.startsWith("    ")) line.substring(4) else line)
            }
        }

        return finalExamples
    }

    /**
     * The [LintResultExpectation] based on the icon at the start of the label.
     */
    private fun lintResultExpectation(label: String): LintResultExpectation =
        if (label.startsWith("[:material-heart-off-outline:](#)")) {
            LintResultExpectation.WITH_VIOLATIONS
        } else {
            LintResultExpectation.NO_VIOLATIONS
        }

    /**
     * Returns the code styles to test for a given tab label
     */
    private fun codeStylesFor(label: String): List<CodeStyleValue> =
        label
            // Get rid of the icon ("[:material-heart-off-outline:](#)" or "[:material-heart:](#)" in the tab label
            .substringAfter("(#) ", "")
            // Find text between parentheses
            .substringAfter("(", "")
            .substringBefore(")")
            .trim()
            .let { codeStyleString ->
                when (codeStyleString) {
                    "" -> {
                        CodeStyleValue.entries
                    }

                    "non ktlint_official" -> {
                        CodeStyleValue.entries.filterNot { it == CodeStyleValue.KTLINT_OFFICIAL }
                    }

                    else -> {
                        codeStyleString
                            .split(",")
                            .map { it.trim().uppercase() }
                            .filter { it.isNotBlank() }
                            .forEach {
                                if (it !in CODE_STYLE_STRINGS) {
                                    error("Cannot map value '$it' to a CodeStyleValue")
                                }
                            }
                        CodeStyleValue
                            .entries
                            .filter { codeStyleString.isBlank() || codeStyleString.contains(it.name, ignoreCase = true) }
                            .also {
                                if (it.isEmpty()) {
                                    error("Cannot determine code styles for tab with name '$label'")
                                }
                            }
                    }
                }
            }

    /**
     * Splits a code block into sub-examples at blank lines that occur at the top level (bracket depth 0).
     * Blank lines inside class bodies, parameter lists, or other multi-line constructs are NOT split points.
     * Each section is validated independently so that sub-examples with different max_line_length contexts
     * are tested correctly.
     *
     * Bracket-depth tracking is a heuristic that counts `{`, `(`, `[` / `}`, `)`, `]`. It is sufficient
     * for well-structured documentation examples but does not handle brackets inside string literals.
     */
    private fun splitIntoSubExamples(
        code: String,
        codeStartLine: Int,
    ): List<SubExample> {
        val sections = mutableListOf<Pair<Int, String>>()
        var sectionStartLine = codeStartLine
        val current = StringBuilder()
        var depth = 0

        for ((index, line) in code.lines().withIndex()) {
            val trimmed = line.trim()
            if (!line.startsWith("//")) {
                for (c in trimmed) {
                    when (c) {
                        '{', '(', '[' -> depth++
                        '}', ')', ']' -> if (depth > 0) depth--
                    }
                }
            }
            if (trimmed.isEmpty() && depth == 0) {
                // Blank line at top level: flush the current section
                if (current.isNotBlank()) {
                    sections.add(Pair(sectionStartLine, current.toString().trim()))
                    current.clear()
                    // Calculate start line of next section
                    sectionStartLine = codeStartLine + index + 1
                }
            } else {
                current.appendLine(line)
            }
        }
        if (current.isNotBlank()) sections.add(Pair(sectionStartLine, current.toString().trim()))

        return sections
            .filter { (_, section) -> section.isNotBlank() }
            .map { (startLine, section) -> singleSubExample(section, startLine) }
    }

    /**
     * Creates a [SubExample] from [section] without any trimming of leading blank lines, so that such lines remain part of the code.
     */
    private fun singleSubExample(
        section: String,
        startLine: Int,
    ): SubExample {
        val (subCode, expectedViolations) = splitOffExpectedViolations(section)
        return SubExample(
            code = subCode,
            maxLineLength = detectMaxLineLength(subCode),
            lineNumber = startLine,
            editorConfigProperties = extractEditorConfigProperties(subCode),
            expectedViolations = expectedViolations,
        )
    }

    /**
     * Splits a trailing "// Reports violations below:" comment block from the code. Returns the code without that block and the parsed
     * violations, or the unchanged code and null when the section has no such block.
     */
    private fun splitOffExpectedViolations(section: String): Pair<String, List<ExpectedViolation>?> {
        val lines = section.lines()
        val markerIndex = lines.indexOfLast { it.trim() == REPORTS_VIOLATIONS_MARKER }
        if (markerIndex < 0) return Pair(section, null)
        val violations =
            lines
                .drop(markerIndex + 1)
                .filter { it.isNotBlank() }
                .map { line ->
                    val match =
                        EXPECTED_VIOLATION_REGEX.find(line.trim())
                            ?: error("Cannot parse expected violation '$line' in sub-example:\n$section")
                    ExpectedViolation(
                        line = match.groupValues[1].toInt(),
                        col = match.groupValues[2].toInt(),
                        detail = match.groupValues[3],
                        ruleId = match.groupValues[4],
                    )
                }
        return Pair(lines.take(markerIndex).joinToString("\n").trimEnd(), violations)
    }

    /**
     * Detects the max line length from a code block containing a comment of the form:
     *   `// at the X character on the right           X`
     * The length of that line (which the trailing `X` aligns to) equals the max_line_length.
     */
    private fun detectMaxLineLength(code: String): Int? = code.lines().firstOrNull { MAX_LINE_LENGTH_MARKER.matches(it) }?.length

    /**
     * Extracts editorconfig property overrides from comments of the form `// property = value` or
     * `//     property = value` (indented). Property names must start with `ij_` or `ktlint_`.
     */
    private fun extractEditorConfigProperties(code: String): Map<String, String> =
        code
            .lines()
            .mapNotNull { line -> EDITORCONFIG_PROPERTY_REGEX.find(line) }
            .associate { match -> match.groupValues[1] to match.groupValues[2].trim() }

    private data class PendingExample(
        var ruleId: RuleId? = null,
        val lintResultExpectation: LintResultExpectation,
        val codeStyle: CodeStyleValue,
        val subExamples: List<SubExample>,
        val sourceFile: String,
        val tabLabel: String,
    ) {
        fun toExample(): DocumentationExample? {
            if (ruleId == null) return null
            return DocumentationExample(
                ruleId = ruleId!!,
                lintResultExpectation = lintResultExpectation,
                codeStyle = codeStyle,
                subExamples = subExamples,
                sourceFile = sourceFile,
                tabLabel = tabLabel,
            )
        }
    }
}
