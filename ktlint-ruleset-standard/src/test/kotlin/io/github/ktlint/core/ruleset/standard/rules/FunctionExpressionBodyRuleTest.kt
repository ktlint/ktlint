package io.github.ktlint.core.ruleset.standard.rules

import io.github.ktlint.core.test.KtLintAssertThat.Companion.assertThatRule
import io.github.ktlint.core.test.LintViolation
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource

class FunctionExpressionBodyRuleTest {
    private val functionExpressionBodyRule = assertThatRule { FunctionExpressionBodyRule() }

    @Test
    fun `Given a function body without any statement`() {
        val code =
            """
            fun foo() {
            }
            """.trimIndent()
        functionExpressionBodyRule(code).hasNoLintViolations()
    }

    @Test
    fun `Given a function body with a comment but without any statement`() {
        val code =
            """
            fun foo() {
                // some comment
            }
            """.trimIndent()
        functionExpressionBodyRule(code).hasNoLintViolations()
    }

    @Test
    fun `Given a single line function body with a return statement`() {
        val code =
            """
            fun foo() { return "foo" }
            """.trimIndent()
        val formattedCode =
            """
            fun foo() = "foo"
            """.trimIndent()
        functionExpressionBodyRule(code)
            .hasLintViolation(1, 11, "Function body should be replaced with body expression")
            .isFormattedAs(formattedCode)
    }

    @Test
    fun `Given a function body with a return statement`() {
        val code =
            """
            fun foo() {
                return "foo"
            }
            """.trimIndent()
        val formattedCode =
            """
            fun foo() = "foo"
            """.trimIndent()
        functionExpressionBodyRule(code)
            .addAdditionalRuleProvider { FunctionSignatureRule() }
            .withRerunFormatAfterAutocorrect(
                "The FunctionSignatureRule triggers on the EQ sign, which is already processed when the " +
                    "FunctionExpressionBodyRule is triggered on the BLOCK element.",
            ).hasLintViolation(1, 11, "Function body should be replaced with body expression")
            .isFormattedAs(formattedCode)
    }

    @Test
    fun `Given a function with a return type and a body with a return statement`() {
        val code =
            """
            fun foo(): String {
                return "foo"
            }
            """.trimIndent()
        val formattedCode =
            """
            fun foo(): String = "foo"
            """.trimIndent()
        functionExpressionBodyRule(code)
            .addAdditionalRuleProvider { FunctionSignatureRule() }
            .withRerunFormatAfterAutocorrect(
                "The FunctionSignatureRule triggers on the EQ sign, which is already processed when the " +
                    "FunctionExpressionBodyRule is triggered on the BLOCK element.",
            ).hasLintViolation(1, 19, "Function body should be replaced with body expression")
            .isFormattedAs(formattedCode)
    }

    @Test
    fun `Given a function body with a multiline expression as return statement`() {
        val code =
            """
            fun foo(bar: Boolean) {
                return if (bar) {
                    "bar"
                } else {
                    "foo"
                }
            }
            """.trimIndent()
        val formattedCode =
            """
            fun foo(bar: Boolean) =
                if (bar) {
                    "bar"
                } else {
                    "foo"
                }
            """.trimIndent()
        functionExpressionBodyRule(code)
            .hasLintViolation(1, 23, "Function body should be replaced with body expression")
            .isFormattedAs(formattedCode)
    }

    @ParameterizedTest(name = "Body: {0}")
    @ValueSource(
        strings = [
            """
            fun foo() {
                // some comment
                return "foo"
            }
            """,
            """
            fun foo() {
                return "foo" // some comment
            }
            """,
            """
            fun foo() {
                return /* some comment */ "foo"
            }
            """,
            """
            fun foo() {
                return@foo /* some comment */ "foo"
            }
            """,
            """
            fun foo() {
                return "foo"
                // some comment
            }
            """,
            """
            fun foo() {
                val bar = bar()
                return "foo"
            }
            """,
        ],
    )
    fun `Given a function body with a return statement and a comment or other code leaf`(code: String) {
        functionExpressionBodyRule(code.trimIndent()).hasNoLintViolations()
    }

    @Test
    fun `Given a recursive function without return type then add Unit as return type`() {
        val code =
            """
            fun foo() { return foo() }
            """.trimIndent()
        val formattedCode =
            """
            fun foo(): Unit = foo()
            """.trimIndent()
        functionExpressionBodyRule(code)
            .hasLintViolation(1, 11, "Function body should be replaced with body expression")
            .isFormattedAs(formattedCode)
    }

    @Test
    fun `Given functions with a labeled return statement then keep the return value and remove the label`() {
        val code =
            """
            fun foo1(): String {
                return@foo1 "foo"
            }
            fun foo2(bar: Boolean): String {
                return@foo2 if (bar) {
                    "bar"
                } else {
                    "foo"
                }
            }
            fun foo3(): () -> String {
                return@foo3 { "foo" }
            }
            fun `foo 4`(): String {
                return@`foo 4` "foo"
            }
            """.trimIndent()
        val formattedCode =
            """
            fun foo1(): String =
                "foo"
            fun foo2(bar: Boolean): String =
                if (bar) {
                    "bar"
                } else {
                    "foo"
                }
            fun foo3(): () -> String =
                { "foo" }
            fun `foo 4`(): String =
                "foo"
            """.trimIndent()
        functionExpressionBodyRule(code)
            .hasLintViolations(
                LintViolation(1, 20, "Function body should be replaced with body expression"),
                LintViolation(4, 32, "Function body should be replaced with body expression"),
                LintViolation(11, 26, "Function body should be replaced with body expression"),
                LintViolation(14, 23, "Function body should be replaced with body expression"),
            ).isFormattedAs(formattedCode)
    }

    @ParameterizedTest(name = "Function: {0}")
    @ValueSource(
        strings = [
            "fun(bar: Int): Int { return@foo bar }",
            "fun(bar: Int): Int { return@map bar }",
            "label@ fun(bar: Int): Int { return@label bar }",
        ],
    )
    fun `Given an anonymous function with a labeled return statement then do not convert as the label can refer to an outer function`(
        function: String,
    ) {
        val code =
            """
            fun foo(bars: List<Int>): Int {
                bars.map($function)
                return 0
            }
            """.trimIndent()
        functionExpressionBodyRule(code).hasNoLintViolations()
    }

    @Test
    fun `Given a function body with a return statement without a value then do not convert`() {
        val code =
            """
            fun foo1() { return }
            fun foo2() { return@foo }
            """.trimIndent()
        functionExpressionBodyRule(code).hasNoLintViolations()
    }

    @Test
    fun `Given a function body with throws expression as only statement then convert to body expression and add Unit return type`() {
        val code =
            """
            fun foo() {
                throw IllegalArgumentException("some message")
            }
            """.trimIndent()
        val formattedCode =
            """
            fun foo(): Unit = throw IllegalArgumentException("some message")
            """.trimIndent()
        functionExpressionBodyRule(code)
            .hasLintViolation(1, 11, "Function body should be replaced with body expression")
            .isFormattedAs(formattedCode)
    }

    @Test
    fun `Given a function with return type and body with throws expression as only statement then convert to body expression and keep original return type`() {
        val code =
            """
            fun foo(): Foo {
                throw IllegalArgumentException("some message")
            }
            """.trimIndent()
        val formattedCode =
            """
            fun foo(): Foo = throw IllegalArgumentException("some message")
            """.trimIndent()
        functionExpressionBodyRule(code)
            .hasLintViolation(1, 16, "Function body should be replaced with body expression")
            .isFormattedAs(formattedCode)
    }

    @Test
    fun `Issue 3613 - Given an extension function without return type and body with throws expression as only statement then convert to body expression and add Unit return type`() {
        val code =
            """
            fun Foo.foo() {
                throw IllegalArgumentException("some message")
            }
            """.trimIndent()
        val formattedCode =
            """
            fun Foo.foo(): Unit = throw IllegalArgumentException("some message")
            """.trimIndent()
        functionExpressionBodyRule(code)
            .hasLintViolation(1, 15, "Function body should be replaced with body expression")
            .isFormattedAs(formattedCode)
    }

    @Test
    fun `Issue 3613 - Given an extension function with return type and body with throws expression as only statement then convert to body expression and keep original return type`() {
        val code =
            """
            fun Foo.foo(): Bar {
                throw IllegalArgumentException("some message")
            }
            """.trimIndent()
        val formattedCode =
            """
            fun Foo.foo(): Bar = throw IllegalArgumentException("some message")
            """.trimIndent()
        functionExpressionBodyRule(code)
            .hasLintViolation(1, 20, "Function body should be replaced with body expression")
            .isFormattedAs(formattedCode)
    }

    @Test
    fun `Issue 3613 - Given a function with a type constraint and body with throws expression as only statement then add Unit return type before the type constraint`() {
        val code =
            """
            fun <T> foo(bar: T) where T : Foo {
                throw IllegalArgumentException("some message")
            }
            """.trimIndent()
        val formattedCode =
            """
            fun <T> foo(bar: T): Unit where T : Foo = throw IllegalArgumentException("some message")
            """.trimIndent()
        functionExpressionBodyRule(code)
            .hasLintViolation(1, 35, "Function body should be replaced with body expression")
            .isFormattedAs(formattedCode)
    }

    @Test
    fun `Issue 3613 - Given an extension function with a type constraint not preceded by a space and body with throws expression as only statement then add a space after the Unit return type`() {
        val code =
            """
            fun <T> T.foo()where T : Foo {
                throw IllegalArgumentException("some message")
            }
            """.trimIndent()
        val formattedCode =
            """
            fun <T> T.foo(): Unit where T : Foo = throw IllegalArgumentException("some message")
            """.trimIndent()
        functionExpressionBodyRule(code)
            .hasLintViolation(1, 30, "Function body should be replaced with body expression")
            .isFormattedAs(formattedCode)
    }

    @Test
    fun `Issue 3613 - Given a function with a block comment before the body and body with throws expression as only statement then add Unit return type before the comment`() {
        val code =
            """
            fun foo() /* some comment */ {
                throw IllegalArgumentException("some message")
            }
            """.trimIndent()
        val formattedCode =
            """
            fun foo(): Unit /* some comment */ = throw IllegalArgumentException("some message")
            """.trimIndent()
        functionExpressionBodyRule(code)
            .hasLintViolation(1, 30, "Function body should be replaced with body expression")
            .isFormattedAs(formattedCode)
    }

    @Test
    fun `Given a function with a single expression but having multiple return expression inside then do not convert as it results in a compilation error`() {
        val code =
            """
            fun foo(): Any {
                return if (true) {
                    Foo()
                } else {
                    return Bar()
                }
            }
            """.trimIndent()
        functionExpressionBodyRule(code).hasNoLintViolations()
    }

    @Test
    fun `Issue 2394 - Given multiple function bodies with a single return statement`() {
        val code =
            """
            fun foo1(): String {
                return "foo1"
            }
            fun foo2(): String {
                return "foo2"
            }
            """.trimIndent()
        val formattedCode =
            """
            fun foo1(): String = "foo1"
            fun foo2(): String = "foo2"
            """.trimIndent()
        functionExpressionBodyRule(code)
            .addAdditionalRuleProvider { FunctionSignatureRule() }
            .withRerunFormatAfterAutocorrect(
                "The FunctionSignatureRule triggers on the EQ sign, which is already processed when the " +
                    "FunctionExpressionBodyRule is triggered on the BLOCK element.",
            ).hasLintViolations(
                LintViolation(1, 20, "Function body should be replaced with body expression"),
                LintViolation(4, 20, "Function body should be replaced with body expression"),
            ).isFormattedAs(formattedCode)
    }

    @Test
    fun `Given a function with an EOL comment before the body and body with throws expression as only statement then do not move the expression into the comment`() {
        val code =
            """
            fun foo1(): Foo // some comment
            {
                throw IllegalArgumentException("some message")
            }
            fun foo2() // some comment
            {
                throw IllegalArgumentException("some message")
            }
            """.trimIndent()
        functionExpressionBodyRule(code)
            .hasLintViolationsWithoutAutoCorrect(
                LintViolation(1, 17, "Unexpected EOL-comment"),
                LintViolation(5, 12, "Unexpected EOL-comment"),
            ).doesNotChangeOriginalCode()
    }
}
