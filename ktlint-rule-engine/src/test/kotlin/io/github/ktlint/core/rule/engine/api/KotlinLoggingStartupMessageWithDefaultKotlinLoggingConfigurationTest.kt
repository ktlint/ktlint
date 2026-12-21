package io.github.ktlint.core.rule.engine.api

import io.github.ktlint.core.logger.api.ktlintLogger
import io.github.ktlint.core.ruleset.standard.StandardRuleSetProvider
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import java.io.ByteArrayOutputStream
import java.io.PrintStream

private val LOGGER =
    ktlintLogger(
        kotlinLoggingConfigurationModifier = { /* disable the Ktlint override of the default KotlinLogging configuration */ },
    ) { }

class KotlinLoggingStartupMessageWithDefaultKotlinLoggingConfigurationTest {
    @Test
    fun `Given that a log message is printed before an API consumer uses the KtlintRuleEngine then do print the kotlin-logging startup message`() {
        val originalOut = System.out
        val stdout = ByteArrayOutputStream()
        System.setOut(PrintStream(stdout, true))
        try {
            LOGGER.info {
                """
                The logger from the test class is invoked before KtlintRuleEngine is invoked. By doing so, the KotlinLogging has already
                been initialized.
                """.trimIndent()
            }
            KtLintRuleEngine(
                ruleProviders = StandardRuleSetProvider().getRuleProviders(),
            ).lint(Code.fromSnippet("var foo"))
        } finally {
            System.setOut(originalOut)
        }

        // As the KotlinLogging has been initialized with default KotlinLogging configuration, it should print the startup message
        assertThat(stdout.toString()).startsWith("kotlin-logging: initializing")
    }
}
