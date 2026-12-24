package io.github.ktlint.core.ruleset.standard.rules

import io.github.ktlint.core.test.KtLintAssertThat.Companion.assertThatRule
import io.github.ktlint.core.test.LintViolation
import io.github.ktlint.core.test.MULTILINE_STRING_QUOTE
import org.junit.jupiter.api.Test

class SpacingAroundUnaryOperatorRuleTest {
    private val spacingAroundUnaryOperatorRuleAssertThat = assertThatRule { SpacingAroundUnaryOperatorRule() }

    @Test
    fun `Given the '++' operator`() {
        val code =
            """
            fun foo1(i: Int) = i++
            fun foo2(i: Int) = i ++
            fun foo3(i: Int) = ++i
            fun foo4(i: Int) = ++ i
            fun foo5(i: Int) = ++
                i
            """.trimIndent()
        val formattedCode =
            """
            fun foo1(i: Int) = i++
            fun foo2(i: Int) = i++
            fun foo3(i: Int) = ++i
            fun foo4(i: Int) = ++i
            fun foo5(i: Int) = ++i
            """.trimIndent()
        spacingAroundUnaryOperatorRuleAssertThat(code)
            .hasLintViolations(
                LintViolation(2, 21, "Unexpected spacing in i ++"),
                LintViolation(4, 22, "Unexpected spacing in ++ i"),
                LintViolation(5, 22, "Unexpected spacing in ++\\n    i"),
            ).isFormattedAs(formattedCode)
    }

    @Test
    fun `Given the '--' operator`() {
        val code =
            """
            fun foo1(i: Int) = i--
            fun foo2(i: Int) = i --
            fun foo3(i: Int) = --i
            fun foo4(i: Int) = -- i
            fun foo5(i: Int) = --
                i
            """.trimIndent()
        val formattedCode =
            """
            fun foo1(i: Int) = i--
            fun foo2(i: Int) = i--
            fun foo3(i: Int) = --i
            fun foo4(i: Int) = --i
            fun foo5(i: Int) = --i
            """.trimIndent()
        spacingAroundUnaryOperatorRuleAssertThat(code)
            .hasLintViolations(
                LintViolation(2, 21, "Unexpected spacing in i --"),
                LintViolation(4, 22, "Unexpected spacing in -- i"),
                LintViolation(5, 22, "Unexpected spacing in --\\n    i"),
            ).isFormattedAs(formattedCode)
    }

    @Test
    fun `Given the '-' operator`() {
        val code =
            """
            val foo1 = -1
            val foo2 = - 1
            val foo3 = -
                1
            val foo4 = -1 in -100..-1
            val foo5 = - 1 in -100..-1
            val foo6 = -1 in - 100..-1
            val foo7 = -1 in -100..- 1
            val foo8 = -
                1 in -100..-1
            val foo9 = -1 in -
                100..-1
            val foo10 = -1 in -100..-
                1
            """.trimIndent()
        val formattedCode =
            """
            val foo1 = -1
            val foo2 = -1
            val foo3 = -1
            val foo4 = -1 in -100..-1
            val foo5 = -1 in -100..-1
            val foo6 = -1 in -100..-1
            val foo7 = -1 in -100..-1
            val foo8 = -1 in -100..-1
            val foo9 = -1 in -100..-1
            val foo10 = -1 in -100..-1
            """.trimIndent()
        spacingAroundUnaryOperatorRuleAssertThat(code)
            .hasLintViolations(
                LintViolation(2, 13, "Unexpected spacing in - 1"),
                LintViolation(3, 13, "Unexpected spacing in -\\n    1"),
                LintViolation(6, 13, "Unexpected spacing in - 1"),
                LintViolation(7, 19, "Unexpected spacing in - 100"),
                LintViolation(8, 25, "Unexpected spacing in - 1"),
                LintViolation(9, 13, "Unexpected spacing in -\\n    1"),
                LintViolation(11, 19, "Unexpected spacing in -\\n    100"),
                LintViolation(13, 26, "Unexpected spacing in -\\n    1"),
            ).isFormattedAs(formattedCode)
    }

    @Test
    fun `Issue 3603 - Given a prefix operator followed by a space and an operator starting with the same character then do not remove the space`() {
        val code =
            """
            val foo1 = - -1
            val foo2 = + +1
            val foo3 = ! !bar
            val foo4 = - --bar
            val foo5 = + ++bar
            val foo6 = -
                -1
            """.trimIndent()
        spacingAroundUnaryOperatorRuleAssertThat(code).hasNoLintViolations()
    }

    @Test
    fun `Issue 3603 - Given a prefix operator followed by a space and an operator starting with other character then do remove the space`() {
        val code =
            """
            val foo1 = - +1
            val foo2 = + -1
            """.trimIndent()
        val formattedCode =
            """
            val foo1 = -+1
            val foo2 = +-1
            """.trimIndent()
        @Suppress("ktlint")
        spacingAroundUnaryOperatorRuleAssertThat(code)
            .hasLintViolations(
                LintViolation(1, 13, "Unexpected spacing in - +1"),
                LintViolation(2, 13, "Unexpected spacing in + -1")
            ).isFormattedAs(formattedCode)
    }

    @Test
    fun `Given the '!' operator`() {
        val code =
            """
            fun foo1(i: Int) = !i
            fun foo2(i: Int) = ! i
            fun foo3(i: Int) = !
                i
            """.trimIndent()
        val formattedCode =
            """
            fun foo1(i: Int) = !i
            fun foo2(i: Int) = !i
            fun foo3(i: Int) = !i
            """.trimIndent()
        spacingAroundUnaryOperatorRuleAssertThat(code)
            .hasLintViolations(LintViolation(2, 21, "Unexpected spacing in ! i"), LintViolation(3, 21, "Unexpected spacing in !\\n    i"))
            .isFormattedAs(formattedCode)
    }

    @Test
    fun `Given the '!!' operator`() {
        val code =
            """
            val foo1 = "foo"!!.length
            val foo2 = "foo" !!.length
            val foo3 = "foo"!! .length
            val foo4 = "foo"!!
                .length
            """.trimIndent()
        val formattedCode =
            """
            val foo1 = "foo"!!.length
            val foo2 = "foo"!!.length
            val foo3 = "foo"!! .length
            val foo4 = "foo"!!
                .length
            """.trimIndent()
        spacingAroundUnaryOperatorRuleAssertThat(code)
            .hasLintViolations(
                LintViolation(2, 17, "Unexpected spacing in \"foo\" !!"),
                // Space between the unary operator (!!) and the . is cleared by 'dot-spacing' rule
            ).isFormattedAs(formattedCode)
    }

    @Test
    fun `Given some calculation using multiple unary operators`() {
        val code =
            """
            fun foo1(i: Int) = - (-- i) + 1 + 1
            fun foo2(i: Int) = - (++ i) + 1 + 1
            fun foo3(i: Int) = + 1 - 1 + (- 1)
            fun foo4(): Int {
                var f = 0
                if (- 1 < - f && + f > - 10) {
                    f += -1 + 2 + - 3 - 4 + (- 4)
                }
                return f
            }
            """.trimIndent()
        val formattedCode =
            """
            fun foo1(i: Int) = -(--i) + 1 + 1
            fun foo2(i: Int) = -(++i) + 1 + 1
            fun foo3(i: Int) = +1 - 1 + (-1)
            fun foo4(): Int {
                var f = 0
                if (-1 < -f && +f > -10) {
                    f += -1 + 2 + -3 - 4 + (-4)
                }
                return f
            }
            """.trimIndent()
        spacingAroundUnaryOperatorRuleAssertThat(code)
            .hasLintViolations(
                LintViolation(1, 21, "Unexpected spacing in - (-- i)"),
                LintViolation(1, 25, "Unexpected spacing in -- i"),
                LintViolation(2, 21, "Unexpected spacing in - (++ i)"),
                LintViolation(2, 25, "Unexpected spacing in ++ i"),
                LintViolation(3, 21, "Unexpected spacing in + 1"),
                LintViolation(3, 32, "Unexpected spacing in - 1"),
                LintViolation(6, 10, "Unexpected spacing in - 1"),
                LintViolation(6, 16, "Unexpected spacing in - f"),
                LintViolation(6, 23, "Unexpected spacing in + f"),
                LintViolation(6, 29, "Unexpected spacing in - 10"),
                LintViolation(7, 24, "Unexpected spacing in - 3"),
                LintViolation(7, 35, "Unexpected spacing in - 4"),
            ).isFormattedAs(formattedCode)
    }

    @Test
    fun `Given some comment before or after the unary '-' operator`() {
        val code =
            """
            val foo1 = - /* comment */ (1 + 1)
            val foo2 = /* comment */- 1
            val foo3 = - 1/* comment */ + 1
            """.trimIndent()
        val formattedCode =
            """
            val foo1 = - /* comment */ (1 + 1)
            val foo2 = /* comment */-1
            val foo3 = -1/* comment */ + 1
            """.trimIndent()
        spacingAroundUnaryOperatorRuleAssertThat(code)
            .hasLintViolations(LintViolation(2, 26, "Unexpected spacing in - 1"), LintViolation(3, 13, "Unexpected spacing in - 1"))
            .isFormattedAs(formattedCode)
    }

    @Test
    fun `Given a prefix operator followed by a newline and a multiline raw string literal then do not remove the newline`() {
        val code =
            """
            val foo1 =
                build {
                    +
                        $MULTILINE_STRING_QUOTE
                        bar
                        $MULTILINE_STRING_QUOTE.trimIndent()
                    +
                        $MULTILINE_STRING_QUOTE
                        bar
                        $MULTILINE_STRING_QUOTE
                }
            """.trimIndent()
        spacingAroundUnaryOperatorRuleAssertThat(code).hasNoLintViolations()
    }

    @Test
    fun `Given a prefix operator followed by a space and a multiline raw string literal then remove the space`() {
        val code =
            """
            val foo1 =
                build {
                    + $MULTILINE_STRING_QUOTE
                    bar
                    $MULTILINE_STRING_QUOTE.trimIndent()
                }
            """.trimIndent()
        val formattedCode =
            """
            val foo1 =
                build {
                    +$MULTILINE_STRING_QUOTE
                    bar
                    $MULTILINE_STRING_QUOTE.trimIndent()
                }
            """.trimIndent()

        @Suppress("ktlint:standard:max-line-length")
        spacingAroundUnaryOperatorRuleAssertThat(code)
            .hasLintViolation(
                3,
                10,
                "Unexpected spacing in + $MULTILINE_STRING_QUOTE\\n        bar\\n        $MULTILINE_STRING_QUOTE.trimIndent()",
            ).isFormattedAs(formattedCode)
    }

    @Test
    fun `Given a prefix operator followed by a newline and a single line string literal then remove the newline`() {
        val code =
            """
            val foo1 =
                build {
                    +
                        ${MULTILINE_STRING_QUOTE}bar$MULTILINE_STRING_QUOTE
                    +
                        "bar"
                }
            """.trimIndent()
        val formattedCode =
            """
            val foo1 =
                build {
                    +${MULTILINE_STRING_QUOTE}bar$MULTILINE_STRING_QUOTE
                    +"bar"
                }
            """.trimIndent()
        spacingAroundUnaryOperatorRuleAssertThat(code)
            .hasLintViolations(
                LintViolation(3, 10, """Unexpected spacing in +\n            ${MULTILINE_STRING_QUOTE}bar$MULTILINE_STRING_QUOTE"""),
                LintViolation(5, 10, """Unexpected spacing in +\n            "bar""""),
            ).isFormattedAs(formattedCode)
    }

    @Test
    fun `Issue 3557 - Given a prefix operator directly followed by a multiline raw string literal, and the string-template-indent rule enabled`() {
        val code =
            """
            fun foo() {
                +$MULTILINE_STRING_QUOTE
                bar
                $MULTILINE_STRING_QUOTE.trimIndent()
            }
            """.trimIndent()
        val formattedCode =
            """
            fun foo() {
                +
                    $MULTILINE_STRING_QUOTE
                    bar
                    $MULTILINE_STRING_QUOTE.trimIndent()
            }
            """.trimIndent()
        spacingAroundUnaryOperatorRuleAssertThat(code)
            .addAdditionalRuleProvider { StringTemplateIndentRule() }
            .hasNoLintViolationsExceptInAdditionalRules()
            .isFormattedAs(formattedCode)
    }

    @Test
    fun `Issue 3557 - Given a prefix operator followed by a newline and a multiline raw string literal, and the string-template-indent rule enabled then neither rule changes the code`() {
        val code =
            """
            fun foo() {
                +
                    $MULTILINE_STRING_QUOTE
                    bar
                    $MULTILINE_STRING_QUOTE.trimIndent()
            }
            """.trimIndent()
        spacingAroundUnaryOperatorRuleAssertThat(code)
            .addAdditionalRuleProvider { StringTemplateIndentRule() }
            .hasNoLintViolations()
    }
}
