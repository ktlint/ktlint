package io.github.ktlint.core.ruleset.standard

import io.github.ktlint.core.rule.engine.core.api.RuleId
import io.github.ktlint.core.rule.engine.core.api.editorconfig.CodeStyleValue
import java.io.File

internal data class DocumentationExample(
    val ruleId: RuleId,
    val type: ExampleType,
    val codeStyle: CodeStyleValue?,
    val code: String,
    val sourceFile: String,
    val tabLabel: String,
    val maxLineLength: Int?,
    /** Non-null when the example is a known documentation issue and the test should be skipped with this reason. */
    val skipReason: String? = null,
) {
    override fun toString() = "${ruleId.value} [$tabLabel] in $sourceFile"
}

internal enum class ExampleType {
    ALLOWED,
    DISALLOWED,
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
    private val ASSUME_LINE_LENGTH_PATTERN = Regex("""^\s*//.*on the right\s+X$""")
    private val EDITORCONFIG_COMMENT_PATTERN = Regex("""^// (ij_|ktlint_)\w+ = """)

    fun extractFrom(markdownFile: File): List<DocumentationExample> {
        val finalExamples = mutableListOf<DocumentationExample>()
        val pendingExamples = mutableListOf<PendingExample>()

        var currentTabLabel: String? = null
        var currentExampleType: ExampleType? = null
        var currentCodeStyle: CodeStyleValue? = null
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
                currentExampleType = null
                currentCodeStyle = null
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
                currentExampleType = null
                currentCodeStyle = null
                continue
            }

            // Tab header line
            val tabMatch = TAB_REGEX.find(line)
            if (tabMatch != null && !inCodeBlock) {
                val label = tabMatch.groupValues[1]
                currentTabLabel = label
                currentExampleType = exampleTypeFor(label)
                currentCodeStyle = codeStyleFor(label)
                continue
            }

            // Code block start — only enter if we are inside a recognised example tab
            if (!inCodeBlock && INDENTED_CODE_FENCE_START.matches(line)) {
                if (currentExampleType != null) {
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
                    pendingExamples.add(
                        PendingExample(
                            type = currentExampleType!!,
                            codeStyle = currentCodeStyle,
                            code = code,
                            sourceFile = markdownFile.name,
                            tabLabel = currentTabLabel!!,
                            maxLineLength = detectMaxLineLength(code),
                            hasEditorConfigComments = hasEditorConfigComments(code),
                            hasMultipleMaxLineLengthMarkers = hasMultipleMaxLineLengthMarkers(code),
                        ),
                    )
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
    private fun exampleTypeFor(label: String): ExampleType? {
        val textAfterIcon =
            label
                .substringAfter(":material-heart-off-outline:](#) ", "")
                .ifEmpty { label.substringAfter(":material-heart:](#) ", "") }
                .trim()
        return when (textAfterIcon) {
            "Ktlint", "Ktlint (ktlint_official)", "Ktlint (non ktlint_official)" -> ExampleType.ALLOWED
            "Disallowed", "Disallowed (ktlint_official)", "Disallowed (non ktlint_official)" -> ExampleType.DISALLOWED
            else -> null
        }
    }

    private fun codeStyleFor(label: String): CodeStyleValue? =
        when {
            label.contains("non ktlint_official") -> CodeStyleValue.INTELLIJ_IDEA
            label.contains("ktlint_official") -> CodeStyleValue.KTLINT_OFFICIAL
            else -> null
        }

    /**
     * Detects the max line length from a code block containing a comment of the form:
     *   `// at the X character on the right           X`
     * The length of that line (which the trailing `X` aligns to) equals the max_line_length.
     */
    private fun detectMaxLineLength(code: String): Int? = code.lines().firstOrNull { ASSUME_LINE_LENGTH_PATTERN.matches(it) }?.length

    /**
     * Returns true if the code block contains more than one max-line-length marker line.
     * Such blocks contain multiple sub-examples with different wrapping contexts and cannot be validated
     * as a single unit with one max_line_length setting.
     */
    private fun hasMultipleMaxLineLengthMarkers(code: String): Boolean = code.lines().count { ASSUME_LINE_LENGTH_PATTERN.matches(it) } > 1

    /**
     * Returns true if the code block contains a property-context comment such as
     *   `// ij_kotlin_line_break_after_multiline_when_entry = true`
     * These examples bundle multiple sub-examples with different EditorConfig settings into one block and
     * cannot be tested without splitting and applying each setting individually.
     */
    private fun hasEditorConfigComments(code: String): Boolean = code.lines().any { EDITORCONFIG_COMMENT_PATTERN.containsMatchIn(it) }

    private data class PendingExample(
        var ruleId: RuleId? = null,
        val type: ExampleType,
        val codeStyle: CodeStyleValue?,
        val code: String,
        val sourceFile: String,
        val tabLabel: String,
        val maxLineLength: Int?,
        val hasEditorConfigComments: Boolean,
        val hasMultipleMaxLineLengthMarkers: Boolean,
    ) {
        fun toExample(): DocumentationExample? {
            if (ruleId == null) return null
            if (hasEditorConfigComments) return null
            // Multiple max-line-length markers indicate a block that mixes sub-examples requiring
            // different max_line_length values; it cannot be validated as a single unit.
            if (hasMultipleMaxLineLengthMarkers) return null
            return DocumentationExample(
                ruleId = ruleId!!,
                type = type,
                codeStyle = codeStyle,
                code = code,
                sourceFile = sourceFile,
                tabLabel = tabLabel,
                maxLineLength = maxLineLength,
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
