package io.github.ktlint.core.ruleset.standard.rules

import io.github.ktlint.core.rule.engine.core.api.editorconfig.MAX_LINE_LENGTH_PROPERTY
import io.github.ktlint.core.ruleset.standard.rules.ArgumentListWrappingRule.Companion.IGNORE_WHEN_PARAMETER_COUNT_GREATER_OR_EQUAL_THAN_PROPERTY
import io.github.ktlint.core.test.KtLintAssertThat.Companion.EOL_CHAR
import io.github.ktlint.core.test.KtLintAssertThat.Companion.MAX_LINE_LENGTH_MARKER
import io.github.ktlint.core.test.KtLintAssertThat.Companion.assertThatRuleBuilder
import io.github.ktlint.core.test.LintViolation
import io.github.ktlint.core.test.MULTILINE_STRING_QUOTE
import org.junit.jupiter.api.Test

class ArgumentListJoiningRuleTest {
    private val argumentListJoiningRuleAssertThat =
        assertThatRuleBuilder { ArgumentListJoiningRule() }
            .addAdditionalRuleProvider { MaxLineLengthRule() }
            .assertThat()

    @Test
    fun `Given a multiline argument list with single line arguments that fits then join it`() {
        val code =
            """
            val foo1 =
                foo(
                    a = "a",
                    b = "b",
                )
            val foo2 =
                foo(
                    a = { bar -> "bar" },
                    b = "b",
                )
            val foo3 =
                foo(
                    a = bar(1, 2),
                    b = "b"
                )
            """.trimIndent()
        val formattedCode =
            """
            val foo1 =
                foo(a = "a", b = "b")
            val foo2 =
                foo(a = { bar -> "bar" }, b = "b")
            val foo3 =
                foo(a = bar(1, 2), b = "b")
            """.trimIndent()
        argumentListJoiningRuleAssertThat(code)
            .hasLintViolations(
                LintViolation(2, 8, "Argument list can be written on a single line"),
                LintViolation(7, 8, "Argument list can be written on a single line"),
                LintViolation(12, 8, "Argument list can be written on a single line"),
            ).isFormattedAs(formattedCode)
    }

    @Test
    fun `Given an argument list which is already on a single line then do not report`() {
        val code =
            """
            val foo = foo(a = "a", b = "b")
            """.trimIndent()
        argumentListJoiningRuleAssertThat(code).hasNoLintViolations()
    }

    @Test
    fun `Given an argument that is multiline then do not join`() {
        val code =
            """
            val foo4 =
                foo(
                    a =
                        $MULTILINE_STRING_QUOTE
                        Foo
                        $MULTILINE_STRING_QUOTE.trimIndent(),
                    b = "b",
                )
            val foo5 =
                foo(
                    a = {
                        bar -> "bar"
                    },
                    b = "b",
                )
            """.trimIndent()
        argumentListJoiningRuleAssertThat(code).hasNoLintViolations()
    }

    @Test
    fun `Given an argument list containing a comment then do not join`() {
        val code =
            """
            val foo7 =
                foo(
                    // comment
                    a = "a",
                    b = "b", // comment
                )
            val foo8 =
                foo(
                    a = "a", // comment
                    b = "b",
                )
            val foo9 =
                foo(
                    a = "a",
                    /* comment */
                    b = "b",
                )
            val foo10 =
                foo(
                    a = "a",
                    b = "b", /* comment */
                )
            val foo11 =
                foo(
                    a = bar(/* comment */ 1),
                    b = "b",
                )
            """.trimIndent()
        argumentListJoiningRuleAssertThat(code).hasNoLintViolations()
    }

    @Test
    fun `Given a multiline argument with a nested argument list then joined the nested argument lists`() {
        val code =
            """
            val foo6a =
                foo(
                    a = bar(
                        1,
                        foo2(
                            "foo2"
                        )
                    ),
                    b = "b",
                )
            val foo6b =
                foo(
                    // Should not rewrite foo due to this comment. But do rewrite the inner argument lists below
                    a = bar(
                        1,
                        foo2(
                            "foo2"
                        )
                    ),
                    b = "b",
                )
            """.trimIndent()
        val formattedCode =
            """
            val foo6a =
                foo(a = bar(1, foo2("foo2")), b = "b")
            val foo6b =
                foo(
                    // Should not rewrite foo due to this comment. But do rewrite the inner argument lists below
                    a = bar(1, foo2("foo2")),
                    b = "b",
                )
            """.trimIndent()
        argumentListJoiningRuleAssertThat(code)
            .hasLintViolations(
                LintViolation(2, 8, "Argument list can be written on a single line"),
                LintViolation(3, 16, "Argument list can be written on a single line"),
                LintViolation(5, 17, "Argument list can be written on a single line"),
                LintViolation(14, 16, "Argument list can be written on a single line"),
                LintViolation(16, 17, "Argument list can be written on a single line"),
            ).isFormattedAs(formattedCode)
    }

    @Test
    fun `Given a multiline argument with a nested argument list then only join the inner list while the max line length is not exceeded`() {
        val code =
            """
            // $MAX_LINE_LENGTH_MARKER      $EOL_CHAR
            val foo6 =
                foo(
                    a = bar(
                        1,
                        foo2(
                            "foo2"
                        )
                    ),
                    b = "b",
                )
            """.trimIndent()
        val formattedCode =
            """
            // $MAX_LINE_LENGTH_MARKER      $EOL_CHAR
            val foo6 =
                foo(
                    a = bar(1, foo2("foo2")),
                    b = "b",
                )
            """.trimIndent()
        argumentListJoiningRuleAssertThat(code)
            .setMaxLineLength()
            .hasLintViolations(
                LintViolation(4, 16, "Argument list can be written on a single line"),
                LintViolation(6, 17, "Argument list can be written on a single line"),
            ).isFormattedAs(formattedCode)
    }

    @Test
    fun `Given a trailing lambda then join the argument list and keep the lambda`() {
        val code =
            """
            fun test() {
                foo(
                    a = "a",
                    b = "b",
                ) {
                    baz()
                }
            }
            """.trimIndent()
        val formattedCode =
            """
            fun test() {
                foo(a = "a", b = "b") {
                    baz()
                }
            }
            """.trimIndent()
        argumentListJoiningRuleAssertThat(code)
            .hasLintViolation(2, 8, "Argument list can be written on a single line")
            .isFormattedAs(formattedCode)
    }

    @Test
    fun `Given an argument list with a trailing comma after last argument, and the joined call without the trailing comma exceeds the maximum line length then do not join`() {
        val code =
            """
            // $MAX_LINE_LENGTH_MARKER   $EOL_CHAR
            val foo1 =
                foo(
                    a = "aaaa",
                    b = "bbbb",
                )
            val foo2 =
                foo(
                    a = "aaaa",
                    b = "bbb",
                )
            """.trimIndent()
        val formattedCode =
            """
            // $MAX_LINE_LENGTH_MARKER   $EOL_CHAR
            val foo1 =
                foo(
                    a = "aaaa",
                    b = "bbbb",
                )
            val foo2 =
                foo(a = "aaaa", b = "bbb")
            """.trimIndent()
        argumentListJoiningRuleAssertThat(code)
            .setMaxLineLength()
            .hasLintViolation(8, 8, "Argument list can be written on a single line")
            .isFormattedAs(formattedCode)
    }

    @Test
    fun `Given a call in a method chain followed by another call which does not fit then join and wrap before the next chain operator`() {
        val code =
            """
            // $MAX_LINE_LENGTH_MARKER           $EOL_CHAR
            fun foo() {
                assertThat(foundFiles)
                    .containsExactly(
                        file1,
                        file2,
                    ).doesNotContain(file3)
                assertThat(foundFiles)
                    .containsExactly(
                        file1,
                        file2,
                    )?.doesNotContain(file3)
            }
            """.trimIndent()
        val formattedCode =
            """
            // $MAX_LINE_LENGTH_MARKER           $EOL_CHAR
            fun foo() {
                assertThat(foundFiles)
                    .containsExactly(file1, file2)
                    .doesNotContain(file3)
                assertThat(foundFiles)
                    .containsExactly(file1, file2)
                    ?.doesNotContain(file3)
            }
            """.trimIndent()
        argumentListJoiningRuleAssertThat(code)
            .setMaxLineLength()
            .hasLintViolations(
                LintViolation(4, 25, "Argument list can be written on a single line"),
                LintViolation(9, 25, "Argument list can be written on a single line"),
            ).isFormattedAs(formattedCode)
    }

    @Test
    fun `Given a call in a method chain followed by a not-null assertion then keep the not-null assertion with the call`() {
        val code =
            """
            // $MAX_LINE_LENGTH_MARKER             $EOL_CHAR
            fun foo() {
                assertThat(foundFiles)
                    .containsExactly(
                        file1,
                        file2,
                    )!!.doesNotContain(file3)
                assertThat(foundFiles)
                    .containsExactly(
                        file1,
                        file99,
                    )!!.doesNotContain(file3)
            }
            """.trimIndent()
        val formattedCode =
            """
            // $MAX_LINE_LENGTH_MARKER             $EOL_CHAR
            fun foo() {
                assertThat(foundFiles)
                    .containsExactly(file1, file2)!!
                    .doesNotContain(file3)
                assertThat(foundFiles)
                    .containsExactly(
                        file1,
                        file99,
                    )!!.doesNotContain(file3)
            }
            """.trimIndent()
        argumentListJoiningRuleAssertThat(code)
            .setMaxLineLength()
            .hasLintViolation(4, 25, "Argument list can be written on a single line")
            .isFormattedAs(formattedCode)
    }

    @Test
    fun `Given a call in a method chain and everything fits on a single line then only join`() {
        val code =
            """
            fun foo() {
                assertThat(foundFiles)
                    .containsExactly(
                        file1,
                        file2,
                    ).doesNotContain(javaFile)
            }
            """.trimIndent()
        val formattedCode =
            """
            fun foo() {
                assertThat(foundFiles)
                    .containsExactly(file1, file2).doesNotContain(javaFile)
            }
            """.trimIndent()
        argumentListJoiningRuleAssertThat(code)
            .hasLintViolation(3, 25, "Argument list can be written on a single line")
            .isFormattedAs(formattedCode)
    }

    @Test
    fun `Given a call at the start of a method chain followed by another call which does not fit then join and wrap with an extra indent`() {
        val code =
            """
            // $MAX_LINE_LENGTH_MARKER    $EOL_CHAR
            fun foo() {
                bar(
                    file11,
                    file22,
                    file33,
                ).doesNotContain(file44)
                bar(
                    file11,
                    file22,
                    file333,
                ).doesNotContain(file44)
            }
            """.trimIndent()
        val formattedCode =
            """
            // $MAX_LINE_LENGTH_MARKER    $EOL_CHAR
            fun foo() {
                bar(file11, file22, file33)
                    .doesNotContain(file44)
                bar(
                    file11,
                    file22,
                    file333,
                ).doesNotContain(file44)
            }
            """.trimIndent()
        argumentListJoiningRuleAssertThat(code)
            .setMaxLineLength()
            .hasLintViolation(3, 8, "Argument list can be written on a single line")
            .isFormattedAs(formattedCode)
    }

    @Test
    fun `Given a named argument with a single line value on a separate line and the argument list can be joined then join all`() {
        val code =
            """
            val foo =
                foo(
                    a =
                        "a",
                    b = "b",
                )
            """.trimIndent()
        val formattedCode =
            """
            val foo =
                foo(a = "a", b = "b")
            """.trimIndent()
        argumentListJoiningRuleAssertThat(code)
            .hasLintViolations(
                LintViolation(2, 8, "Argument list can be written on a single line"),
                LintViolation(3, 12, "Value of named argument can be written on the same line as the argument name"),
            ).isFormattedAs(formattedCode)
    }

    @Test
    fun `Given a named argument with a single line value on a separate line and the argument list can not be joined then join name and value`() {
        val code =
            """
            val foo =
                foo(
                    // Some comment blocking the call expression to be merged to a single line
                    a =
                        "a",
                )
            """.trimIndent()
        val formattedCode =
            """
            val foo =
                foo(
                    // Some comment blocking the call expression to be merged to a single line
                    a = "a",
                )
            """.trimIndent()
        argumentListJoiningRuleAssertThat(code)
            .hasLintViolation(4, 12, "Value of named argument can be written on the same line as the argument name")
            .isFormattedAs(formattedCode)
    }

    @Test
    fun `Given a named argument with a single line value on a separate line and joining exceeds the max line length then do not join`() {
        val code =
            """
            // $MAX_LINE_LENGTH_MARKER        $EOL_CHAR
            val foo1 =
                foo1(
                    aaaaaaaaaaaaaaaaaaa =
                        "bb",
                    aaaaaaaaaaaaaaaaaaaa =
                        "bb",
                )
            val foo2 =
                foo2(
                    aaaaaaaaaaaa =
                        setOf("bb"),
                    aaaaaaaaaaaaa =
                        setOf("bb"),
                )
            """.trimIndent()
        val formattedCode =
            """
            // $MAX_LINE_LENGTH_MARKER        $EOL_CHAR
            val foo1 =
                foo1(
                    aaaaaaaaaaaaaaaaaaa = "bb",
                    aaaaaaaaaaaaaaaaaaaa =
                        "bb",
                )
            val foo2 =
                foo2(
                    aaaaaaaaaaaa = setOf("bb"),
                    aaaaaaaaaaaaa =
                        setOf("bb"),
                )
            """.trimIndent()
        argumentListJoiningRuleAssertThat(code)
            .setMaxLineLength()
            .hasLintViolations(
                LintViolation(4, 30, "Value of named argument can be written on the same line as the argument name"),
                LintViolation(11, 23, "Value of named argument can be written on the same line as the argument name"),
            ).isFormattedAs(formattedCode)
    }

    @Test
    fun `Given a call expression with too many arguments then do not join even when it would fit the max line length`() {
        val code =
            """
            val foo1 =
                setOf(
                    1,
                    2,
                    3,
                )
            val foo2 =
                setOf(
                    1,
                    2,
                    3,
                    4,
                )
            """.trimIndent()
        val formattedCode =
            """
            val foo1 =
                setOf(1, 2, 3)
            val foo2 =
                setOf(
                    1,
                    2,
                    3,
                    4,
                )
            """.trimIndent()
        argumentListJoiningRuleAssertThat(code)
            .addAdditionalRuleProvider { ArgumentListWrappingRule() }
            // With ktlint_official code style the next property has value "unset" by default
            .withEditorConfigOverride(IGNORE_WHEN_PARAMETER_COUNT_GREATER_OR_EQUAL_THAN_PROPERTY to "4")
            .hasLintViolation(2, 10, "Argument list can be written on a single line")
            .isFormattedAs(formattedCode)
    }

    @Test
    fun `Given that max-line-length is 'off' then do not join`() {
        val code =
            """
            val foo1 =
                setOf(
                    1,
                    2,
                    3,
                )
            """.trimIndent()
        argumentListJoiningRuleAssertThat(code)
            .withEditorConfigOverride(MAX_LINE_LENGTH_PROPERTY to "off")
            .hasNoLintViolations()
    }

    @Test
    fun `Given a super type call entry with a multiline argument list then join`() {
        val code =
            """
            public class Foo : Bar(
                "foo",
                bar =
                    "Bar",
            )
            """.trimIndent()
        val formattedCode =
            """
            public class Foo : Bar("foo", bar = "Bar")
            """.trimIndent()
        argumentListJoiningRuleAssertThat(code)
            .hasLintViolations(
                LintViolation(1, 23, "Argument list can be written on a single line"),
                LintViolation(3, 10, "Value of named argument can be written on the same line as the argument name"),
            ).isFormattedAs(formattedCode)
    }

    @Test
    fun `Given a class with a constructor delegation call with a multiline argument list then join`() {
        val code =
            """
            class Foo {
                public constructor() : this(
                    "foo",
                    bar =
                        "bar"
                )
            }
            """.trimIndent()
        val formattedCode =
            """
            class Foo {
                public constructor() : this("foo", bar = "bar")
            }
            """.trimIndent()
        argumentListJoiningRuleAssertThat(code)
            .hasLintViolations(
                LintViolation(2, 32, "Argument list can be written on a single line"),
                LintViolation(4, 14, "Value of named argument can be written on the same line as the argument name"),
            ).isFormattedAs(formattedCode)
    }

    @Test
    fun `Given an annotation entry with a multiline argument list then join`() {
        val code =
            """
            @Target(
                AnnotationTarget.CLASS,
                AnnotationTarget.FUNCTION,
            )
            annotation class Foo
            """.trimIndent()
        val formattedCode =
            """
            @Target(AnnotationTarget.CLASS, AnnotationTarget.FUNCTION)
            annotation class Foo
            """.trimIndent()
        argumentListJoiningRuleAssertThat(code)
            .hasLintViolation(1, 8, "Argument list can be written on a single line")
            .isFormattedAs(formattedCode)
    }
}
