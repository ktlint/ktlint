package io.github.ktlint.core.ruleset.standard.rules

import io.github.ktlint.core.test.KtLintAssertThat.Companion.EOL_CHAR
import io.github.ktlint.core.test.KtLintAssertThat.Companion.MAX_LINE_LENGTH_MARKER
import io.github.ktlint.core.test.KtLintAssertThat.Companion.assertThatRule
import io.github.ktlint.core.test.LintViolation
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource

class ElvisChainWrappingRuleTest {
    private val elvisChainWrappingRuleAssertThat = assertThatRule { ElvisChainWrappingRule() }

    @Test
    fun `Given a single elvis operator on a single line then do not reformat`() {
        val code =
            """
            val foo = bar ?: baz
            """.trimIndent()
        elvisChainWrappingRuleAssertThat(code).hasNoLintViolations()
    }

    @Test
    fun `Given a single wrapped elvis operator then do not reformat`() {
        val code =
            """
            val foo =
                bar
                    ?: baz
            """.trimIndent()
        elvisChainWrappingRuleAssertThat(code).hasNoLintViolations()
    }

    @Test
    fun `Given a chain in which each elvis operator is wrapped then do not reformat`() {
        val code =
            """
            val foo =
                bar1
                    ?: bar2
                    ?: baz
            """.trimIndent()
        elvisChainWrappingRuleAssertThat(code).hasNoLintViolations()
    }

    @Test
    fun `Given a chain of elvis operators on a single line then wrap each elvis operator`() {
        val code =
            """
            val foo =
                bar1 ?: bar2 ?: baz
            """.trimIndent()
        val formattedCode =
            """
            val foo =
                bar1
                    ?: bar2
                    ?: baz
            """.trimIndent()
        elvisChainWrappingRuleAssertThat(code)
            .hasLintViolations(
                LintViolation(2, 10, "Newline expected before '?:' in a chain of elvis operators"),
                LintViolation(2, 18, "Newline expected before '?:' in a chain of elvis operators"),
            ).isFormattedAs(formattedCode)
    }

    @Test
    fun `Given a chain in which only the last elvis operator is wrapped then wrap the other elvis operator as well`() {
        val code =
            """
            val foo =
                bar1 ?: bar2
                    ?: baz
            """.trimIndent()
        val formattedCode =
            """
            val foo =
                bar1
                    ?: bar2
                    ?: baz
            """.trimIndent()
        elvisChainWrappingRuleAssertThat(code)
            .hasLintViolation(2, 10, "Newline expected before '?:' in a chain of elvis operators")
            .isFormattedAs(formattedCode)
    }

    @Test
    fun `Given a chain in which only the first elvis operator is wrapped then wrap the other elvis operators as well`() {
        val code =
            """
            val foo =
                bar1
                    ?: bar2 ?: bar3 ?: baz
            """.trimIndent()
        val formattedCode =
            """
            val foo =
                bar1
                    ?: bar2
                    ?: bar3
                    ?: baz
            """.trimIndent()
        elvisChainWrappingRuleAssertThat(code)
            .hasLintViolations(
                LintViolation(3, 17, "Newline expected before '?:' in a chain of elvis operators"),
                LintViolation(3, 25, "Newline expected before '?:' in a chain of elvis operators"),
            ).isFormattedAs(formattedCode)
    }

    @Test
    fun `Given unwrapped elvis operators that are on different lines because of a multiline operand then do not reformat`() {
        val code =
            """
            val foo =
                bar {
                    "bar1"
                } ?: bar {
                    "bar2"
                } ?: baz
            """.trimIndent()
        elvisChainWrappingRuleAssertThat(code).hasNoLintViolations()
    }

    @Test
    fun `Given separate expressions on one line each having a single elvis operator then do not reformat`() {
        val code =
            """
            val foo1 = (bar1 ?: baz1) + (bar2 ?: baz2)
            val foo2 = bar1 ?: bar(bar2 ?: baz)
            val foo3 = bar1 ?: baz1 == bar2 ?: baz2
            val foo4 = bar1 ?: (bar2 ?: baz)
            """.trimIndent()
        elvisChainWrappingRuleAssertThat(code).hasNoLintViolations()
    }

    @Test
    fun `Given a single line expression containing a sub expression with too many elvis operators then reformat`() {
        val code =
            """
            val foo = a + (c ?: d ?: e)
            """.trimIndent()
        val formattedCode =
            """
            val foo =
                a + (
                    c
                        ?: d
                        ?: e
                )
            """.trimIndent()
        elvisChainWrappingRuleAssertThat(code)
            .addAdditionalRuleProvider { IndentationRule() }
            .addAdditionalRuleProvider { MultilineExpressionWrappingRule() }
            .addAdditionalRuleProvider { WrappingRule() }
            .withRerunFormatAfterAutocorrect(
                """
                In first format round the elvis chain is wrapped, and the WrappingRule wraps the expression between the parenthesis. In the
                second format round the multiline expression is wrapped after the '=', and the indentation is fixed.
                """.trimIndent(),
            ).isFormattedAs(formattedCode)
    }

    @Test
    fun `Given a chain of elvis operators inside a string template then do not reformat`() {
        val code =
            """
            val foo = "${'$'}{bar1 ?: bar2 ?: baz}"
            """.trimIndent()
        elvisChainWrappingRuleAssertThat(code).hasNoLintViolations()
    }

    @Test
    fun `Given a chain of elvis operators containing block comments then keep the comments and wrap each elvis operator`() {
        val code =
            """
            val foo =
                bar1 /* 1 */ ?: bar2 ?: /* 2 */ baz // 3
            """.trimIndent()
        val formattedCode =
            """
            val foo =
                bar1 /* 1 */
                    ?: bar2
                    ?: /* 2 */ baz // 3
            """.trimIndent()
        elvisChainWrappingRuleAssertThat(code)
            .hasLintViolations(
                LintViolation(2, 18, "Newline expected before '?:' in a chain of elvis operators"),
                LintViolation(2, 26, "Newline expected before '?:' in a chain of elvis operators"),
            ).isFormattedAs(formattedCode)
    }

    @Test
    fun `Given a chain in which a wrapped elvis operator is preceded by a block comment on the same line then do not reformat`() {
        val code =
            """
            val foo =
                bar1
                    ?: bar2
                    /* comment */ ?: baz
            """.trimIndent()
        elvisChainWrappingRuleAssertThat(code).hasNoLintViolations()
    }

    @ParameterizedTest(name = "Expression: {0}")
    @ValueSource(strings = ["return", "return@foo", "throw"])
    fun `Given a chain of elvis operators containing a return or throw then wrap each elvis operator`(expression: String) {
        val code =
            """
            val foo =
                bar1 ?: $expression bar2 ?: baz
            """.trimIndent()
        val formattedCode =
            """
            val foo =
                bar1
                    ?: $expression bar2
                        ?: baz
            """.trimIndent()
        elvisChainWrappingRuleAssertThat(code)
            .addAdditionalRuleProvider { IndentationRule() }
            .hasLintViolations(
                LintViolation(2, 10, "Newline expected before '?:' in a chain of elvis operators"),
                LintViolation(2, 19 + expression.length, "Newline expected before '?:' in a chain of elvis operators"),
            ).isFormattedAs(formattedCode)
    }

    @Test
    fun `Given a chain in which only the elvis operator before a return is wrapped then wrap the other elvis operator as well`() {
        val code =
            """
            val foo =
                bar1
                    ?: return bar2 ?: baz
            """.trimIndent()
        val formattedCode =
            """
            val foo =
                bar1
                    ?: return bar2
                        ?: baz
            """.trimIndent()
        elvisChainWrappingRuleAssertThat(code)
            .hasLintViolation(3, 24, "Newline expected before '?:' in a chain of elvis operators")
            .isFormattedAs(formattedCode)
    }

    @Test
    fun `Given a chain of elvis operators on the same line as the assignment then wrap the chain after the assignment as well`() {
        val code =
            """
            val foo = bar1 ?: bar2 ?: baz
            """.trimIndent()
        val formattedCode =
            """
            val foo =
                bar1
                    ?: bar2
                    ?: baz
            """.trimIndent()
        elvisChainWrappingRuleAssertThat(code)
            .addAdditionalRuleProvider { IndentationRule() }
            .addAdditionalRuleProvider { MultilineExpressionWrappingRule() }
            .withRerunFormatAfterAutocorrect("The multiline expression is wrapped after the '=' once the elvis chain is wrapped")
            .isFormattedAs(formattedCode)
    }

    @Test
    fun `Given a chain of elvis operators exceeding the max line length then wrap each elvis operator and not only the last one`() {
        val code =
            """
            // $MAX_LINE_LENGTH_MARKER $EOL_CHAR
            val foo =
                bar1 ?: bar2 ?: bazzzzzzzzzzz
            """.trimIndent()
        val formattedCode =
            """
            // $MAX_LINE_LENGTH_MARKER $EOL_CHAR
            val foo =
                bar1
                    ?: bar2
                    ?: bazzzzzzzzzzz
            """.trimIndent()
        elvisChainWrappingRuleAssertThat(code)
            .setMaxLineLength()
            .addAdditionalRuleProvider { BinaryExpressionWrappingRule() }
            .isFormattedAs(formattedCode)
    }

    @Test
    fun `Given a chain of elvis operators in an argument, lambda and return then wrap each elvis operator`() {
        val code =
            """
            fun foo(): String {
                bar(bar1 ?: bar2 ?: baz)
                bar { bar1 ?: bar2 ?: baz }
                return bar1 ?: bar2 ?: baz
            }
            """.trimIndent()
        val formattedCode =
            """
            fun foo(): String {
                bar(
                    bar1
                        ?: bar2
                        ?: baz
                )
                bar {
                    bar1
                        ?: bar2
                        ?: baz
                }
                return bar1
                    ?: bar2
                    ?: baz
            }
            """.trimIndent()
        elvisChainWrappingRuleAssertThat(code)
            .addAdditionalRuleProvider { ArgumentListWrappingRule() }
            .addAdditionalRuleProvider { FunctionLiteralRule() }
            .addAdditionalRuleProvider { IndentationRule() }
            .addAdditionalRuleProvider { WrappingRule() }
            .withRerunFormatAfterAutocorrect("The argument and lambda are wrapped once the elvis chain is wrapped")
            .isFormattedAs(formattedCode)
    }
}
