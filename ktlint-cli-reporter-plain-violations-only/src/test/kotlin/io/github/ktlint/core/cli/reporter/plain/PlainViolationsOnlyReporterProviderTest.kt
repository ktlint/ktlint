package io.github.ktlint.core.cli.reporter.plain

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import java.io.PrintStream
import java.lang.System.out

class PlainViolationsOnlyReporterProviderTest {
    @Test
    fun `Given that a valid color name is provided then the plain reporter provider is created without exception`() {
        val plainReporter = PlainViolationsOnlyReporterProvider().get(out = PrintStream(out, true), emptyMap())

        assertThat(plainReporter).isNotNull
    }
}
