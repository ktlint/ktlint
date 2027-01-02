package io.github.ktlint.core.ruleset.standard.rules

import io.github.ktlint.core.test.KtLintAssertThat.Companion.assertThatRule
import io.github.ktlint.core.test.LintViolation
import io.github.ktlint.core.test.MULTILINE_STRING_QUOTE
import org.junit.jupiter.api.Test

class WhenEntryBracingTest {
    private val whenEntryBracingRuleAssertThat = assertThatRule { WhenEntryBracing() }

    @Test
    fun `Given a when-statement for which no entry has a block body then do not reformat`() {
        val code =
            """
            val foo =
                when (bar) {
                    BAR1 -> "bar1"
                    BAR2 -> "bar2"
                    else -> null
                }
            """.trimIndent()
        whenEntryBracingRuleAssertThat(code).hasNoLintViolations()
    }

    @Test
    fun `Given a when-statement for which all entries have a block body then do not reformat`() {
        val code =
            """
            val foo =
                when (bar) {
                    BAR1 -> { "bar1" }
                    BAR2 -> { "bar2" }
                    else -> { null }
                }
            """.trimIndent()
        whenEntryBracingRuleAssertThat(code).hasNoLintViolations()
    }

    @Test
    fun `Given a when-statement containing an entry with braces and an entry without braces then add braces to all entries`() {
        val code =
            """
            val foo =
                when (bar) {
                    BAR1 -> { "bar1" }
                    BAR2 -> "bar2"
                    else -> null
                }
            """.trimIndent()
        val formattedCode =
            """
            val foo =
                when (bar) {
                    BAR1 -> {
                        "bar1"
                    }
                    BAR2 -> {
                        "bar2"
                    }
                    else -> {
                        null
                    }
                }
            """.trimIndent()
        @Suppress("ktlint:standard:max-line-length")
        whenEntryBracingRuleAssertThat(code)
            .addAdditionalRuleProvider {
                // Ensures that the first when entry is also wrapped to a multiline body
                StatementWrappingRule()
            }.hasLintViolations(
                LintViolation(4, 17, "Body of when entry should be surrounded by braces if any when entry body is surrounded by braces or has a multiline body"),
                LintViolation(5, 17, "Body of when entry should be surrounded by braces if any when entry body is surrounded by braces or has a multiline body"),
            ).isFormattedAs(formattedCode)
    }

    @Test
    fun `Given a when-statement containing an entry with braces and an entry without braces which contains one multiline statement then add braces to all entries`() {
        val code =
            """
            val foo =
                when (bar) {
                    BAR1 -> { "bar1" }
                    BAR2 -> "bar2"
                        .plus("bar3")
                        .plus("bar4")
                    BAR_TOO_LONGGGGGGGGGGGGGGGG,
                    -> "bar2"
                        .plus("bar3")
                        .plus("bar4")
                    else -> null
                }
            """.trimIndent()
        val formattedCode =
            """
            val foo =
                when (bar) {
                    BAR1 -> {
                        "bar1"
                    }
                    BAR2 -> {
                        "bar2"
                            .plus("bar3")
                            .plus("bar4")
                    }
                    BAR_TOO_LONGGGGGGGGGGGGGGGG,
                    -> {
                        "bar2"
                            .plus("bar3")
                            .plus("bar4")
                    }
                    else -> {
                        null
                    }
                }
            """.trimIndent()
        @Suppress("ktlint:standard:max-line-length")
        whenEntryBracingRuleAssertThat(code)
            .addAdditionalRuleProvider {
                // Ensures that the first when entry is also wrapped to a multiline body
                StatementWrappingRule()
            }.addAdditionalRuleProvider {
                // Fix indent of the wrapped multiline statement
                IndentationRule()
            }.hasLintViolations(
                LintViolation(4, 17, "Body of when entry should be surrounded by braces if any when entry body is surrounded by braces or has a multiline body"),
                LintViolation(8, 12, "Body of when entry should be surrounded by braces if any when entry body is surrounded by braces or has a multiline body"),
                LintViolation(11, 17, "Body of when entry should be surrounded by braces if any when entry body is surrounded by braces or has a multiline body"),
            ).isFormattedAs(formattedCode)
    }

    @Test
    fun `Given a when-statement containing an entry with braces and an entry without braces which starts with some EOL comments then add braces to all entries`() {
        val code =
            """
            val foo =
                when (bar) {
                    BAR1 -> { "bar1" }
                    BAR2 -> // some comment 1
                        // some comment 2
                        "bar2"
                    else -> null
                }
            """.trimIndent()
        val formattedCode =
            """
            val foo =
                when (bar) {
                    BAR1 -> {
                        "bar1"
                    }
                    BAR2 -> {
                        // some comment 1
                        // some comment 2
                        "bar2"
                    }
                    else -> {
                        null
                    }
                }
            """.trimIndent()
        @Suppress("ktlint:standard:max-line-length")
        whenEntryBracingRuleAssertThat(code)
            .addAdditionalRuleProvider {
                // Ensures that the first when entry is also wrapped to a multiline body
                StatementWrappingRule()
            }.hasLintViolations(
                LintViolation(4, 17, "Body of when entry should be surrounded by braces if any when entry body is surrounded by braces or has a multiline body"),
                LintViolation(7, 17, "Body of when entry should be surrounded by braces if any when entry body is surrounded by braces or has a multiline body"),
            ).isFormattedAs(formattedCode)
    }

    @Test
    fun `Given a when-statement with a multiline body not contained in a block then add braces to all entries`() {
        val code =
            """
            val foo =
                when (bar) {
                    BAR1 -> "bar1"
                    BAR2 ->
                        "bar2"
                    else -> null
                }
            """.trimIndent()
        val formattedCode =
            """
            val foo =
                when (bar) {
                    BAR1 -> {
                        "bar1"
                    }
                    BAR2 -> {
                        "bar2"
                    }
                    else -> {
                        null
                    }
                }
            """.trimIndent()
        @Suppress("ktlint:standard:max-line-length")
        whenEntryBracingRuleAssertThat(code)
            .addAdditionalRuleProvider {
                // Ensures that the first when entry is also wrapped to a multiline body
                StatementWrappingRule()
            }.hasLintViolations(
                LintViolation(3, 17, "Body of when entry should be surrounded by braces if any when entry body is surrounded by braces or has a multiline body"),
                LintViolation(5, 13, "Body of when entry should be surrounded by braces if any when entry body is surrounded by braces or has a multiline body"),
                LintViolation(6, 17, "Body of when entry should be surrounded by braces if any when entry body is surrounded by braces or has a multiline body"),
            ).isFormattedAs(formattedCode)
    }

    @Test
    fun `Given a when-statement with a when entry condition followed by an EOL comment on same line then keep that comment inside the block`() {
        val code =
            """
            val foo =
                when (bar) {
                    BAR1 -> "bar1" // bar 1 comment
                    // comment before BAR2
                    BAR2 ->
                        "bar2" // bar 2 comment
                    else -> null // else comment
                }
            """.trimIndent()
        val formattedCode =
            """
            val foo =
                when (bar) {
                    BAR1 -> {
                        "bar1" // bar 1 comment
                    }
                    // comment before BAR2
                    BAR2 -> {
                        "bar2" // bar 2 comment
                    }
                    else -> {
                        null // else comment
                    }
                }
            """.trimIndent()
        @Suppress("ktlint:standard:max-line-length")
        whenEntryBracingRuleAssertThat(code)
            .addAdditionalRuleProvider {
                // Ensures that the first when entry is also wrapped to a multiline body
                StatementWrappingRule()
            }.hasLintViolations(
                LintViolation(3, 17, "Body of when entry should be surrounded by braces if any when entry body is surrounded by braces or has a multiline body"),
                LintViolation(6, 13, "Body of when entry should be surrounded by braces if any when entry body is surrounded by braces or has a multiline body"),
                LintViolation(7, 17, "Body of when entry should be surrounded by braces if any when entry body is surrounded by braces or has a multiline body"),
            ).isFormattedAs(formattedCode)
    }

    @Test
    fun `Given a when-statement with an entry with braces and more than three entries without braces then add braces to all entries`() {
        // KtlintRuleEngine executes 3 consecutive runs of format whenever an auto correctable violation is found. Ensure that all when
        // entries of the when-statement will be formatted when it has more than 3 when entries that need to be fixed.
        val code =
            """
            val foo =
                when (bar) {
                    BAR1 -> "bar1"
                    BAR2 -> "bar2"
                    BAR3 -> "bar3"
                    BAR4 -> {
                        "bar4"
                    }
                    else -> null
                }
            """.trimIndent()
        val formattedCode =
            """
            val foo =
                when (bar) {
                    BAR1 -> {
                        "bar1"
                    }
                    BAR2 -> {
                        "bar2"
                    }
                    BAR3 -> {
                        "bar3"
                    }
                    BAR4 -> {
                        "bar4"
                    }
                    else -> {
                        null
                    }
                }
            """.trimIndent()
        @Suppress("ktlint:standard:max-line-length")
        whenEntryBracingRuleAssertThat(code)
            .hasLintViolations(
                LintViolation(3, 17, "Body of when entry should be surrounded by braces if any when entry body is surrounded by braces or has a multiline body"),
                LintViolation(4, 17, "Body of when entry should be surrounded by braces if any when entry body is surrounded by braces or has a multiline body"),
                LintViolation(5, 17, "Body of when entry should be surrounded by braces if any when entry body is surrounded by braces or has a multiline body"),
                LintViolation(9, 17, "Body of when entry should be surrounded by braces if any when entry body is surrounded by braces or has a multiline body"),
            ).isFormattedAs(formattedCode)
    }

    @Test
    fun `Given a when-statement containing a when entries with a multiline call expression not contained in a block then add braces to all entries`() {
        val code =
            """
            val foo =
                when (bar) {
                    BAR1 -> listOf(
                        "bar1"
                    )
                    BAR2 -> "bar2"
                    else -> null
                }
            """.trimIndent()
        val formattedCode =
            """
            val foo =
                when (bar) {
                    BAR1 -> {
                        listOf(
                            "bar1"
                        )
                    }
                    BAR2 -> {
                        "bar2"
                    }
                    else -> {
                        null
                    }
                }
            """.trimIndent()
        @Suppress("ktlint:standard:max-line-length")
        whenEntryBracingRuleAssertThat(code)
            .addAdditionalRuleProvider { IndentationRule() }
            .hasLintViolations(
                LintViolation(3, 17, "Body of when entry should be surrounded by braces if any when entry body is surrounded by braces or has a multiline body"),
                LintViolation(6, 17, "Body of when entry should be surrounded by braces if any when entry body is surrounded by braces or has a multiline body"),
                LintViolation(7, 17, "Body of when entry should be surrounded by braces if any when entry body is surrounded by braces or has a multiline body"),
            ).isFormattedAs(formattedCode)
    }

    @Test
    fun `Issue 3597 - Given a when-entry with a raw string literal containing lines starting with a pipe then do not change the string value`() {
        val code =
            """
            val foo =
                when (bar) {
                    BAR1 -> { "bar1" }
                    else -> $MULTILINE_STRING_QUOTE
                        | name | value |
                        |------|-------|
                        $MULTILINE_STRING_QUOTE.trimIndent()
                }
            """.trimIndent()
        val formattedCode =
            """
            val foo =
                when (bar) {
                    BAR1 -> { "bar1" }
                    else -> {
                        $MULTILINE_STRING_QUOTE
                        | name | value |
                        |------|-------|
                        $MULTILINE_STRING_QUOTE.trimIndent()
                    }
                }
            """.trimIndent()
        @Suppress("ktlint:standard:max-line-length")
        whenEntryBracingRuleAssertThat(code)
            .hasLintViolation(4, 17, "Body of when entry should be surrounded by braces if any when entry body is surrounded by braces or has a multiline body")
            .isFormattedAs(formattedCode)
    }

    @Test
    fun `Issue 3597 - Given a when-entry with a condition and a body containing a line starting with an OR operator then keep that operator`() {
        val code =
            """
            val foo =
                when {
                    bar1
                        || bar2 -> bar3
                        || bar4
                    else -> { false }
                }
            """.trimIndent()
        val formattedCode =
            """
            val foo =
                when {
                    bar1
                        || bar2 -> {
                        bar3
                            || bar4
                    }
                    else -> { false }
                }
            """.trimIndent()
        @Suppress("ktlint:standard:max-line-length")
        whenEntryBracingRuleAssertThat(code)
            .addAdditionalRuleProvider { IndentationRule() }
            .hasLintViolation(4, 24, "Body of when entry should be surrounded by braces if any when entry body is surrounded by braces or has a multiline body")
            .isFormattedAs(formattedCode)
    }

    @Test
    fun `Issue 3619 - Given a when entry with a multiline annotated block then do not wrap it in another block`() {
        val code =
            """
            fun foo() {
                when {
                    a -> {
                        bar()
                    }
                    b -> @Suppress("DEPRECATION") {
                        baz()
                    }
                }
            }
            """.trimIndent()
        whenEntryBracingRuleAssertThat(code).hasNoLintViolations()
    }

    @Test
    fun `Issue 3619 - Given a when entry with an annotated block and another entry without braces then only add braces to the other entry`() {
        val code =
            """
            fun foo() {
                when {
                    a -> bar()
                    b -> @Suppress("DEPRECATION") { baz() }
                }
            }
            """.trimIndent()
        val formattedCode =
            """
            fun foo() {
                when {
                    a -> {
                        bar()
                    }
                    b -> @Suppress("DEPRECATION") { baz() }
                }
            }
            """.trimIndent()
        @Suppress("ktlint:standard:max-line-length")
        whenEntryBracingRuleAssertThat(code)
            .hasLintViolation(3, 14, "Body of when entry should be surrounded by braces if any when entry body is surrounded by braces or has a multiline body")
            .isFormattedAs(formattedCode)
    }

    @Test
    fun `Given a when-statement with multiple when entries on the same line then do not move the next when entry into the braces`() {
        val code =
            """
            fun foobar(value: Int) {
                when (value) {
                    1 -> foo(); 2 -> { bar() }
                }
            }
            """.trimIndent()
        val formattedCode =
            """
            fun foobar(value: Int) {
                when (value) {
                    1 -> {
                        foo();
                    }
                    2 -> { bar() }
                }
            }
            """.trimIndent()
        @Suppress("ktlint:standard:max-line-length")
        whenEntryBracingRuleAssertThat(code)
            .hasLintViolation(3, 14, "Body of when entry should be surrounded by braces if any when entry body is surrounded by braces or has a multiline body")
            .isFormattedAs(formattedCode)
    }

    @Test
    fun `Given a when-statement with multiple when entries on the same line then format it as a well formatted when-statement`() {
        val code =
            """
            fun foobar(value: Int) {
                when (value) {
                    1 -> foo(); 2 -> { bar() }
                }
            }
            """.trimIndent()
        val formattedCode =
            """
            fun foobar(value: Int) {
                when (value) {
                    1 -> {
                        foo();
                    }

                    2 -> {
                        bar()
                    }
                }
            }
            """.trimIndent()
        @Suppress("ktlint:standard:max-line-length")
        whenEntryBracingRuleAssertThat(code)
            .addAdditionalRuleProvider { StatementWrappingRule() }
            .addAdditionalRuleProvider { BlankLineBetweenWhenConditions() }
            .addAdditionalRuleProvider { IndentationRule() }
            .withRerunFormatAfterAutocorrect("The rule for blank lines between when-conditions runs before the braces are added")
            .hasLintViolation(3, 14, "Body of when entry should be surrounded by braces if any when entry body is surrounded by braces or has a multiline body")
            .isFormattedAs(formattedCode)
    }

    @Test
    fun `Given a when-statement with a comment between when entries on the same line then keep the comment inside the braces`() {
        val code =
            """
            fun foobar(value: Int) {
                when (value) {
                    1 -> foo(); /* comment */ 2 -> bar();3 -> { baz() }
                }
            }
            """.trimIndent()
        val formattedCode =
            """
            fun foobar(value: Int) {
                when (value) {
                    1 -> {
                        foo(); /* comment */
                    }
                    2 -> {
                        bar();
                    }
                    3 -> { baz() }
                }
            }
            """.trimIndent()
        @Suppress("ktlint:standard:max-line-length")
        whenEntryBracingRuleAssertThat(code)
            .hasLintViolations(
                LintViolation(3, 14, "Body of when entry should be surrounded by braces if any when entry body is surrounded by braces or has a multiline body"),
                LintViolation(3, 40, "Body of when entry should be surrounded by braces if any when entry body is surrounded by braces or has a multiline body"),
            ).isFormattedAs(formattedCode)
    }

    @Test
    fun `Given a when-entry with a semicolon at the end of the line then keep the semicolon inside the braces`() {
        val code =
            """
            fun foobar(value: Int) {
                when (value) {
                    1 -> foo();
                    2 -> { bar() }
                }
            }
            """.trimIndent()
        val formattedCode =
            """
            fun foobar(value: Int) {
                when (value) {
                    1 -> {
                        foo();
                    }
                    2 -> { bar() }
                }
            }
            """.trimIndent()
        @Suppress("ktlint:standard:max-line-length")
        whenEntryBracingRuleAssertThat(code)
            .hasLintViolation(3, 14, "Body of when entry should be surrounded by braces if any when entry body is surrounded by braces or has a multiline body")
            .isFormattedAs(formattedCode)
    }

    @Test
    fun `Given a when-entry having a condition with a lambda parameter then do not remove the body of the lambda`() {
        val code =
            """
            fun foobar(foos: List<Int>): String =
                when {
                    foos.any { foo -> foo > 1 } -> "a"
                    foos.any { it > 2 } -> foos.joinToString { foo -> "b" }
                    else -> { "c" }
                }
            """.trimIndent()
        val formattedCode =
            """
            fun foobar(foos: List<Int>): String =
                when {
                    foos.any { foo -> foo > 1 } -> {
                        "a"
                    }
                    foos.any { it > 2 } -> {
                        foos.joinToString { foo -> "b" }
                    }
                    else -> { "c" }
                }
            """.trimIndent()
        @Suppress("ktlint:standard:max-line-length")
        whenEntryBracingRuleAssertThat(code)
            .hasLintViolations(
                LintViolation(3, 40, "Body of when entry should be surrounded by braces if any when entry body is surrounded by braces or has a multiline body"),
                LintViolation(4, 32, "Body of when entry should be surrounded by braces if any when entry body is surrounded by braces or has a multiline body"),
            ).isFormattedAs(formattedCode)
    }

    @Test
    fun `Given a when-statement with a subject, and when-entries having an arrow in the condition then keep the entire condition`() {
        val code =
            """
            fun foobar(value: Any, bar: Int): String =
                when (value) {
                    when (bar) {
                        1 -> 2
                        else -> 3
                    } -> "a"
                    in listOf(1, 2).filter { foo -> foo > 1 } -> "b"
                    is (Int) -> Int -> "c"
                    else -> { "d" }
                }
            """.trimIndent()
        val formattedCode =
            """
            fun foobar(value: Any, bar: Int): String =
                when (value) {
                    when (bar) {
                        1 -> 2
                        else -> 3
                    } -> {
                        "a"
                    }
                    in listOf(1, 2).filter { foo -> foo > 1 } -> {
                        "b"
                    }
                    is (Int) -> Int -> {
                        "c"
                    }
                    else -> { "d" }
                }
            """.trimIndent()
        @Suppress("ktlint:standard:max-line-length")
        whenEntryBracingRuleAssertThat(code)
            .hasLintViolations(
                LintViolation(6, 14, "Body of when entry should be surrounded by braces if any when entry body is surrounded by braces or has a multiline body"),
                LintViolation(7, 54, "Body of when entry should be surrounded by braces if any when entry body is surrounded by braces or has a multiline body"),
                LintViolation(8, 28, "Body of when entry should be surrounded by braces if any when entry body is surrounded by braces or has a multiline body"),
            ).isFormattedAs(formattedCode)
    }
}
