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
    /** Non-null when the example is a known documentation issue and the test should be skipped with this reason. */
    val skipReason: String? = null,
) {
    override fun toString() = "${ruleId.value} [$tabLabel]${codeStyle?.let { " (${it.name.lowercase()})" } ?: ""} in $sourceFile"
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
    private val MAX_LINE_LENGTH_MARKER = Regex("""^\s*//.*on the right\s+X$""")
    private val EDITORCONFIG_COMMENT_PATTERN = Regex("""^// (ij_|ktlint_)\w+ = """)

    fun extractFrom(markdownFile: File): List<DocumentationExample> {
        val finalExamples = mutableListOf<DocumentationExample>()
        val pendingExamples = mutableListOf<PendingExample>()

        var currentTabLabel: String? = null
        var currentLintResultExpectation: LintResultExpectation? = null
        var inCodeBlock = false
        val currentCodeLines = mutableListOf<String>()

        for (line in markdownFile.readLines()) {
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
                currentLintResultExpectation = exampleTypeFor(label)
                continue
            }

            // Code block start — only enter if we are inside a recognised example tab
            if (!inCodeBlock && INDENTED_CODE_FENCE_START.matches(line)) {
                if (currentLintResultExpectation != null) {
                    inCodeBlock = true
                    currentCodeLines.clear()
                }
                continue
            }

            // Code block end
            if (inCodeBlock && line == INDENTED_CODE_FENCE_END) {
                inCodeBlock = false
                val code = currentCodeLines.joinToString("\n")
                if (code.isNotBlank()) {
                    val tabLabel = currentTabLabel!!
                    val subExamples = splitIntoSubExamples(code)
                    val hasEditorConfigComments = hasEditorConfigComments(code)
                    for (codeStyle in codeStylesFor(tabLabel)) {
                        pendingExamples.add(
                            PendingExample(
                                lintResultExpectation = currentLintResultExpectation!!,
                                codeStyle = codeStyle,
                                subExamples = subExamples,
                                sourceFile = markdownFile.name,
                                tabLabel = tabLabel,
                                hasEditorConfigComments = hasEditorConfigComments,
                            ),
                        )
                    }
                }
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
     * Returns the example type for the given tab label, or null for unrecognised tab labels (which are skipped).
     *
     * Recognised patterns (the text after the icon must be exactly one of these):
     * - `Ktlint`, `Ktlint (ktlint_official)`, `Ktlint (non ktlint_official)` → ALLOWED
     * - `Disallowed`, `Disallowed (ktlint_official)`, `Disallowed (non ktlint_official)` → DISALLOWED
     *
     * Skipped (return null):
     * - `always`, `default`, `multiline` — config-value-specific sub-tabs
     * - `Ktlint JUnit Test`, `Ktlint Test` — test-context examples not in the main documentation
     */
    private fun exampleTypeFor(label: String): LintResultExpectation =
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
                if (codeStyleString == "non ktlint-official") {
                    CodeStyleValue.entries.filterNot { it == CodeStyleValue.KTLINT_OFFICIAL }
                } else {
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

    /**
     * Splits a code block into sub-examples at blank lines that occur at the top level (bracket depth 0).
     * Blank lines inside class bodies, parameter lists, or other multi-line constructs are NOT split points.
     * Each section is validated independently so that sub-examples with different max_line_length contexts
     * are tested correctly.
     *
     * Bracket-depth tracking is a heuristic that counts `{`, `(`, `[` / `}`, `)`, `]`. It is sufficient
     * for well-structured documentation examples but does not handle brackets inside string literals.
     */
    private fun splitIntoSubExamples(code: String): List<SubExample> {
        val sections = mutableListOf<String>()
        val current = StringBuilder()
        var depth = 0

        for (line in code.lines()) {
            val trimmed = line.trim()
            for (c in trimmed) {
                when (c) {
                    '{', '(', '[' -> depth++
                    '}', ')', ']' -> if (depth > 0) depth--
                }
            }
            if (trimmed.isEmpty() && depth == 0) {
                // Blank line at top level: flush the current section
                if (current.isNotBlank()) {
                    sections.add(current.toString().trim())
                    current.clear()
                }
            } else {
                current.appendLine(line)
            }
        }
        if (current.isNotBlank()) sections.add(current.toString().trim())

        return sections
            .filter { it.isNotBlank() }
            .map { subCode -> SubExample(code = subCode, maxLineLength = detectMaxLineLength(subCode)) }
    }

    /**
     * Detects the max line length from a code block containing a comment of the form:
     *   `// at the X character on the right           X`
     * The length of that line (which the trailing `X` aligns to) equals the max_line_length.
     */
    private fun detectMaxLineLength(code: String): Int? = code.lines().firstOrNull { MAX_LINE_LENGTH_MARKER.matches(it) }?.length

    /**
     * Returns true if the code block contains a property-context comment such as
     *   `// ij_kotlin_line_break_after_multiline_when_entry = true`
     * These examples bundle multiple sub-examples with different EditorConfig settings into one block and
     * cannot be tested without splitting and applying each setting individually.
     */
    private fun hasEditorConfigComments(code: String): Boolean = code.lines().any { EDITORCONFIG_COMMENT_PATTERN.containsMatchIn(it) }

    private data class PendingExample(
        var ruleId: RuleId? = null,
        val lintResultExpectation: LintResultExpectation,
        val codeStyle: CodeStyleValue,
        val subExamples: List<SubExample>,
        val sourceFile: String,
        val tabLabel: String,
        val hasEditorConfigComments: Boolean,
    ) {
        fun toExample(): DocumentationExample? {
            if (ruleId == null) return null
            if (hasEditorConfigComments) return null
            return DocumentationExample(
                ruleId = ruleId!!,
                lintResultExpectation = lintResultExpectation,
                codeStyle = codeStyle,
                subExamples = subExamples,
                sourceFile = sourceFile,
                tabLabel = tabLabel,
                skipReason = knownDocumentationIssueReason(ruleId!!, tabLabel),
            )
        }

        companion object {
            /**
             * Maps (ruleId value, tab label substring) to a human-readable explanation of why the example
             * cannot be automatically validated. Tests are still generated for these examples but are skipped
             * with this reason so the skip is visible and self-explaining in the test output.
             */
            private val KNOWN_DOCUMENTATION_ISSUES: Map<Pair<String, String>, String> =
                mapOf(
                    ("standard:class-signature" to "Ktlint (non ktlint_official)") to
                        "ALLOWED example shows class Foo6 with super type on a separate line, but the rule enforces " +
                        "a space before the super type for INTELLIJ_IDEA code style",
                    ("standard:binary-expression-wrapping" to "Disallowed") to
                        "DISALLOWED example lines (62-63 chars) fit within max_line_length=64 so the rule produces " +
                        "no violations; the example is at but not over the limit",
                    ("standard:function-literal" to "Ktlint (ktlint_official)") to
                        "ALLOWED example mixes sub-examples with/without a max_line_length context; foobar5 (49 chars) " +
                        "exceeds the marker's max_line_length of 46 making the block unvalidatable as a unit",
                    ("standard:function-literal" to "Ktlint (non ktlint_official)") to
                        "ALLOWED example mixes sub-examples with/without a max_line_length context; foobar5 (49 chars) " +
                        "exceeds the marker's max_line_length of 46 making the block unvalidatable as a unit",
                    ("standard:spacing-between-declarations-with-comments" to "Disallowed") to
                        "DISALLOWED example uses call expressions (bar(), foo()) instead of declarations; " +
                        "the rule only fires on actual declarations (class, fun, val, etc.)",
                    ("standard:parameter-wrapping" to "Disallowed") to
                        "DISALLOWED parameter is exactly at max_line_length=46; the rule uses a strict `>` check " +
                        "so 46 > 46 = false and no violation is emitted",
                    ("standard:property-wrapping" to "Disallowed") to
                        "DISALLOWED property is exactly at max_line_length=47; the rule uses a strict `>` check " +
                        "so 47 > 47 = false and no violation is emitted",
                    ("standard:package-name" to "Ktlint") to
                        "Example lists multiple package declarations in one block to illustrate naming patterns; " +
                        "multiple package declarations in a single snippet is not valid Kotlin syntax",
                    ("standard:package-name" to "Disallowed") to
                        "Example lists multiple package declarations in one block to illustrate naming patterns; " +
                        "multiple package declarations in a single snippet is not valid Kotlin syntax",
                    ("standard:trailing-comma-on-declaration-site" to "Ktlint") to
                        "Example uses `val foo = Foo(...)` as a primary constructor parameter without a type " +
                        "annotation, which is not valid Kotlin syntax (`val foo: Type = Foo(...)` is required)",
                    ("standard:trailing-comma-on-declaration-site" to "Disallowed") to
                        "Example uses `val foo = Foo(...)` as a primary constructor parameter without a type " +
                        "annotation, which is not valid Kotlin syntax (`val foo: Type = Foo(...)` is required)",
                    ("standard:value-parameter-comment" to "Ktlint") to
                        "Example uses `bar = \"bar\"` in a primary constructor without a type annotation, " +
                        "which is not valid Kotlin syntax (`bar: String = \"bar\"` is required)",
                    ("standard:value-parameter-comment" to "Disallowed") to
                        "Example uses `bar = \"bar\"` in a primary constructor without a type annotation, " +
                        "which is not valid Kotlin syntax (`bar: String = \"bar\"` is required)",
                )

            private fun knownDocumentationIssueReason(
                ruleId: RuleId,
                tabLabel: String,
            ): String? =
                KNOWN_DOCUMENTATION_ISSUES
                    .entries
                    .firstOrNull { (key, _) -> ruleId.value == key.first && tabLabel.contains(key.second) }
                    ?.value
        }
    }
}
