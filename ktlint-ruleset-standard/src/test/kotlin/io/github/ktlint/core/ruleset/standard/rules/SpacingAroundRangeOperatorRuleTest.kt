package io.github.ktlint.core.ruleset.standard.rules

import io.github.ktlint.core.test.KtLintAssertThat.Companion.assertThatRule
import io.github.ktlint.core.test.LintViolation
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class SpacingAroundRangeOperatorRuleTest {
    private val spacingAroundRangeOperatorRuleAssertThat = assertThatRule { SpacingAroundRangeOperatorRule() }

    @Test
    fun `Given a range`() {
        val code =
            """
            val foo1 = (1..12 step 2).last
            val foo2 = (1.. 12 step 2).last
            val foo3 = (1 .. 12 step 2).last
            val foo4 = (1 ..12 step 2).last
            fun foo() {
                for (i in 1..4) print(i)
            }
            """.trimIndent()
        val formattedCode =
            """
            val foo1 = (1..12 step 2).last
            val foo2 = (1..12 step 2).last
            val foo3 = (1..12 step 2).last
            val foo4 = (1..12 step 2).last
            fun foo() {
                for (i in 1..4) print(i)
            }
            """.trimIndent()
        spacingAroundRangeOperatorRuleAssertThat(code)
            .hasLintViolations(
                LintViolation(2, 16, "Unexpected spacing after '..'"),
                LintViolation(3, 15, "Unexpected spacing around '..'"),
                LintViolation(4, 14, "Unexpected spacing before '..'"),
            ).isFormattedAs(formattedCode)
    }

    @Test
    fun `Given a range in a for loop`() {
        val code =
            """
            fun foo() {
                for (i in 1..4) print(i)
                for (i in 1.. 4) print(i)
                for (i in 1 .. 4) print(i)
                for (i in 1 ..4) print(i)
            }
            """.trimIndent()
        val formattedCode =
            """
            fun foo() {
                for (i in 1..4) print(i)
                for (i in 1..4) print(i)
                for (i in 1..4) print(i)
                for (i in 1..4) print(i)
            }
            """.trimIndent()
        spacingAroundRangeOperatorRuleAssertThat(code)
            .hasLintViolations(
                LintViolation(3, 18, "Unexpected spacing after '..'"),
                LintViolation(4, 17, "Unexpected spacing around '..'"),
                LintViolation(5, 16, "Unexpected spacing before '..'"),
            ).isFormattedAs(formattedCode)
    }

    @Test
    fun `Given a rangeUntil operator`() {
        val code =
            """
            @OptIn(ExperimentalStdlibApi::class)
            fun foo(int: Int): String =
                when (int) {
                    in 10..<20 -> "A"
                    in 20..< 30 -> "B"
                    in 30 ..< 40 -> "C"
                    in 40 ..<50 -> "D"
                    else -> "unknown"
                }
            """.trimIndent()
        val formattedCode =
            """
            @OptIn(ExperimentalStdlibApi::class)
            fun foo(int: Int): String =
                when (int) {
                    in 10..<20 -> "A"
                    in 20..<30 -> "B"
                    in 30..<40 -> "C"
                    in 40..<50 -> "D"
                    else -> "unknown"
                }
            """.trimIndent()
        spacingAroundRangeOperatorRuleAssertThat(code)
            .hasLintViolations(
                LintViolation(5, 17, "Unexpected spacing after '..<'"),
                LintViolation(6, 15, "Unexpected spacing around '..<'"),
                LintViolation(7, 14, "Unexpected spacing before '..<'"),
            ).isFormattedAs(formattedCode)
    }

    @Test
    fun `Given a range operator preceded by an EOL comment then do not join the range operator with the comment`() {
        val code =
            """
            val foo = (1 // some comment
                ..12)
            """.trimIndent()
        spacingAroundRangeOperatorRuleAssertThat(code)
            .hasLintViolationWithoutAutoCorrect(1, 29, "Unexpected EOL-comment before '..'")
            .doesNotChangeOriginalCode()
    }

    @Test
    fun `Given a range operator preceded by an EOL comment and followed by a space then only remove the space after the range operator`() {
        val code =
            """
            val foo = (1 // some comment
                .. 12)
            """.trimIndent()
        val formattedCode =
            """
            val foo = (1 // some comment
                ..12)
            """.trimIndent()
        spacingAroundRangeOperatorRuleAssertThat(code)
            .hasLintViolations(
                LintViolation(1, 29, "Unexpected EOL-comment before '..'", canBeAutoCorrected = false),
                LintViolation(2, 7, "Unexpected spacing after '..'"),
            ).isFormattedAs(formattedCode)
    }

    @Nested
    inner class `Given a range operator followed by a decimal without integer part` {
        @Test
        fun `Given a range operator followed by a decimal without integer part then do not change the spacing around the range operator`() {
            val code =
                """
                val foo1 = 0.0 .. .5
                val foo2 = 0f .. .5f
                val foo3 = 0.0.. .5
                """.trimIndent()
            spacingAroundRangeOperatorRuleAssertThat(code).hasNoLintViolations()
        }

        @Test
        fun `Given a range until operator followed by a decimal without integer part then remove the spacing around the range operator`() {
            val code =
                """
                val foo = 0.0 ..< .5
                """.trimIndent()
            val formattedCode =
                """
                val foo = 0.0..<.5
                """.trimIndent()
            spacingAroundRangeOperatorRuleAssertThat(code)
                .hasLintViolation(1, 15, "Unexpected spacing around '..<'")
                .isFormattedAs(formattedCode)
        }

        @Test
        fun `Given a range operator followed by a decimal without integer part and with multiple spaces then the spacing is left to the no-multi-spaces rule`() {
            val code =
                """
                val foo = 0.0  ..  .5
                """.trimIndent()
            val formattedCode =
                """
                val foo = 0.0 .. .5
                """.trimIndent()
            @Suppress("ktlint")
            spacingAroundRangeOperatorRuleAssertThat(code)
                .hasLintViolations(
                    LintViolation(1, 14, "Unexpected spacing before '..', replace with ' '"),
                    LintViolation(1, 18, "Unexpected spacing after '..', replace with ' '"),
                ).isFormattedAs(formattedCode)
        }

        @Test
        fun `Given a range operator preceded by an EOL-comment, and followed by a decimal without integer part then report the comment without autocorrect`() {
            val code =
                """
                val foo = (0.0 // some comment
                    .. .5)
                """.trimIndent()
            @Suppress("ktlint")
            spacingAroundRangeOperatorRuleAssertThat(code)
                .hasLintViolationWithoutAutoCorrect(1, 16, "Unexpected EOL-comment before '..'")
                .doesNotChangeOriginalCode()
        }

        @Test
        fun `Given a range operator followed by an EOL-comment, followed by a decimal without integer part then report the comment without autocorrect`() {
            val code =
                """
                val foo = 0.0 .. // some comment
                     .5
                """.trimIndent()
            @Suppress("ktlint")
            spacingAroundRangeOperatorRuleAssertThat(code)
                .hasLintViolationWithoutAutoCorrect(1, 18, "Unexpected EOL-comment after '..'")
                .doesNotChangeOriginalCode()
        }
    }

    @Test
    fun `Given a range operator preceded by a decimal without integer part then remove the spacing around the range operator`() {
        val code =
            """
            val foo = .1 .. 0.5
            """.trimIndent()
        val formattedCode =
            """
            val foo = .1..0.5
            """.trimIndent()
        spacingAroundRangeOperatorRuleAssertThat(code)
            .hasLintViolation(1, 14, "Unexpected spacing around '..'")
            .isFormattedAs(formattedCode)
    }
}
