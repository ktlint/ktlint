package io.github.ktlint.core.ruleset.standard

import io.github.ktlint.core.logger.api.initKtLintKLogger
import io.github.ktlint.core.rule.engine.api.Code
import io.github.ktlint.core.rule.engine.api.EditorConfigOverride
import io.github.ktlint.core.rule.engine.api.EditorConfigOverride.Companion.EMPTY_EDITOR_CONFIG_OVERRIDE
import io.github.ktlint.core.rule.engine.api.KtLintParseException
import io.github.ktlint.core.rule.engine.api.KtLintRuleEngine
import io.github.ktlint.core.rule.engine.api.LintError
import io.github.ktlint.core.rule.engine.core.api.RuleId
import io.github.ktlint.core.rule.engine.core.api.RuleV2
import io.github.ktlint.core.rule.engine.core.api.RuleV2Provider
import io.github.ktlint.core.rule.engine.core.api.editorconfig.CODE_STYLE_PROPERTY
import io.github.ktlint.core.rule.engine.core.api.editorconfig.CodeStyleValue
import io.github.ktlint.core.rule.engine.core.api.editorconfig.EXPERIMENTAL_RULES_EXECUTION_PROPERTY
import io.github.ktlint.core.rule.engine.core.api.editorconfig.EditorConfigProperty
import io.github.ktlint.core.rule.engine.core.api.editorconfig.MAX_LINE_LENGTH_PROPERTY
import io.github.ktlint.core.rule.engine.core.api.editorconfig.RuleExecution
import io.github.ktlint.core.rule.engine.core.api.editorconfig.createRuleExecutionEditorConfigProperty
import io.github.ktlint.core.ruleset.standard.rules.MAX_LINE_LENGTH_RULE_ID
import io.github.oshai.kotlinlogging.KotlinLogging
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.DynamicTest
import org.junit.jupiter.api.DynamicTest.dynamicTest
import org.junit.jupiter.api.TestFactory
import java.io.File

private val LOGGER = KotlinLogging.logger {}.initKtLintKLogger()

/**
 * Validates all Kotlin code examples found in the ktlint snapshot documentation against the actual ktlint rules.
 *
 * For each rule section in the documentation:
 * - "Ktlint" (allowed) examples must produce no violations when the named rule runs.
 * - "Disallowed" examples must produce at least one violation when the named rule runs.
 *
 * The documentation directory is supplied via the `documentation.dir` system property (set by the
 * `verifyDocumentationExamples` Gradle task). When running from an IDE without that property, the test
 * traverses parent directories to locate the `documentation/snapshot/docs/rules` folder.
 *
 * Code examples that contain EditorConfig property comments (e.g. `// ij_property = value`) bundle
 * multiple configuration contexts in one block and are excluded from automated validation; they are
 * covered by hand-written `@KtlintDocumentationTest` tests.
 */
class DocumentationExamplesTest {
    private val ruleProvidersByRuleId: Map<RuleId, RuleV2Provider> by lazy {
        StandardRuleSetProvider()
            .getRuleProviders()
            .associateBy { it.ruleId }
    }

    @TestFactory
    fun `Ktlint-allowed examples produce no violations`(): Collection<DynamicTest> =
        loadAllExamples()
            .filter { it.type == ExampleType.ALLOWED }
            .map { example ->
                dynamicTest(example.toString()) {
                    LOGGER.info {
                        """
                        |${'\n'}
                        |------------------------------------
                        |Rule           : ${example.ruleId.value}
                        |Source file    : ${example.sourceFile}
                        |Code style     : ${example.codeStyle ?: "ALL"}
                        |Tab label      : ${example.tabLabel}
                        |max line length: ${example.maxLineLength ?: "N/A"}
                        |Code           :
                        |------------------------------------
                        |${example.code.prependIndent("    ")}
                        |------------------------------------
                        """.trimMargin()
                    }
                    val provider = ruleProvidersByRuleId[example.ruleId] ?: return@dynamicTest
                    val errors = lintErrors(example, provider)
                    assumeTrue(errors != null, "Skipping: code snippet is not parseable")
                    assertThat(errors!!)
                        .withFailMessage(
                            "Rule '${example.ruleId.value}' reported violations below in $example while no violations were expected\n" +
                                errors.joinToString("\n") { "  line ${it.line}, col ${it.col}: ${it.detail}" } +
                                "\n\nCode:\n${example.code}",
                        ).isEmpty()
                }
            }

    @TestFactory
    fun `Disallowed examples produce at least one violation`(): Collection<DynamicTest> =
        loadAllExamples()
            .filter { it.type == ExampleType.DISALLOWED }
            .map { example ->
                dynamicTest(example.toString()) {
                    LOGGER.info {
                        """
                        |${'\n'}
                        |------------------------------------
                        |Rule           : ${example.ruleId.value}
                        |Source file    : ${example.sourceFile}
                        |Code style     : ${example.codeStyle ?: "ALL"}
                        |Tab label      : ${example.tabLabel}
                        |max line length: ${example.maxLineLength ?: "N/A"}
                        |Code           :
                        |------------------------------------
                        |${example.code.prependIndent("    ")}
                        |------------------------------------
                        """.trimMargin()
                    }
                    val provider = ruleProvidersByRuleId[example.ruleId] ?: return@dynamicTest
                    val errors = lintErrors(example, provider)
                    assumeTrue(errors != null, "Skipping: code snippet is not parseable")
                    assertThat(errors!!)
                        .withFailMessage(
                            "Rule '${example.ruleId.value}' reported no violations in $example while at least one violation was expected.\n\nCode:\n${example.code}",
                        ).isNotEmpty()
                }
            }

    private fun lintErrors(
        example: DocumentationExample,
        provider: RuleV2Provider,
    ): List<LintError>? {
        val overrides = editorConfigOverrides(example, provider.createNewRuleInstance())
        val editorConfigOverride: EditorConfigOverride =
            if (overrides.isEmpty()) {
                EMPTY_EDITOR_CONFIG_OVERRIDE
            } else {
                EditorConfigOverride.from(*overrides.toTypedArray())
            }
        val engine =
            KtLintRuleEngine(
                ruleProviders = setOf(provider),
                editorConfigOverride = editorConfigOverride,
            )
        val errors = mutableListOf<LintError>()
        try {
            engine.lint(Code.fromSnippet(example.code)) { error -> errors.add(error) }
        } catch (_: KtLintParseException) {
            try {
                errors.clear()
                engine.lint(Code.fromSnippet(example.code, script = true)) { error -> errors.add(error) }
            } catch (_: KtLintParseException) {
                return null
            }
        }
        return errors
    }

    private fun editorConfigOverrides(
        example: DocumentationExample,
        rule: RuleV2,
    ): List<Pair<EditorConfigProperty<*>, *>> {
        val overrides = mutableListOf<Pair<EditorConfigProperty<*>, *>>()

        // Apply code style from the tab label
        when (example.codeStyle) {
            CodeStyleValue.KTLINT_OFFICIAL -> {
                overrides.add(CODE_STYLE_PROPERTY to CodeStyleValue.KTLINT_OFFICIAL)
            }

            CodeStyleValue.INTELLIJ_IDEA -> {
                overrides.add(CODE_STYLE_PROPERTY to CodeStyleValue.INTELLIJ_IDEA)
            }

            CodeStyleValue.ANDROID_STUDIO -> {
                overrides.add(CODE_STYLE_PROPERTY to CodeStyleValue.ANDROID_STUDIO)
            }

            null -> { /* use default (KTLINT_OFFICIAL) */ }
        }

        // Always enable experimental rules so experimental-rule examples run regardless of default setting
        overrides.add(EXPERIMENTAL_RULES_EXECUTION_PROPERTY to RuleExecution.ENABLED)

        // Explicitly enable the rule itself — required for OnlyWhenEnabledInEditorconfig rules
        overrides.add(rule.ruleId.createRuleExecutionEditorConfigProperty(RuleExecution.ENABLED) to RuleExecution.ENABLED)

        // Apply max_line_length when the example contains the "at the X character on the right X" marker.
        // Also enable the max-line-length rule so that rules using editorConfig.maxLineLength() return
        // the actual value instead of Int.MAX_VALUE (the value returned when the rule is disabled).
        example.maxLineLength?.let {
            overrides.add(MAX_LINE_LENGTH_PROPERTY to it)
            overrides.add(MAX_LINE_LENGTH_RULE_ID.createRuleExecutionEditorConfigProperty(RuleExecution.ENABLED) to RuleExecution.ENABLED)
        }

        return overrides
    }

    companion object {
        private val DOCUMENTATION_DIR: File by lazy { findDocumentationDir() }

        private fun findDocumentationDir(): File {
            val sysProp = System.getProperty("documentation.dir")
            if (sysProp != null) {
                val dir = File(sysProp)
                require(dir.isDirectory) {
                    "System property 'documentation.dir' points to non-existent directory: $sysProp"
                }
                return dir
            }
            // Fallback for IDE runs: traverse up from the working directory to locate documentation/
            var dir = File(System.getProperty("user.dir"))
            repeat(10) {
                val candidate = File(dir, "documentation/snapshot/docs/rules")
                if (candidate.isDirectory) return candidate
                dir = dir.parentFile ?: return@repeat
            }
            error(
                "Cannot find documentation/snapshot/docs/rules. " +
                    "Run via './gradlew :ktlint-ruleset-standard:verifyDocumentationExamples' or " +
                    "set system property 'documentation.dir'.",
            )
        }

        private fun loadAllExamples(): List<DocumentationExample> {
            val markdownFiles =
                listOf(
                    File(DOCUMENTATION_DIR, "standard.md"),
                    File(DOCUMENTATION_DIR, "experimental.md"),
                )
            return markdownFiles.flatMap { file ->
                require(file.exists()) { "Documentation file not found: ${file.absolutePath}" }
                DocumentationExampleExtractor.extractFrom(file)
            }
        }
    }
}
