package io.github.ktlint.core.ruleset.standard.rules

import io.github.ktlint.core.test.KtLintAssertThat.Companion.assertThatRule
import io.github.ktlint.core.test.LintViolation
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource

class NoEmptyClassBodyRuleTest {
    private val noEmptyClassBodyRuleAssertThat = assertThatRule { NoEmptyClassBodyRule() }

    @Test
    fun `Given a class, interface, or object with empty body then do return lint errors`() {
        val code =
            """
            class C0{}
            class C1 {}
            class C1 { }
            data class DC0(val v: Any){}
            data class DC1(val v: Any) {}
            data class DC2(val v: Any) { }
            interface I0{}
            interface I1 {}
            interface I2 { }
            object O0{}
            object O1 {}
            object O2 { }
            """.trimIndent()
        val formattedCode =
            """
            class C0
            class C1
            class C1
            data class DC0(val v: Any)
            data class DC1(val v: Any)
            data class DC2(val v: Any)
            interface I0
            interface I1
            interface I2
            object O0
            object O1
            object O2
            """.trimIndent()
        noEmptyClassBodyRuleAssertThat(code)
            .hasLintViolations(
                LintViolation(1, 9, "Unnecessary block ('{}')"),
                LintViolation(2, 10, "Unnecessary block ('{}')"),
                LintViolation(3, 10, "Unnecessary block ('{}')"),
                LintViolation(4, 27, "Unnecessary block ('{}')"),
                LintViolation(5, 28, "Unnecessary block ('{}')"),
                LintViolation(6, 28, "Unnecessary block ('{}')"),
                LintViolation(7, 13, "Unnecessary block ('{}')"),
                LintViolation(8, 14, "Unnecessary block ('{}')"),
                LintViolation(9, 14, "Unnecessary block ('{}')"),
                LintViolation(10, 10, "Unnecessary block ('{}')"),
                LintViolation(11, 11, "Unnecessary block ('{}')"),
                LintViolation(12, 11, "Unnecessary block ('{}')"),
            ).isFormattedAs(formattedCode)
    }

    @Test
    fun `Given a class, interface, or object without body then do not return lint errors`() {
        val code =
            """
            class C1
            data class DC1(val v: Any)
            interface I1
            object O1
            """.trimIndent()
        noEmptyClassBodyRuleAssertThat(code).hasNoLintViolations()
    }

    @Test
    fun `Given a class, interface, or object with a non empty body then do not return lint errors`() {
        val code =
            """
            class C2 { /**/ }
            data class DC2(val v: Any) { /**/ }
            interface I2 { /**/ }
            object O2 { /**/ }
            """.trimIndent()
        noEmptyClassBodyRuleAssertThat(code).hasNoLintViolations()
    }

    @Test
    fun `Given an object declaration with empty body of an abstract class then do not return lint errors`() {
        val code =
            """
            abstract class TypeReference<T>
            val o = object : TypeReference<HashMap<String, String>>() {}
            """.trimIndent()
        noEmptyClassBodyRuleAssertThat(code).hasNoLintViolations()
    }

    @Test
    fun `Given a function declaration with empty body then do not return lint errors`() {
        val code =
            """
            fun main() {}
            """.trimIndent()
        noEmptyClassBodyRuleAssertThat(code).hasNoLintViolations()
    }

    @Test
    fun `Given a class declaration with a companion object with empty body then do not return lint errors`() {
        val code =
            """
            class Foo {
                companion object {}
            }
            """.trimIndent()
        noEmptyClassBodyRuleAssertThat(code).hasNoLintViolations()
    }

    @Test
    fun `Given a class with empty body followed by a secondary constructor then do not return lint errors`() {
        val code =
            """
            class Foo {
                class Bar {}

                constructor(foo: String)
            }
            """.trimIndent()
        noEmptyClassBodyRuleAssertThat(code).hasNoLintViolations()
    }

    @Test
    fun `Given an interface with empty body followed by an annotated secondary constructor then do not return lint errors`() {
        val code =
            """
            class Foo {
                interface Bar {}

                // Some comment
                @Deprecated("Some message")
                private constructor(foo: String)
            }
            """.trimIndent()
        noEmptyClassBodyRuleAssertThat(code).hasNoLintViolations()
    }

    @Test
    fun `Given a class with empty body and a semicolon followed by a secondary constructor then do not return lint errors`() {
        val code =
            """
            class Foo {
                class Bar {};
                constructor(foo: String)
            }
            """.trimIndent()
        noEmptyClassBodyRuleAssertThat(code).hasNoLintViolations()
    }

    @Test
    fun `Given an object with empty body followed by a secondary constructor then remove the empty body`() {
        val code =
            """
            class Foo {
                object Bar {}

                constructor(foo: String)
            }
            """.trimIndent()
        val formattedCode =
            """
            class Foo {
                object Bar

                constructor(foo: String)
            }
            """.trimIndent()
        noEmptyClassBodyRuleAssertThat(code)
            .hasLintViolation(2, 16, "Unnecessary block ('{}')")
            .isFormattedAs(formattedCode)
    }

    @Test
    fun `Given a class with empty body followed by an annotated function then remove the empty body`() {
        val code =
            """
            class Foo {
                class Bar {}

                @Deprecated("Some message")
                fun foo() = 1
            }
            """.trimIndent()
        val formattedCode =
            """
            class Foo {
                class Bar

                @Deprecated("Some message")
                fun foo() = 1
            }
            """.trimIndent()
        noEmptyClassBodyRuleAssertThat(code)
            .hasLintViolation(2, 15, "Unnecessary block ('{}')")
            .isFormattedAs(formattedCode)
    }

    @ParameterizedTest(name = "Comment: {0}")
    @ValueSource(
        strings = [
            "/** Some KDoc */",
            "/* Some comment */",
            "// Some comment",
        ],
    )
    fun `Given a companion object with empty body, preceded by a comment, then do not return lint errors`(comment: String) {
        // Without the empty body, the modifier 'private' is parsed as the name of the companion object
        val code =
            """
            class Foo {
                $comment
                companion object {}

                private val bar = "bar"
            }
            """.trimIndent()
        noEmptyClassBodyRuleAssertThat(code).hasNoLintViolations()
    }

    @Test
    fun `Given a companion object with empty body, preceded by a KDoc, annotation and modifier, then do not return lint errors`() {
        val code =
            """
            class Foo {
                /**
                 * Some KDoc
                 */
                @Bar
                internal companion object {}

                private val bar = "bar"
            }
            """.trimIndent()
        noEmptyClassBodyRuleAssertThat(code).hasNoLintViolations()
    }

    @Test
    fun `Given an object with empty body, not being a companion object, preceded by a KDoc then do return lint errors`() {
        val code =
            """
            /** Some KDoc */
            object Foo {}
            """.trimIndent()
        val formattedCode =
            """
            /** Some KDoc */
            object Foo
            """.trimIndent()
        noEmptyClassBodyRuleAssertThat(code)
            .hasLintViolation(2, 12, "Unnecessary block ('{}')")
            .isFormattedAs(formattedCode)
    }
}
