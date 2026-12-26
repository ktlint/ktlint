package io.github.ktlint.core.ruleset.standard.rules

import io.github.ktlint.core.rule.engine.api.Code
import io.github.ktlint.core.rule.engine.api.EditorConfigOverride
import io.github.ktlint.core.rule.engine.api.KtLintRuleEngine
import io.github.ktlint.core.rule.engine.core.api.AutocorrectDecision
import io.github.ktlint.core.rule.engine.core.api.editorconfig.CODE_STYLE_PROPERTY
import io.github.ktlint.core.rule.engine.core.api.editorconfig.CodeStyleValue
import io.github.ktlint.core.rule.engine.core.api.editorconfig.EXPERIMENTAL_RULES_EXECUTION_PROPERTY
import io.github.ktlint.core.rule.engine.core.api.editorconfig.EditorConfigProperty
import io.github.ktlint.core.rule.engine.core.api.editorconfig.INDENT_STYLE_PROPERTY
import io.github.ktlint.core.rule.engine.core.api.editorconfig.MAX_LINE_LENGTH_PROPERTY
import io.github.ktlint.core.rule.engine.core.api.editorconfig.RuleExecution
import io.github.ktlint.core.rule.engine.core.api.editorconfig.createRuleExecutionEditorConfigProperty
import io.github.ktlint.core.ruleset.standard.StandardRuleSetProvider
import io.github.ktlint.core.test.KtLintAssertThat.Companion.assertThatRule
import io.github.ktlint.core.test.LintViolation
import io.github.ktlint.core.test.TAB
import org.assertj.core.api.Assertions.assertThat
import org.ec4j.core.model.PropertyType
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.EnumSource
import java.nio.file.Paths

class ElvisChainWrappingRuleTest {
    private val elvisChainWrappingRuleAssertThat = assertThatRule { ElvisChainWrappingRule() }

    @Test
    fun `Given a single elvis operator on a single line then do not reformat`() {
        val code =
            """
            val label = selected?.displayName ?: fallback?.displayName
            """.trimIndent()
        elvisChainWrappingRuleAssertThat(code).hasNoLintViolations()
    }

    @Test
    fun `Given a single wrapped elvis operator then do not reformat`() {
        val code =
            """
            val label =
                selectedProjectForCurrentUserAndSession?.displayName
                    ?: fallbackProjectForCurrentUserAndSession?.displayName
            """.trimIndent()
        elvisChainWrappingRuleAssertThat(code).hasNoLintViolations()
    }

    @Test
    fun `Given a chain in which each elvis operator is wrapped then do not reformat`() {
        val code =
            """
            val label =
                selected?.displayName
                    ?: fallback?.displayName
                    ?: defaultLabelFor(kind = kind, locale = locale)
            """.trimIndent()
        elvisChainWrappingRuleAssertThat(code).hasNoLintViolations()
    }

    @Test
    fun `Given a chain of elvis operators on a single line that fits within the max line length then wrap each elvis operator`() {
        val code =
            """
            val label =
                selectedProjectForUser?.displayName ?: fallbackProjectForUser?.displayName ?: "unknown"
            """.trimIndent()
        val formattedCode =
            """
            val label =
                selectedProjectForUser?.displayName
                    ?: fallbackProjectForUser?.displayName
                    ?: "unknown"
            """.trimIndent()
        elvisChainWrappingRuleAssertThat(code)
            .withEditorConfigOverride(MAX_LINE_LENGTH_PROPERTY to 100)
            .hasLintViolations(
                LintViolation(2, 41, "Newline expected before '?:' in a chain of elvis operators"),
                LintViolation(2, 80, "Newline expected before '?:' in a chain of elvis operators"),
            ).isFormattedAs(formattedCode)
    }

    @Test
    fun `Given a chain of elvis operators with tab indentation then wrap each elvis operator with tabs`() {
        val code =
            """
            val foo =
            ${TAB}a ?: b ?: c
            """.trimIndent()
        val formattedCode =
            """
            val foo =
            ${TAB}a
            ${TAB}$TAB?: b
            ${TAB}$TAB?: c
            """.trimIndent()
        elvisChainWrappingRuleAssertThat(code)
            .withEditorConfigOverride(INDENT_STYLE_PROPERTY to PropertyType.IndentStyleValue.tab)
            .hasLintViolations(
                LintViolation(2, 4, "Newline expected before '?:' in a chain of elvis operators"),
                LintViolation(2, 9, "Newline expected before '?:' in a chain of elvis operators"),
            ).isFormattedAs(formattedCode)
    }

    @Test
    fun `Given a chain in which only the last elvis operator is wrapped then wrap the other elvis operator as well`() {
        val code =
            """
            val foo =
                a ?: b
                    ?: c
            """.trimIndent()
        val formattedCode =
            """
            val foo =
                a
                    ?: b
                    ?: c
            """.trimIndent()
        elvisChainWrappingRuleAssertThat(code)
            .hasLintViolation(2, 7, "Newline expected before '?:' in a chain of elvis operators")
            .isFormattedAs(formattedCode)
    }

    @Test
    fun `Given a chain in which only the first elvis operator is wrapped then wrap the other elvis operators as well`() {
        val code =
            """
            val foo =
                a
                    ?: b ?: c ?: d
            """.trimIndent()
        val formattedCode =
            """
            val foo =
                a
                    ?: b
                    ?: c
                    ?: d
            """.trimIndent()
        elvisChainWrappingRuleAssertThat(code)
            .hasLintViolations(
                LintViolation(3, 14, "Newline expected before '?:' in a chain of elvis operators"),
                LintViolation(3, 19, "Newline expected before '?:' in a chain of elvis operators"),
            ).isFormattedAs(formattedCode)
    }

    @Test
    fun `Given unwrapped elvis operators that are on different lines because of a multiline operand then do not reformat`() {
        val code =
            """
            val foo =
                bar {
                    "a"
                } ?: bar {
                    "b"
                } ?: "c"
            """.trimIndent()
        elvisChainWrappingRuleAssertThat(code).hasNoLintViolations()
    }

    @Test
    fun `Given separate expressions on one line each having a single elvis operator then do not reformat`() {
        val code =
            """
            val foo1 = (a ?: b) + (c ?: d)
            val foo2 = a ?: bar(b ?: c)
            val foo3 = a ?: b == c ?: d
            """.trimIndent()
        elvisChainWrappingRuleAssertThat(code).hasNoLintViolations()
    }

    @Test
    fun `Given a chain of elvis operators inside a string template then do not reformat`() {
        val code =
            """
            val foo = "${'$'}{a ?: b ?: c}"
            """.trimIndent()
        elvisChainWrappingRuleAssertThat(code).hasNoLintViolations()
    }

    @Test
    fun `Given a chain of elvis operators containing block comments then keep the comments and wrap each elvis operator`() {
        val code =
            """
            val foo =
                a /* 1 */ ?: b ?: /* 2 */ c // 3
            """.trimIndent()
        val formattedCode =
            """
            val foo =
                a /* 1 */
                    ?: b
                    ?: /* 2 */ c // 3
            """.trimIndent()
        elvisChainWrappingRuleAssertThat(code)
            .hasLintViolations(
                LintViolation(2, 15, "Newline expected before '?:' in a chain of elvis operators"),
                LintViolation(2, 20, "Newline expected before '?:' in a chain of elvis operators"),
            ).isFormattedAs(formattedCode)
    }

    @Test
    fun `Given a chain in which a wrapped elvis operator is preceded by a block comment on the same line then do not reformat`() {
        val code =
            """
            val foo =
                a
                    ?: b
                    /* comment */ ?: c
            """.trimIndent()
        elvisChainWrappingRuleAssertThat(code).hasNoLintViolations()
    }

    @Test
    fun `Given elvis expressions on the same line as the assignment, and all standard rules, then only wrap chains`() {
        val code =
            """
            val label1 = selected?.displayName ?: fallback?.displayName
            val label2 = selected?.displayName ?: fallback?.displayName ?: "unknown"

            """.trimIndent()
        val formattedCode =
            """
            val label1 = selected?.displayName ?: fallback?.displayName
            val label2 =
                selected?.displayName
                    ?: fallback?.displayName
                    ?: "unknown"

            """.trimIndent()
        val actual =
            format(
                code,
                CODE_STYLE_PROPERTY to CodeStyleValue.KTLINT_OFFICIAL,
                EXPERIMENTAL_RULES_EXECUTION_PROPERTY to RuleExecution.ENABLED,
            )

        assertThat(actual).isEqualTo(formattedCode)
    }

    @Test
    fun `Given a chain of elvis operators in a condition, return, lambda and argument then result is consistent with other rules`() {
        val code =
            """
            fun foo(): String {
                if (a ?: b ?: c) {
                    bar(a ?: b ?: c)
                }
                bar { a ?: b ?: c }
                return a ?: b ?: c
            }

            """.trimIndent()
        val formattedCode =
            """
            fun foo(): String {
                if (a
                    ?: b
                    ?: c
                ) {
                    bar(
                        a
                            ?: b
                            ?: c,
                    )
                }
                bar {
                    a
                        ?: b
                        ?: c
                }
                return a
                    ?: b
                    ?: c
            }

            """.trimIndent()
        val editorConfigProperties =
            arrayOf(CODE_STYLE_PROPERTY to CodeStyleValue.KTLINT_OFFICIAL, EXPERIMENTAL_RULES_EXECUTION_PROPERTY to RuleExecution.ENABLED)

        assertThat(format(code, *editorConfigProperties)).isEqualTo(formattedCode)
        assertThat(format(formattedCode, *editorConfigProperties)).isEqualTo(formattedCode)
    }

    @Nested
    inner class `Given a chain of elvis operators exceeding the max line length, and all standard rules` {
        private val code =
            """
            fun label(selected: Project?, fallback: Project?, kind: Kind, locale: Locale): String {
                val label = selected?.displayName ?: fallback?.displayName ?: defaultLabelFor(kind = kind, locale = locale)
                return label
            }

            """.trimIndent()

        private val wrappedChain =
            """
            |    val label =
            |        selected?.displayName
            |            ?: fallback?.displayName
            |            ?: defaultLabelFor(kind = kind, locale = locale)
            |    return label
            """.trimMargin()

        @Test
        fun `Given ktlint_official code style and experimental rules enabled then wrap each elvis operator`() {
            val actual =
                format(
                    code,
                    CODE_STYLE_PROPERTY to CodeStyleValue.KTLINT_OFFICIAL,
                    EXPERIMENTAL_RULES_EXECUTION_PROPERTY to RuleExecution.ENABLED,
                    MAX_LINE_LENGTH_PROPERTY to 100,
                )

            assertThat(actual).contains(wrappedChain)
        }

        @ParameterizedTest(name = "Code style: {0}")
        @EnumSource(value = CodeStyleValue::class, mode = EnumSource.Mode.EXCLUDE, names = ["KTLINT_OFFICIAL"])
        fun `Given another code style and experimental rules enabled then the rule is not run`(codeStyleValue: CodeStyleValue) {
            val actual =
                format(
                    code,
                    CODE_STYLE_PROPERTY to codeStyleValue,
                    EXPERIMENTAL_RULES_EXECUTION_PROPERTY to RuleExecution.ENABLED,
                    MAX_LINE_LENGTH_PROPERTY to 100,
                )

            assertThat(actual).contains("selected?.displayName ?: fallback?.displayName\n")
        }

        @ParameterizedTest(name = "Code style: {0}")
        @EnumSource(value = CodeStyleValue::class, mode = EnumSource.Mode.EXCLUDE, names = ["KTLINT_OFFICIAL"])
        fun `Given another code style and the rule enabled explicitly then wrap each elvis operator`(codeStyleValue: CodeStyleValue) {
            val actual =
                format(
                    code,
                    CODE_STYLE_PROPERTY to codeStyleValue,
                    ELVIS_CHAIN_WRAPPING_RULE_ID.createRuleExecutionEditorConfigProperty() to RuleExecution.ENABLED,
                    MAX_LINE_LENGTH_PROPERTY to 100,
                )

            assertThat(actual).contains(wrappedChain)
        }
    }

    private fun format(
        code: String,
        vararg editorConfigProperties: Pair<EditorConfigProperty<*>, *>,
    ): String =
        KtLintRuleEngine(
            ruleProviders = StandardRuleSetProvider().getRuleProviders(),
            editorConfigOverride = EditorConfigOverride.from(*editorConfigProperties),
        ).format(
            // Use a fake path to avoid that the '.editorconfig' of the Ktlint project itself is being picked up.
            Code.fromSnippetWithPath(code, virtualPath = Paths.get("/some/non/existing/path/Example.kt").toAbsolutePath()),
        ) { AutocorrectDecision.ALLOW_AUTOCORRECT }
}
