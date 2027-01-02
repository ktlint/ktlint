package io.github.ktlint.core.ruleset.standard.rules

import io.github.ktlint.core.test.KtLintAssertThat.Companion.EOL_CHAR
import io.github.ktlint.core.test.KtLintAssertThat.Companion.MAX_LINE_LENGTH_MARKER
import io.github.ktlint.core.test.KtLintAssertThat.Companion.assertThatRuleBuilder
import io.github.ktlint.core.test.LintViolation
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class IfElseWrappingRuleTest {
    private val ifElseWrappingRuleAssertThat =
        assertThatRuleBuilder { IfElseWrappingRule() }
            // Keep formatted code readable
            .addAdditionalRuleProvider { IndentationRule() }
            .addAdditionalRuleProvider { MaxLineLengthRule() }
            .assertThat()

    @Nested
    inner class `Given a single line if statement with a maximum line length` {
        @Test
        fun `Given a then-branch not having braces, and the condition fits then wrap both branches`() {
            val code =
                """
                // $MAX_LINE_LENGTH_MARKER    $EOL_CHAR
                fun foo(barrr: Int) {
                    if (barrr > 0 && barrr < 2) positive(barrr) else other(barrr)
                }
                """.trimIndent()
            val formattedCode =
                """
                // $MAX_LINE_LENGTH_MARKER    $EOL_CHAR
                fun foo(barrr: Int) {
                    if (barrr > 0 && barrr < 2)
                        positive(barrr)
                    else
                        other(barrr)
                }
                """.trimIndent()
            ifElseWrappingRuleAssertThat(code)
                .setMaxLineLength()
                .hasLintViolations(
                    LintViolation(3, 33, "Expected a newline"),
                    LintViolation(3, 49, "Expected a newline"),
                    LintViolation(3, 54, "Expected a newline"),
                ).hasLintViolationForAdditionalRule(3, 32, "Exceeded max line length (31)", canBeAutoCorrected = false)
                .isFormattedAs(formattedCode)
        }

        @Test
        fun `Given a then-branch having braces, but the LBRACE of the then-branch does not fit the line then both the condition and the branches have to be wrapped`() {
            val code =
                """
                // $MAX_LINE_LENGTH_MARKER     $EOL_CHAR
                fun foo(barrr: Int) {
                    if (barrr > 0 && barrr < 2) { positive(barrr) } else { other(a) }
                }
                """.trimIndent()
            val formattedCode =
                """
                // $MAX_LINE_LENGTH_MARKER     $EOL_CHAR
                fun foo(barrr: Int) {
                    if (barrr > 0 &&
                        barrr < 2
                    ) {
                        positive(barrr)
                    } else {
                        other(a)
                    }
                }
                """.trimIndent()
            @Suppress("ktlint")
            ifElseWrappingRuleAssertThat(code)
                .setMaxLineLength()
                .addAdditionalRuleProvider { BinaryExpressionWrappingRule() }
                .addAdditionalRuleProvider { WrappingRule() }
                .withRerunFormatAfterAutocorrect(
                    """
                    In the first format round the condition and branches are wrapped. But the RPAR of the condition will only be wrapped
                    in the second format round.
                    """.trimIndent(),
                ).hasLintViolations(
                    LintViolation(3, 34, "Expected a newline"),
                    LintViolation(3, 59, "Expected a newline"),
                ).isFormattedAs(formattedCode)
        }

        @Test
        fun `Keep the braces when wrapping blocks`() {
            val code =
                """
                // $MAX_LINE_LENGTH_MARKER                                             $EOL_CHAR
                fun foo(barrr: Int) {
                    if (barrr > 0 && barrr < 2) { positive(barrr) } else { other(barrr) }
                }
                """.trimIndent()
            val formattedCode =
                """
                // $MAX_LINE_LENGTH_MARKER                                             $EOL_CHAR
                fun foo(barrr: Int) {
                    if (barrr > 0 && barrr < 2) {
                        positive(barrr)
                    } else {
                        other(barrr)
                    }
                }
                """.trimIndent()
            @Suppress("ktlint")
            ifElseWrappingRuleAssertThat(code)
                .setMaxLineLength()
                .addAdditionalRuleProvider { StatementWrappingRule() }
                .hasLintViolations(
                    LintViolation(3, 34, "Expected a newline"),
                    LintViolation(3, 59, "Expected a newline"),
                ).hasLintViolationsForAdditionalRules(
                    LintViolation(3,35, "Missing newline after '{'"),
                    LintViolation(3, 51, "Missing newline before '}'", canBeAutoCorrected=true),
                    LintViolation(3, 60, "Missing newline after '{'", canBeAutoCorrected=true),
                    LintViolation(3, 73, "Missing newline before '}'", canBeAutoCorrected=true),
                    LintViolation(3, 73, "Exceeded max line length (72)", canBeAutoCorrected=false),
                ).isFormattedAs(formattedCode)
        }

        @Test
        fun `Ignore trailing code when the if expression fits exactly`() {
            val code =
                """
                // $MAX_LINE_LENGTH_MARKER              $EOL_CHAR
                fun example(a: Int) {
                    print(if (a > 0) first() else other()) // comment
                }
                """.trimIndent()
            ifElseWrappingRuleAssertThat(code)
                .setMaxLineLength()
                .hasLintViolationForAdditionalRule(3, 42, "Exceeded max line length (41)", false)
                .hasNoLintViolationsExceptInAdditionalRules()
        }

        @Test
        fun `Do not wrap a suppressed statement or one with a condition that is too long`() {
            val code =
                """
                // $MAX_LINE_LENGTH_MARKER             $EOL_CHAR
                @Suppress("ktlint:standard:max-line-length")
                fun example(a: Int) {
                    if (a > 0) printPositive(a) else printOther(a)
                }
                fun other(a: Int) {
                    if (someReallyLongConditionThatDoesNotFit(a)) first() else other()
                }
                """.trimIndent()
            ifElseWrappingRuleAssertThat(code)
                .setMaxLineLength()
                .hasLintViolationForAdditionalRule(7, 41, "Exceeded max line length (40)", false)
                .hasNoLintViolationsExceptInAdditionalRules()
        }
    }

    @Test
    fun `Given a single line if statement without else then do not report a violation`() {
        val code =
            """
            fun foobar() {
                if (true) foo()
            }
            """.trimIndent()
        ifElseWrappingRuleAssertThat(code).hasNoLintViolations()
    }

    @Test
    fun `Given a single line if statement with a single else then do not report a violation`() {
        val code =
            """
            fun foobar() {
                if (true) foo() else bar()
            }
            """.trimIndent()
        ifElseWrappingRuleAssertThat(code).hasNoLintViolations()
    }

    @Test
    fun `Given a single line if inside a multiline if block then do not wrap the inner branches`() {
        val code =
            """
            fun foobar() {
                if (ready) {
                    if (enabled) foo() else bar()
                }
            }
            """.trimIndent()
        ifElseWrappingRuleAssertThat(code).hasNoLintViolations()
    }

    @Test
    fun `Given an if with THEN, which not wrapped in a block, on the same line as the multiline CONDITION`() {
        val code =
            """
            fun foobar() {
                if (true ||
                    false
                ) foo()
            }
            """.trimIndent()
        val formattedCode =
            """
            fun foobar() {
                if (true ||
                    false
                )
                    foo()
            }
            """.trimIndent()
        ifElseWrappingRuleAssertThat(code)
            .hasLintViolation(4, 7, "Expected a newline")
            .isFormattedAs(formattedCode)
    }

    @Test
    fun `Given a multiline if which is properly formatted, then do not report a violation`() {
        val code =
            """
            fun foobar() {
                if (true) {
                    foo()
                } else if (false) {
                    bar()
                } else {
                    foo()
                    bar()
                }
            }
            """.trimIndent()
        ifElseWrappingRuleAssertThat(code).hasNoLintViolations()
    }

    @Test
    fun `Given a multiline if which is properly formatted but contains a branch without code leaf then do not report a violation`() {
        val code =
            """
            fun foobar() {
                if (true) {
                    // some-comment
                } else if (false) {
                    // some-comment
                } else {
                    // some-comment
                }
            }
            """.trimIndent()
        ifElseWrappingRuleAssertThat(code).hasNoLintViolations()
    }

    @Test
    fun `Given a multiline if which is properly formatted but contains a branch starting with EOL-comment then do not report a violation`() {
        val code =
            """
            fun foobar() {
                if (true) { // some-comment
                    foo()
                } else if (false) { // some-comment
                    bar()
                } else { // some-comment
                    foo()
                    bar()
                }
            }
            """.trimIndent()
        ifElseWrappingRuleAssertThat(code).hasNoLintViolations()
    }

    @Test
    fun `Given a multiline if with an annotated block in the else branch then do not report a violation`() {
        val code =
            """
            fun foobar() {
                if (true) {
                    foo()
                } else @Suppress("DEPRECATION") {
                    bar()
                }
            }
            """.trimIndent()
        ifElseWrappingRuleAssertThat(code).hasNoLintViolations()
    }

    @Nested
    inner class `Given a single line nested if-statement where the inner if is not wrapped in a block` {
        @Test
        fun `Given it is nested in a THEN`() {
            val code =
                """
                fun foobar() {
                    if (true) if (false) foo() else bar()
                }
                """.trimIndent()
            val formattedCode =
                """
                fun foobar() {
                    if (true)
                        if (false)
                            foo()
                        else
                            bar()
                }
                """.trimIndent()
            ifElseWrappingRuleAssertThat(code)
                .hasLintViolations(
                    LintViolation(2, 15, "Expected a newline"),
                    LintViolation(2, 26, "Expected a newline"),
                    LintViolation(2, 32, "Expected a newline"),
                    LintViolation(2, 37, "Expected a newline"),
                ).isFormattedAs(formattedCode)
        }

        @Test
        fun `Given it is nested in the ELSE`() {
            val code =
                """
                fun foobar() {
                    if (true) bar() else if (false) foo() else bar()
                }
                """.trimIndent()
            val formattedCode =
                """
                fun foobar() {
                    if (true)
                        bar()
                    else if (false)
                        foo()
                    else
                        bar()
                }
                """.trimIndent()
            ifElseWrappingRuleAssertThat(code)
                .hasLintViolations(
                    LintViolation(2, 15, "Expected a newline"),
                    LintViolation(2, 21, "Expected a newline"),
                    LintViolation(2, 37, "Expected a newline"),
                    LintViolation(2, 43, "Expected a newline"),
                    LintViolation(2, 48, "Expected a newline"),
                ).isFormattedAs(formattedCode)
        }
    }

    @Nested
    inner class `Given a single line if-statement with a branch wrapped in a block` {
        @Test
        fun `Given the THEN branch is wrapped`() {
            val code =
                """
                fun foobar() {
                    if (true) { if (false) foo() else bar() }
                }
                """.trimIndent()
            @Suppress("ktlint:standard:max-line-length")
            ifElseWrappingRuleAssertThat(code)
                .hasLintViolationWithoutAutoCorrect(2, 15, "A single line if-statement should be kept simple. The 'THEN' may not be wrapped in a block.")
                .doesNotChangeOriginalCode()
        }

        @Test
        fun `Given the ELSE branch is wrapped`() {
            val code =
                """
                fun foobar() {
                    if (true) bar() else { if (false) foo() else bar() }
                }
                """.trimIndent()
            @Suppress("ktlint:standard:max-line-length")
            ifElseWrappingRuleAssertThat(code)
                .hasLintViolationWithoutAutoCorrect(2, 26, "A single line if-statement should be kept simple. The 'ELSE' may not be wrapped in a block.")
                .doesNotChangeOriginalCode()
        }
    }

    @Test
    fun `Given an if-else with empty branches`() {
        val code =
            """
            val foo = if (true) {
            } else {
            }
            """.trimIndent()
        ifElseWrappingRuleAssertThat(code).hasNoLintViolations()
    }

    @Test
    fun `Given an if-else statement inside a string template which is correctly indented then do not report a violation`() {
        val code =
            $$"""
            fun foo() {
                logger.log(
                    "<-- ${if (true)
                        ""
                    else
                        ' ' +
                            "bar"}",
                )
            }
            """.trimIndent()
        ifElseWrappingRuleAssertThat(code).hasNoLintViolations()
    }

    @Nested
    inner class `Given a comment between IF CONDITION and THEN` {
        @Test
        fun `Given EOL comment on same line as CONDITION`() {
            val code =
                """
                fun foo() {
                    if (true) // some comment
                        bar()
                }
                """.trimIndent()
            ifElseWrappingRuleAssertThat(code)
                .hasLintViolationWithoutAutoCorrect(2, 15, "No comment expected at this location")
                .doesNotChangeOriginalCode()
        }

        @Test
        fun `Given EOL comment on line below CONDITION`() {
            val code =
                """
                fun foo() {
                    if (true)
                        // some comment
                        bar()
                }
                """.trimIndent()
            ifElseWrappingRuleAssertThat(code)
                .hasLintViolationWithoutAutoCorrect(3, 9, "No comment expected at this location")
                .doesNotChangeOriginalCode()
        }

        @Test
        fun `Given block comment on same line as CONDITION`() {
            val code =
                """
                fun foo() {
                    if (true) /* some comment */
                        bar()
                }
                """.trimIndent()
            ifElseWrappingRuleAssertThat(code)
                .hasLintViolationWithoutAutoCorrect(2, 15, "No comment expected at this location")
                .doesNotChangeOriginalCode()
        }

        @Test
        fun `Given block comment on line below CONDITION`() {
            val code =
                """
                fun foo() {
                    if (true)
                        /* some comment */
                        bar()
                }
                """.trimIndent()
            ifElseWrappingRuleAssertThat(code)
                .hasLintViolationWithoutAutoCorrect(3, 9, "No comment expected at this location")
                .doesNotChangeOriginalCode()
        }

        @Test
        fun `Given KDOC on same line as CONDITION`() {
            val code =
                """
                fun foo() {
                    if (true) /** some comment */
                        bar()
                }
                """.trimIndent()
            ifElseWrappingRuleAssertThat(code)
                .hasLintViolationWithoutAutoCorrect(2, 15, "No comment expected at this location")
                .doesNotChangeOriginalCode()
        }

        @Test
        fun `Given KDOC on line below CONDITION`() {
            val code =
                """
                fun foo() {
                    if (true)
                        /** some comment */
                        bar()
                }
                """.trimIndent()
            ifElseWrappingRuleAssertThat(code)
                .hasLintViolationWithoutAutoCorrect(3, 9, "No comment expected at this location")
                .doesNotChangeOriginalCode()
        }
    }

    @Nested
    inner class `Given a comment between THEN and ELSE` {
        @Test
        fun `Given EOL comment on same line as THEN`() {
            val code =
                """
                fun foobar() {
                    if (true)
                        foo() // some comment
                    else {
                        bar()
                    }
                }
                """.trimIndent()
            ifElseWrappingRuleAssertThat(code)
                .hasLintViolationWithoutAutoCorrect(3, 15, "No comment expected at this location")
                .doesNotChangeOriginalCode()
        }

        @Test
        fun `Given EOL comment on line below THEN`() {
            val code =
                """
                fun foobar() {
                    if (true)
                        foo()
                    // some comment
                    else {
                        bar()
                    }
                }
                """.trimIndent()
            ifElseWrappingRuleAssertThat(code)
                .hasLintViolationWithoutAutoCorrect(4, 5, "No comment expected at this location")
                .doesNotChangeOriginalCode()
        }

        @Test
        fun `Given block comment on same line as THEN`() {
            val code =
                """
                fun foobar() {
                    if (true)
                        foo() /* some comment */
                    else {
                        bar()
                    }
                }
                """.trimIndent()
            ifElseWrappingRuleAssertThat(code)
                .hasLintViolationWithoutAutoCorrect(3, 15, "No comment expected at this location")
                .doesNotChangeOriginalCode()
        }

        @Test
        fun `Given block comment on line below THEN`() {
            val code =
                """
                fun foobar() {
                    if (true)
                        foo()
                    /* some comment */
                    else {
                        bar()
                    }
                }
                """.trimIndent()
            ifElseWrappingRuleAssertThat(code)
                .hasLintViolationWithoutAutoCorrect(4, 5, "No comment expected at this location")
                .doesNotChangeOriginalCode()
        }

        @Test
        fun `Given KDOC on same line as THEN`() {
            val code =
                """
                fun foobar() {
                    if (true)
                        foo() /** some comment */
                    else {
                        bar()
                    }
                }
                """.trimIndent()
            ifElseWrappingRuleAssertThat(code)
                .hasLintViolationWithoutAutoCorrect(3, 15, "No comment expected at this location")
                .doesNotChangeOriginalCode()
        }

        @Test
        fun `Given KDOC on line below THEN`() {
            val code =
                """
                fun foobar() {
                    if (true)
                        foo()
                    /** some comment */
                    else {
                        bar()
                    }
                }
                """.trimIndent()
            ifElseWrappingRuleAssertThat(code)
                .hasLintViolationWithoutAutoCorrect(4, 5, "No comment expected at this location")
                .doesNotChangeOriginalCode()
        }
    }

    @Nested
    inner class `Given a comment between ELSE KEYWORD and ELSE block` {
        @Test
        fun `Given EOL comment on same line as THEN`() {
            val code =
                """
                fun foobar() {
                    if (true)
                        foo()
                    else // some comment
                        bar()
                }
                """.trimIndent()
            ifElseWrappingRuleAssertThat(code)
                .hasLintViolationWithoutAutoCorrect(4, 10, "No comment expected at this location")
                .doesNotChangeOriginalCode()
        }

        @Test
        fun `Given EOL comment on line below THEN`() {
            val code =
                """
                fun foobar() {
                    if (true)
                        foo()
                    else
                        // some comment
                        bar()
                }
                """.trimIndent()
            ifElseWrappingRuleAssertThat(code)
                .hasLintViolationWithoutAutoCorrect(5, 9, "No comment expected at this location")
                .doesNotChangeOriginalCode()
        }

        @Test
        fun `Given block comment on same line as THEN`() {
            val code =
                """
                fun foobar() {
                    if (true)
                        foo()
                    else /* some comment */
                        bar()
                }
                """.trimIndent()
            ifElseWrappingRuleAssertThat(code)
                .hasLintViolationWithoutAutoCorrect(4, 10, "No comment expected at this location")
                .doesNotChangeOriginalCode()
        }

        @Test
        fun `Given block comment on line below THEN`() {
            val code =
                """
                fun foobar() {
                    if (true)
                        foo()
                    else
                        /* some comment */
                        bar()
                }
                """.trimIndent()
            ifElseWrappingRuleAssertThat(code)
                .hasLintViolationWithoutAutoCorrect(5, 9, "No comment expected at this location")
                .doesNotChangeOriginalCode()
        }

        @Test
        fun `Given KDOC on same line as THEN`() {
            val code =
                """
                fun foobar() {
                    if (true)
                        foo()
                    else /** some comment */
                        bar()
                }
                """.trimIndent()
            ifElseWrappingRuleAssertThat(code)
                .hasLintViolationWithoutAutoCorrect(4, 10, "No comment expected at this location")
                .doesNotChangeOriginalCode()
        }

        @Test
        fun `Given KDOC on line below THEN`() {
            val code =
                """
                fun foobar() {
                    if (true)
                        foo()
                    else
                        /** some comment */
                        bar()
                }
                """.trimIndent()
            ifElseWrappingRuleAssertThat(code)
                .hasLintViolationWithoutAutoCorrect(5, 9, "No comment expected at this location")
                .doesNotChangeOriginalCode()
        }
    }

    @Test
    fun `Issue 3619 - Given a single line if-else with an annotated block in the else branch then report a violation`() {
        val code =
            """
            val foo = if (true) 1 else @Suppress("DEPRECATION") { 2 }
            """.trimIndent()
        @Suppress("ktlint:standard:max-line-length")
        ifElseWrappingRuleAssertThat(code)
            .hasLintViolationWithoutAutoCorrect(1, 28, "A single line if-statement should be kept simple. The 'ELSE' may not be wrapped in a block.")
            .doesNotChangeOriginalCode()
    }

    @Test
    fun `Issue 3619 - Given a multiline if with the statement of an annotated else block on the same line then wrap the statement`() {
        val code =
            """
            fun foobar() {
                if (true) {
                    foo()
                } else @Suppress("DEPRECATION") { bar() }
            }
            """.trimIndent()
        val formattedCode =
            """
            fun foobar() {
                if (true) {
                    foo()
                } else @Suppress("DEPRECATION") {
                    bar()
                }
            }
            """.trimIndent()
        ifElseWrappingRuleAssertThat(code)
            .addAdditionalRuleProvider { StatementWrappingRule() }
            .hasLintViolation(4, 38, "Expected a newline")
            .isFormattedAs(formattedCode)
    }

    @Test
    fun `Given a multiline if-statement with an empty then-branch then do not throw an exception`() {
        val code =
            """
            fun foo() {
                if (bar
                );
            }
            """.trimIndent()
        ifElseWrappingRuleAssertThat(code).hasNoLintViolations()
    }
}
