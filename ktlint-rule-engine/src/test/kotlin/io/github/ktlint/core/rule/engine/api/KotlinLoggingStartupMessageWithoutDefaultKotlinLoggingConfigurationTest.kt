package io.github.ktlint.core.rule.engine.api

import io.github.ktlint.core.ruleset.standard.StandardRuleSetProvider
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import java.io.ByteArrayOutputStream
import java.io.PrintStream

class KotlinLoggingStartupMessageWithoutDefaultKotlinLoggingConfigurationTest {
    @Test
    fun `Given an API consumer which uses the KtlintRuleEngine then do not print the kotlin-logging startup message`() {
        val originalOut = System.out
        val stdout = ByteArrayOutputStream()
        System.setOut(PrintStream(stdout, true))
        try {
            KtLintRuleEngine(
                ruleProviders = StandardRuleSetProvider().getRuleProviders(),
            ).lint(Code.fromSnippet("var foo = 42"))
        } finally {
            System.setOut(originalOut)
        }

        // When the first logger is initialized by Ktlint, the KotlinLogging Configuration disables the startup message.
        assertThat(stdout.toString()).doesNotContain("kotlin-logging: initializing")
    }
}
