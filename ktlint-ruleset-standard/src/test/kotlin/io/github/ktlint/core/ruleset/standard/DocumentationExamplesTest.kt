package io.github.ktlint.core.ruleset.standard

import io.github.ktlint.core.logger.api.ktlintLogger
import io.github.ktlint.core.rule.engine.api.Code
import io.github.ktlint.core.rule.engine.api.EditorConfigDefaults
import io.github.ktlint.core.rule.engine.api.EditorConfigDefaults.Companion.EMPTY_EDITOR_CONFIG_DEFAULTS
import io.github.ktlint.core.rule.engine.api.EditorConfigOverride
import io.github.ktlint.core.rule.engine.api.EditorConfigOverride.Companion.EMPTY_EDITOR_CONFIG_OVERRIDE
import io.github.ktlint.core.rule.engine.api.KtLintRuleEngine
import io.github.ktlint.core.rule.engine.api.LintError
import io.github.ktlint.core.rule.engine.core.api.AutocorrectDecision
import io.github.ktlint.core.rule.engine.core.api.RuleId
import io.github.ktlint.core.rule.engine.core.api.RuleSetId
import io.github.ktlint.core.rule.engine.core.api.RuleV2
import io.github.ktlint.core.rule.engine.core.api.RuleV2Provider
import io.github.ktlint.core.rule.engine.core.api.editorconfig.CODE_STYLE_PROPERTY
import io.github.ktlint.core.rule.engine.core.api.editorconfig.CodeStyleValue
import io.github.ktlint.core.rule.engine.core.api.editorconfig.EXPERIMENTAL_RULES_EXECUTION_PROPERTY
import io.github.ktlint.core.rule.engine.core.api.editorconfig.EditorConfigProperty
import io.github.ktlint.core.rule.engine.core.api.editorconfig.MAX_LINE_LENGTH_PROPERTY
import io.github.ktlint.core.rule.engine.core.api.editorconfig.RuleExecution
import io.github.ktlint.core.rule.engine.core.api.editorconfig.createRuleExecutionEditorConfigProperty
import io.github.ktlint.core.rule.engine.core.api.editorconfig.createRuleSetExecutionEditorConfigProperty
import io.github.ktlint.core.rule.engine.core.api.propertyTypes
import io.github.ktlint.core.rule.engine.internal.rules.KTLINT_SUPPRESSION_RULE_ID
import io.github.ktlint.core.ruleset.standard.rules.MAX_LINE_LENGTH_RULE_ID
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.DynamicContainer
import org.junit.jupiter.api.DynamicContainer.dynamicContainer
import org.junit.jupiter.api.DynamicNode
import org.junit.jupiter.api.DynamicTest
import org.junit.jupiter.api.DynamicTest.dynamicTest
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestFactory
import java.io.File
import kotlin.collections.filterNot

private val LOGGER = ktlintLogger {}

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
 *
 * Code examples that contain blank lines are split into sub-examples at those blank lines. Each
 * sub-example is validated independently and shown as a child test inside a [DynamicContainer].
 */
class DocumentationExamplesTest {
    private val ruleProviders = StandardRuleSetProvider().getRuleProviders()
    private val ruleProvidersByRuleId: Map<RuleId, RuleV2Provider> by lazy {
        ruleProviders.associateBy { it.ruleId }
    }

    @TestFactory
    fun `Documentation examples per file`(): List<DynamicNode> =
        loadAllExamples()
            .groupBy { it.sourceFile }
            .map { (sourceFile, documentationExamples) ->
                dynamicContainer("Documentation examples in file '$sourceFile' per rule", testsPerRule(documentationExamples))
            }

    @Nested
    inner class `Rules documentation describes all rules from StandardRuleSetProvider` {
        private val experimentalRuleIdsProvided: Set<String>
        private val standardRuleIdsProvided: Set<String>

        // There is no RuleSetProvider for internal rules, so keep a static list here.
        private val internalRuleIdsProvided: Set<String> = setOf(KTLINT_SUPPRESSION_RULE_ID.value)

        init {
            ruleProviders
                .partition { it.createNewRuleInstance() is RuleV2.Experimental }
                .also { (experimentalProviders, standardProviders) ->
                    this.experimentalRuleIdsProvided = experimentalProviders.map { it.ruleId.value }.toSet()
                    this.standardRuleIdsProvided =
                        standardProviders
                            .filterNot { it.ruleId.ruleSetId.value == "internal" }
                            .map { it.ruleId.value }
                            .toSet()
                }
        }

        val standardRuleIdsDocumented = documentedRuleIds("standard.md")
        val experimentalRuleIdsDocumented = documentedRuleIds("experimental.md")

        @Test
        fun `Documentation of standard rules contains all non-experimental rules`() {
            val missingRules = standardRuleIdsProvided - standardRuleIdsDocumented

            assertThat(missingRules)
                .withFailMessage(
                    missingRules.joinToString(prefix = "Standard (non-experimental) rules missing in 'standard.md':") { "\n  * $it" },
                ).isEmpty()
        }

        @Test
        fun `Documentation of experimental rules contains all experimental rules`() {
            val missingRules = experimentalRuleIdsProvided - experimentalRuleIdsDocumented

            assertThat(missingRules)
                .withFailMessage(
                    missingRules.joinToString(prefix = "Standard experimental rules missing in 'experimental.md':") { "\n  * $it" },
                ).isEmpty()
        }

        @Test
        fun `Documentation of standard rules does not contain any unknown rule`() {
            val invalidRules =
                standardRuleIdsDocumented - standardRuleIdsProvided - experimentalRuleIdsProvided - internalRuleIdsProvided

            assertThat(invalidRules)
                .withFailMessage(
                    invalidRules
                        .joinToString(prefix = "Rules found in 'standard.md' that are not provided by the StandardRuleSetProvider:") {
                            "\n  * $it"
                        },
                ).isEmpty()
        }

        @Test
        fun `Documentation of experimental rules does not contain any unknown rule`() {
            val invalidRules =
                experimentalRuleIdsDocumented - standardRuleIdsProvided - experimentalRuleIdsProvided - internalRuleIdsProvided

            assertThat(invalidRules)
                .withFailMessage(
                    invalidRules
                        .joinToString(prefix = "Rules found in 'experimental.md' that are not provided by the StandardRuleSetProvider:") {
                            "\n  * $it"
                        },
                ).isEmpty()
        }

        @Test
        fun `Documentation of standard rules does not contain any experimental rule`() {
            val invalidRules = standardRuleIdsDocumented.intersect(experimentalRuleIdsProvided)

            assertThat(invalidRules)
                .withFailMessage(
                    invalidRules
                        .joinToString(prefix = "Rules found in 'standard.md' that are marked as experimental:") {
                            "\n  * $it"
                        },
                ).isEmpty()
        }

        @Test
        fun `Documentation of experimental rules does not contain any non-experimental rule`() {
            val invalidRules = experimentalRuleIdsDocumented.intersect(standardRuleIdsProvided)

            assertThat(invalidRules)
                .withFailMessage(
                    invalidRules
                        .joinToString(prefix = "Rules found in 'experimental.md' that are marked as non-experimental:") {
                            "\n  * $it"
                        },
                ).isEmpty()
        }
    }

    private fun documentedRuleIds(fileName: String): Set<String> {
        val file = File(DOCUMENTATION_DIR, fileName)
        require(file.exists()) { "Documentation file not found: ${file.absolutePath}" }
        return RULE_ID_LINE
            .findAll(file.readText())
            .map { it.groupValues[1] }
            .toSet()
    }

    private fun testsPerRule(documentationExamples: List<DocumentationExample>): List<DynamicNode> =
        documentationExamples
            .groupBy { it.ruleId }
            .map { (ruleId, documentationExamplesForRuleId) ->
                dynamicContainer(ruleId.value, testsPerDocumentationExampleTabContainer(documentationExamplesForRuleId))
            }

    private fun testsPerDocumentationExampleTabContainer(documentationExamples: List<DocumentationExample>): List<DynamicContainer> =
        documentationExamples
            .groupBy { it.lineNumber }
            .map { (lineNumber, documentationExamplesForTabContainer) ->
                dynamicContainer("Section starting at line $lineNumber", testsPerLintRuleExpectation(documentationExamplesForTabContainer))
            }

    private fun testsPerLintRuleExpectation(documentationExamples: List<DocumentationExample>): List<DynamicContainer> =
        documentationExamples
            .groupBy { it.lintResultExpectation }
            .map { (lintResultExpectation, documentationExamplesForLintResultExpectation) ->
                dynamicContainer(
                    if (lintResultExpectation == LintResultExpectation.NO_VIOLATIONS) {
                        "Well formatted code should not produce a violation"
                    } else {
                        "Code not properly formatted should produce a violation"
                    },
                    testsPerCodeStyle(documentationExamplesForLintResultExpectation),
                )
            }

    private fun testsPerCodeStyle(documentationExamples: List<DocumentationExample>): List<DynamicNode> =
        documentationExamples
            .groupBy { it.codeStyle }
            .flatMap { (_, documentationExamplesForSection) ->
                listOf(nodesFor(documentationExamplesForSection.single()))
            }

    private fun nodesFor(example: DocumentationExample): DynamicNode {
        val testFn =
            if (example.lintResultExpectation == LintResultExpectation.NO_VIOLATIONS) {
                ::allowedTest
            } else {
                ::disallowedTest
            }
        return if (example.subExamples.size == 1) {
            testFn(example, example.subExamples[0], example.codeStyle.name.lowercase())
        } else {
            dynamicContainer(
                example.codeStyle.name.lowercase(),
                example.subExamples.mapIndexed { idx, sub ->
                    testFn(example, sub, "${idx + 1}: ${firstLineOf(sub.code)}")
                },
            )
        }
    }

    private fun firstLineOf(code: String) =
        code
            .lines()
            .first()
            .trim()
            .take(80)

    private fun DocumentationExample.toLongString(subExample: SubExample): String =
        listOfNotNull(
            """
            |${'\n'}
            |------------------------------------
            |Rule           : ${ruleId.value}
            |Source file    : $sourceFile line ${subExample.lineNumber} or click line below
            |                 $DOCUMENTATION_DIR/$sourceFile:${subExample.lineNumber}
            |Code style     : $codeStyle
            |Tab label      : $tabLabel
            |max line length: ${subExample.maxLineLength ?: "N/A"}
            |Code           :
            |------------------------------------
            |${subExample.code}
            |------------------------------------
            |
            """.trimMargin(),
        ).joinToString(separator = "\n")

    private fun allowedTest(
        example: DocumentationExample,
        sub: SubExample,
        name: String,
    ): DynamicTest =
        dynamicTest(name) {
            // Print the example before logging of KtlintRuleEngine starts
            LOGGER.info { example.toLongString(sub) }
            val provider = ruleProvidersByRuleId[example.ruleId] ?: return@dynamicTest
            val (formattedCode, errors) = format(example, sub, provider)
            assertThat(errors)
                .withFailMessage(
                    """
                    |
                    |Rule '${example.ruleId.value}' reported violations while no violations were expected.
                    |
                    |Original code:
                    |${sub.code.prependIndent("    ")}
                    |
                    |Expected code:
                    |${formattedCode.prependIndent("    ")}
                    |
                    |Expected lint errors in disallowed section:
                    |${errors.formatLintErrors()}
                    """.trimMargin(),
                ).isEmpty()
            assertThat(sub.expectedViolations)
                .withFailMessage("Code that is well formatted should not contain any expected violations ${sub.expectedViolations}")
                .isNullOrEmpty()
        }

    private fun List<LintError>.formatLintErrors() = map { ExpectedViolation(it.line, it.col, it.detail, it.ruleId.value) }.format()

    private fun disallowedTest(
        example: DocumentationExample,
        sub: SubExample,
        name: String,
    ): DynamicTest =
        dynamicTest(name) {
            // Print the example before logging of KtlintRuleEngine starts
            LOGGER.info { example.toLongString(sub) }
            val provider = ruleProvidersByRuleId[example.ruleId] ?: return@dynamicTest
            val errors = lintErrors(example, sub, provider)
            LOGGER.info { example.toLongString(sub) }
            val actual = errors.map { ExpectedViolation(it.line, it.col, it.detail, it.ruleId.value) }.sortedWith(VIOLATION_ORDER)
            val expected = sub.expectedViolations.orEmpty().sortedWith(VIOLATION_ORDER)
            assertThat(expected + actual)
                .withFailMessage(
                    "Code example should specify at least one expected violation. If code does not produce a violation, it should not be listed in a 'disallowed' section.",
                ).isNotEmpty
            assertThat(actual)
                .withFailMessage(
                    """
                    |
                    |Rule '${example.ruleId.value}' reported different violations in than expected.
                    |
                    |Code:
                    |${sub.code.prependIndent("    ")}
                    |
                    |Expected violations:
                    |${expected.format()}
                    |Actual violations:
                    |${actual.format()}
                    """.trimMargin(),
                ).isEqualTo(expected)
        }

    private fun List<ExpectedViolation>.format() =
        takeIf { it.isNotEmpty() }
            ?.joinToString(
                prefix = "    // Reports violations below:\n",
                separator = "\n",
                postfix = "\n",
            ) { "    //    line ${it.line}, col ${it.col}: ${it.detail} [${it.ruleId}]" }
            ?: "  <none>"

    private fun lintErrors(
        example: DocumentationExample,
        sub: SubExample,
        provider: RuleV2Provider,
    ): List<LintError> {
        val overrides = editorConfigOverrides(example, sub, provider.createNewRuleInstance())
        val editorConfigOverride: EditorConfigOverride =
            if (overrides.isEmpty()) {
                EMPTY_EDITOR_CONFIG_OVERRIDE
            } else {
                EditorConfigOverride.from(*overrides.toTypedArray())
            }
        val engine =
            KtLintRuleEngine(
                ruleProviders = ruleProviders,
                editorConfigDefaults = editorConfigDefaultsFor(sub, setOf(provider)),
                editorConfigOverride = editorConfigOverride,
            )
        val errors = mutableListOf<LintError>()
        engine.lint(sub.toCodeSnippet()) { error -> errors.add(error) }
        return errors
    }

    private fun SubExample.toCodeSnippet() =
        Code.fromSnippetWithPath(
            content = code,
            // Use a fake path to avoid that the '.editorconfig' of the Ktlint project itself is being picked up.
            // The path is resolved against a filesystem root as "//directory/file" is a (broken) UNC path on Windows.
            virtualPath =
                File
                    .listRoots()
                    .first()
                    .toPath()
                    .resolve("non-existing-directory/snippet.kt"),
        )

    private fun format(
        example: DocumentationExample,
        sub: SubExample,
        provider: RuleV2Provider,
    ): Pair<String, List<LintError>> {
        val overrides = editorConfigOverrides(example, sub, provider.createNewRuleInstance())
        val editorConfigOverride: EditorConfigOverride =
            if (overrides.isEmpty()) {
                EMPTY_EDITOR_CONFIG_OVERRIDE
            } else {
                EditorConfigOverride.from(*overrides.toTypedArray())
            }
        val engine =
            KtLintRuleEngine(
                ruleProviders = setOf(provider),
                editorConfigDefaults = editorConfigDefaultsFor(sub, setOf(provider)),
                editorConfigOverride = editorConfigOverride,
            )
        val errors = mutableListOf<LintError>()
        val formattedCode =
            engine.format(sub.toCodeSnippet()) { error ->
                errors.add(error)
                AutocorrectDecision.ALLOW_AUTOCORRECT
            }
        return Pair(formattedCode, errors)
    }

    private fun editorConfigDefaultsFor(
        sub: SubExample,
        providers: Set<RuleV2Provider>,
    ): EditorConfigDefaults =
        if (sub.editorConfigProperties.isEmpty()) {
            EMPTY_EDITOR_CONFIG_DEFAULTS
        } else {
            val config = sub.editorConfigProperties.entries.joinToString(System.lineSeparator()) { (k, v) -> "$k = $v" }
            EditorConfigDefaults.loadFromString(config, providers.propertyTypes())
        }

    private fun editorConfigOverrides(
        example: DocumentationExample,
        sub: SubExample,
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
        }

        // Always disable standard and experimental rulesets so that example is only processed with rules that are explicitly enabled
        overrides.add(RuleSetId.STANDARD.createRuleSetExecutionEditorConfigProperty() to RuleExecution.DISABLED)
        overrides.add(EXPERIMENTAL_RULES_EXECUTION_PROPERTY to RuleExecution.DISABLED)
        overrides.add(rule.ruleId.createRuleExecutionEditorConfigProperty(RuleExecution.ENABLED) to RuleExecution.ENABLED)

        // Apply max_line_length from the sub-example's own marker (each sub-example may have its own).
        // Also enable the max-line-length rule so that rules using editorConfig.maxLineLength() return
        // the actual value instead of Int.MAX_VALUE (the value returned when the rule is disabled).
        sub.maxLineLength?.let {
            overrides.add(MAX_LINE_LENGTH_PROPERTY to it)
            overrides.add(MAX_LINE_LENGTH_RULE_ID.createRuleExecutionEditorConfigProperty(RuleExecution.ENABLED) to RuleExecution.ENABLED)
        }

        return overrides
    }

    companion object {
        private val VIOLATION_ORDER =
            compareBy<ExpectedViolation>({ it.line }, { it.col }, { it.ruleId }, { it.detail })

        private val RULE_ID_LINE = Regex("^Rule id: `([^`]+)`", RegexOption.MULTILINE)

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
                listOf(File(DOCUMENTATION_DIR, "standard.md"), File(DOCUMENTATION_DIR, "experimental.md"))
            return markdownFiles
                .flatMap { file ->
                    require(file.exists()) { "Documentation file not found: ${file.absolutePath}" }
                    // Order by position in the markdown file, then by code style for examples sharing the same code block
                    DocumentationExampleExtractor
                        .extractFrom(file)
                        .sortedWith(
                            compareBy<DocumentationExample> { example -> example.lineNumber }
                                .thenBy { example -> example.codeStyle.name.lowercase() },
                        )
                }
        }
    }
}
