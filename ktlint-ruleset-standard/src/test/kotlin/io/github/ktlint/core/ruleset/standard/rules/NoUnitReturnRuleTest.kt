package io.github.ktlint.core.ruleset.standard.rules

import io.github.ktlint.core.test.KtLintAssertThat.Companion.assertThatRule
import io.github.ktlint.core.test.LintViolation
import org.junit.jupiter.api.Disabled
import org.junit.jupiter.api.Test

class NoUnitReturnRuleTest {
    private val noUnitReturnRuleAssertThat = assertThatRule { NoUnitReturnRule() }

    @Test
    fun `Given a function that does not have a return type then do no return a lint error`() {
        val code =
            """
            fun foo() {}
            """.trimIndent()
        noUnitReturnRuleAssertThat(code).hasNoLintViolations()
    }

    @Test
    fun `Given a function that does have a return type other than Unit then do no return a lint error`() {
        val code =
            """
            fun foo(): String = "foo"
            """.trimIndent()
        noUnitReturnRuleAssertThat(code).hasNoLintViolations()
    }

    @Test
    fun `Given a function that does have Unit as return type then do return a lint error`() {
        val code =
            """
            fun foo(): Unit {}
            fun foo(): Unit /* test */ {}
            fun foo(): /* test */ Unit {}
            """.trimIndent()
        val formattedCode =
            """
            fun foo() {}
            fun foo() /* test */ {}
            fun foo() /* test */ {}
            """.trimIndent()
        noUnitReturnRuleAssertThat(code)
            .hasLintViolations(
                LintViolation(1, 12, "Unnecessary 'Unit' return type"),
                LintViolation(2, 12, "Unnecessary 'Unit' return type"),
                LintViolation(3, 23, "Unnecessary 'Unit' return type"),
            ).isFormattedAs(formattedCode)
    }

    @Test
    fun `Given a function with Unit as return type preceded by an EOL comment then do not move the function body into the EOL comment`() {
        val code =
            """
            fun foo(): // some comment
            Unit {}
            fun bar(): // some comment
                Unit {
                println()
            }
            """.trimIndent()
        val formattedCode =
            """
            fun foo() // some comment
            {}
            fun bar() // some comment
                {
                println()
            }
            """.trimIndent()
        noUnitReturnRuleAssertThat(code)
            .hasLintViolations(LintViolation(2, 1, "Unnecessary 'Unit' return type"), LintViolation(4, 5, "Unnecessary 'Unit' return type"))
            .isFormattedAs(formattedCode)
    }

    @Test
    fun `Given a function with Unit as return type preceded by an EOL comment and the curly-spacing rule then move the function body before the EOL comment`() {
        val code =
            """
            fun foo(): // some comment
                Unit {
                println()
            }
            """.trimIndent()
        val formattedCode =
            """
            fun foo() { // some comment
                println()
            }
            """.trimIndent()
        noUnitReturnRuleAssertThat(code)
            .addAdditionalRuleProvider { SpacingAroundCurlyRule() }
            .hasLintViolation(2, 5, "Unnecessary 'Unit' return type")
            .isFormattedAs(formattedCode)
    }

    @Test
    @Disabled("To be fixed")
    fun `Given a function that does have Unit as return type and is followed by a comment before the body then do return a lint error`() {
        val code =
            """
            fun foo1(): Unit = bar()
            fun foo2(): Unit // Some comment
                = bar()
            fun foo3(): Unit /* Some comment */
                = bar()
            fun foo4(): Unit
                /* Some comment */
                = bar()
            fun bar() {}
            """.trimIndent()
        val formattedCode =
            """
            fun foo1() = bar()
            fun foo2() // Some comment
                = bar()
            fun foo3() /* Some comment */
                = bar()
            fun foo4()
                /* Some comment */
                = bar()
            fun bar() {}
            """.trimIndent()
        noUnitReturnRuleAssertThat(code)
            .hasLintViolations(
                LintViolation(1, 13, "Unnecessary 'Unit' return type"),
                LintViolation(2, 13, "Unnecessary 'Unit' return type"),
                LintViolation(3, 13, "Unnecessary 'Unit' return type"),
                LintViolation(5, 13, "Unnecessary 'Unit' return type"),
            ).isFormattedAs(formattedCode)
    }

    @Test
    fun `Given a function having a parameter of type Unit then do not return a lint error`() {
        val code =
            """
            fun foo(bar: Unit) {}
            """.trimIndent()
        noUnitReturnRuleAssertThat(code).hasNoLintViolations()
    }
}
