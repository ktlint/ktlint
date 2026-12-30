package io.github.ktlint.core.ruleset.standard.rules

import io.github.ktlint.core.test.KtLintAssertThat.Companion.assertThatRule
import io.github.ktlint.core.test.LintViolation
import io.github.ktlint.core.test.MULTILINE_STRING_QUOTE
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class StringTemplateRuleTest {
    private val stringTemplateRuleAssertThat = assertThatRule { StringTemplateRule() }

    @Test
    fun `Given some redundant toString calls`() {
        val code =
            $$"""
            val foo1 = "${String::class.toString()}"
            val foo2 = $$MULTILINE_STRING_QUOTE${Int::class.toString()}$$MULTILINE_STRING_QUOTE

            class Foo() {
                override fun toString(): String = "Override hashcode = ${super.hashCode().toString()}"
            }
            """.trimIndent()
        val formattedCode =
            $$"""
            val foo1 = "${String::class}"
            val foo2 = $$MULTILINE_STRING_QUOTE${Int::class}$$MULTILINE_STRING_QUOTE

            class Foo() {
                override fun toString(): String = "Override hashcode = ${super.hashCode()}"
            }
            """.trimIndent()
        stringTemplateRuleAssertThat(code)
            .hasLintViolations(
                LintViolation(1, 28, "Redundant '.toString()' call in string template"),
                LintViolation(2, 27, "Redundant '.toString()' call in string template"),
                LintViolation(5, 78, "Redundant '.toString()' call in string template"),
            ).isFormattedAs(formattedCode)
    }

    @Test
    fun `Given a redundant toString call for which also the curly braces become redundant after removal of toString`() {
        val code =
            $$"""
            val foo = "${foo.toString()}"
            """.trimIndent()
        val formattedCode =
            $$"""
            val foo = "$foo"
            """.trimIndent()
        stringTemplateRuleAssertThat(code)
            .hasLintViolation(1, 17, "Redundant '.toString()' call in string template")
            .isFormattedAs(formattedCode)
    }

    @Test
    fun `Issue 3602 - Given a redundant toString call followed by an identifier character then do not remove the curly braces after removal of toString`() {
        val code =
            $$"""
            val foo1 = "${foo.toString()}bar"
            val foo2 = "${foo.toString()}_bar"
            val foo3 = "${foo.toString()}123"
            val foo4 = "${foo.toString()}.bar"
            """.trimIndent()
        val formattedCode =
            $$"""
            val foo1 = "${foo}bar"
            val foo2 = "${foo}_bar"
            val foo3 = "${foo}123"
            val foo4 = "$foo.bar"
            """.trimIndent()
        stringTemplateRuleAssertThat(code)
            .hasLintViolations(
                LintViolation(1, 18, "Redundant '.toString()' call in string template"),
                LintViolation(2, 18, "Redundant '.toString()' call in string template"),
                LintViolation(3, 18, "Redundant '.toString()' call in string template"),
                LintViolation(4, 18, "Redundant '.toString()' call in string template"),
            ).isFormattedAs(formattedCode)
    }

    @Test
    fun `Issue 3602 - Given a redundant toString call on a constant then do not remove the curly braces after removal of toString`() {
        val code =
            $$"""
            val foo1 = "${1.toString()}"
            val foo2 = "${true.toString()}"
            val foo3 = "${null.toString()}"
            """.trimIndent()
        val formattedCode =
            $$"""
            val foo1 = "${1}"
            val foo2 = "${true}"
            val foo3 = "${null}"
            """.trimIndent()
        stringTemplateRuleAssertThat(code)
            .hasLintViolations(
                LintViolation(1, 16, "Redundant '.toString()' call in string template"),
                LintViolation(2, 19, "Redundant '.toString()' call in string template"),
                LintViolation(3, 19, "Redundant '.toString()' call in string template"),
            ).isFormattedAs(formattedCode)
    }

    @Test
    fun `Given 'super' as receiver, followed by a toString call then do not remove the toString call`() {
        val code =
            $$"""
            val foo = "${super.toString()}"
            """.trimIndent()
        stringTemplateRuleAssertThat(code).hasNoLintViolations()
    }

    @Test
    fun `Given some redundant curly braces`() {
        val code =
            $$"""
            val foo1 = "${foo}.hello"
            val foo2 = "${foo}"
            """.trimIndent()
        val formattedCode =
            $$"""
            val foo1 = "$foo.hello"
            val foo2 = "$foo"
            """.trimIndent()
        stringTemplateRuleAssertThat(code)
            .hasLintViolations(LintViolation(1, 14, "Redundant curly braces"), LintViolation(2, 14, "Redundant curly braces"))
            .isFormattedAs(formattedCode)
    }

    @Test
    fun `Given a supplementary character after a string template then only remove braces before a non-identifier character`() {
        val code =
            $$"""
            val foo1 = "${foo}𠮷田"
            val foo2 = "${foo}𝟙"
            val foo3 = "${foo}🚀"
            """.trimIndent()
        val formattedCode =
            $$"""
            val foo1 = "${foo}𠮷田"
            val foo2 = "${foo}𝟙"
            val foo3 = "$foo🚀"
            """.trimIndent()
        stringTemplateRuleAssertThat(code)
            .hasLintViolation(3, 14, "Redundant curly braces")
            .isFormattedAs(formattedCode)
    }

    @Test
    fun `Given some redundant curly braces around an identifier containing an underscore`() {
        val code =
            $$"""
            val foo1 = "${foo_bar}.hello"
            val foo2 = "${_foo}"
            """.trimIndent()
        val formattedCode =
            $$"""
            val foo1 = "$foo_bar.hello"
            val foo2 = "$_foo"
            """.trimIndent()
        stringTemplateRuleAssertThat(code)
            .hasLintViolations(LintViolation(1, 14, "Redundant curly braces"), LintViolation(2, 14, "Redundant curly braces"))
            .isFormattedAs(formattedCode)
    }

    @Test
    fun `Given some redundant curly braces around an identifier containing allowed unicode characters then do not report a violation`() {
        val code =
            $$"""
            val foo1 = "${foo𝟙𝟙𝟙𝟙}bar"
            val foo2 = "${foo𝟙𝟙𝟙𝟙}"
            val foo3 = "${_𝟙𝟙𝟙𝟙𝟙}bar"
            val foo4 = "${_𝟙𝟙𝟙𝟙𝟙}"
            """.trimIndent()
        val formattedCode =
            $$"""
            val foo1 = "${foo𝟙𝟙𝟙𝟙}bar"
            val foo2 = "$foo𝟙𝟙𝟙𝟙"
            val foo3 = "${_𝟙𝟙𝟙𝟙𝟙}bar"
            val foo4 = "$_𝟙𝟙𝟙𝟙𝟙"
            """.trimIndent()
        @Suppress("ktlint")
        stringTemplateRuleAssertThat(code)
            .hasLintViolations(
                LintViolation(2, 14, "Redundant curly braces"),
                LintViolation(4, 14, "Redundant curly braces"),
            ).isFormattedAs(formattedCode)
    }

    @Test
    fun `Given some string template not wrapped in curly braces`() {
        val code =
            $$"""
            val foo1 = "$bar"
            val foo2 = $$MULTILINE_STRING_QUOTE$bar$$MULTILINE_STRING_QUOTE
            val foo3 = "$bar.length"
            """.trimIndent()
        stringTemplateRuleAssertThat(code).hasNoLintViolations()
    }

    @Test
    fun `Given some string templates wrapped in curly braces which are not redundant`() {
        val code =
            $$"""
            val foo1 = "${bar}length"
            val foo2 = "${bar.length}.hello"
            val foo3 = "bar.length is ${bar.length}"
            val foo4 = "$9.99"
            val foo5 = "Found: ${if (bar > 0) "yes" else "no"}"
            """.trimIndent()
        stringTemplateRuleAssertThat(code).hasNoLintViolations()
    }

    @Nested
    inner class `Given the Suppress annotation on RemoveCurlyBracesFromTemplate` {
        @Test
        fun `Given a function declaration annotated with Suppress RemoveCurlyBracesFromTemplate`() {
            val code =
                $$"""
                fun foo1() = "Foo = ${foo}"

                @Suppress("RemoveCurlyBracesFromTemplate")
                fun foo2() = "Foo = ${foo}"

                @Suppress("RemoveCurlyBracesFromTemplate", "OtherSuppression")
                fun foo3() = "Foo = ${foo}"
                """.trimIndent()
            val formattedCode =
                $$"""
                fun foo1() = "Foo = $foo"

                @Suppress("RemoveCurlyBracesFromTemplate")
                fun foo2() = "Foo = ${foo}"

                @Suppress("RemoveCurlyBracesFromTemplate", "OtherSuppression")
                fun foo3() = "Foo = ${foo}"
                """.trimIndent()
            stringTemplateRuleAssertThat(code)
                .hasLintViolation(1, 17, "Redundant curly braces")
                .isFormattedAs(formattedCode)
        }

        @Test
        fun `Given a variable declaration annotated with Suppress RemoveCurlyBracesFromTemplate`() {
            val code =
                $$"""
                val foo1 = "Foo = ${foo}"

                @Suppress("RemoveCurlyBracesFromTemplate")
                val foo2 = "Foo = ${foo}"

                @Suppress("RemoveCurlyBracesFromTemplate", "OtherSuppression")
                val foo3 = "Foo = ${foo}"
                """.trimIndent()
            val formattedCode =
                $$"""
                val foo1 = "Foo = $foo"

                @Suppress("RemoveCurlyBracesFromTemplate")
                val foo2 = "Foo = ${foo}"

                @Suppress("RemoveCurlyBracesFromTemplate", "OtherSuppression")
                val foo3 = "Foo = ${foo}"
                """.trimIndent()
            stringTemplateRuleAssertThat(code)
                .hasLintViolation(1, 15, "Redundant curly braces")
                .isFormattedAs(formattedCode)
        }

        @Test
        fun `Given a statement annotated with Suppress RemoveCurlyBracesFromTemplate`() {
            val code =
                $$"""
                fun foo() {
                    println("Foo = ${foo}")
                    @Suppress("RemoveCurlyBracesFromTemplate")
                    println("Foo = ${foo}")
                    @Suppress("RemoveCurlyBracesFromTemplate", "OtherSuppression")
                    println("Foo = ${foo}")
                }
                """.trimIndent()
            val formattedCode =
                $$"""
                fun foo() {
                    println("Foo = $foo")
                    @Suppress("RemoveCurlyBracesFromTemplate")
                    println("Foo = ${foo}")
                    @Suppress("RemoveCurlyBracesFromTemplate", "OtherSuppression")
                    println("Foo = ${foo}")
                }
                """.trimIndent()
            stringTemplateRuleAssertThat(code)
                .hasLintViolation(2, 16, "Redundant curly braces")
                .isFormattedAs(formattedCode)
        }

        @Test
        fun `Given a getter annotated with Suppress RemoveCurlyBracesFromTemplate`() {
            val code =
                $$"""
                class Foo {
                    val foo1
                        get() = "Foo = ${foo}"

                    @Suppress("RemoveCurlyBracesFromTemplate")
                    val foo2
                        get() = "Foo = ${foo}"

                    @Suppress("RemoveCurlyBracesFromTemplate", "OtherSuppression")
                    val foo3
                        get() = "Foo = ${foo}"
                }
                """.trimIndent()
            val formattedCode =
                $$"""
                class Foo {
                    val foo1
                        get() = "Foo = $foo"

                    @Suppress("RemoveCurlyBracesFromTemplate")
                    val foo2
                        get() = "Foo = ${foo}"

                    @Suppress("RemoveCurlyBracesFromTemplate", "OtherSuppression")
                    val foo3
                        get() = "Foo = ${foo}"
                }
                """.trimIndent()
            stringTemplateRuleAssertThat(code)
                .hasLintViolation(3, 20, "Redundant curly braces")
                .isFormattedAs(formattedCode)
        }

        @Test
        fun `Given a class annotated with Suppress RemoveCurlyBracesFromTemplate`() {
            val code =
                $$"""
                class Foo1 {
                    val foo
                        get() = "Foo = ${foo}"
                }
                @Suppress("RemoveCurlyBracesFromTemplate")
                class Foo2 {
                    val foo
                        get() = "Foo = ${foo}"
                }
                @Suppress("RemoveCurlyBracesFromTemplate")
                class Foo3 {
                    val foo
                        get() = "Foo = ${foo}"
                }
                """.trimIndent()
            val formattedCode =
                $$"""
                class Foo1 {
                    val foo
                        get() = "Foo = $foo"
                }
                @Suppress("RemoveCurlyBracesFromTemplate")
                class Foo2 {
                    val foo
                        get() = "Foo = ${foo}"
                }
                @Suppress("RemoveCurlyBracesFromTemplate")
                class Foo3 {
                    val foo
                        get() = "Foo = ${foo}"
                }
                """.trimIndent()
            stringTemplateRuleAssertThat(code)
                .hasLintViolation(3, 20, "Redundant curly braces")
                .isFormattedAs(formattedCode)
        }
    }

    @Test
    fun `Given 'this' keyword in string-template wrapped in curly braces`() {
        val code =
            $$"""
            class Foo {
                fun foo() {
                    println("${this}")
                    println("${this@F}")
                }
            }
            """.trimIndent()
        val formattedCode =
            $$"""
            class Foo {
                fun foo() {
                    println("$this")
                    println("${this@F}")
                }
            }
            """.trimIndent()
        stringTemplateRuleAssertThat(code)
            .hasLintViolation(3, 19, "Redundant curly braces")
            .isFormattedAs(formattedCode)
    }

    @Test
    fun `Given some keywords in string-template wrapped in curly braces`() {
        val code =
            $$"""
            class F {
                fun keyword() {
                    println("${null}")
                    println("${true}")
                    println("${false}")
                }
            }
            """.trimIndent()
        stringTemplateRuleAssertThat(code).hasNoLintViolations()
    }

    @Test
    fun `Issue 996, 1044 - Given a string-template with a redundant toString call should not lead to a failure in the UnusedImportsRule`() {
        val code =
            $$"""
            fun foo() = 1
            fun test() {
                println("${foo().toString()}")
            }
            """.trimIndent()
        val formattedCode =
            $$"""
            fun foo() = 1
            fun test() {
                println("${foo()}")
            }
            """.trimIndent()
        stringTemplateRuleAssertThat(code)
            .addAdditionalRuleProvider { NoUnusedImportsRule() }
            .hasLintViolation(3, 21, "Redundant '.toString()' call in string template")
            .isFormattedAs(formattedCode)
    }

    @Test
    fun `Given a string template immediately followed by non-whitespace character`() {
        val code =
            $$"""
            fun test(foo: String, bar: String) {
                println("${foo}text:$bar")
            }
            """.trimIndent()
        stringTemplateRuleAssertThat(code).hasNoLintViolations()
    }

    @Test
    fun `Issue 2615 - Given a string template with redundant curly braces then do not remove the corresponding import`() {
        val code =
            $$"""
            import java.io.File.separator

            val s = "${separator} is a file separator"
            """.trimIndent()
        val formattedCode =
            $$"""
            import java.io.File.separator

            val s = "$separator is a file separator"
            """.trimIndent()
        stringTemplateRuleAssertThat(code)
            .addAdditionalRuleProvider { NoUnusedImportsRule() }
            .hasNoLintViolationsForRuleId(NO_UNUSED_IMPORTS_RULE_ID)
            .isFormattedAs(formattedCode)
    }

    @Test
    fun `Indent rule should not throw exception after redundant curly braces are removed`() {
        val code =
            $$"""
            const val packageName = "some.package.name"
            val foo = "${packageName}"
            """.trimIndent()
        val formattedCode =
            $$"""
            const val packageName = "some.package.name"
            val foo = "$packageName"
            """.trimIndent()
        stringTemplateRuleAssertThat(code)
            .addAdditionalRuleProvider { IndentationRule() }
            .hasLintViolation(2, 13, "Redundant curly braces")
            .isFormattedAs(formattedCode)
    }
}
