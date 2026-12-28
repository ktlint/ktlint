package io.github.ktlint.core.cli.reporter.plain

import io.github.ktlint.core.cli.reporter.core.api.KtlintCliError
import io.github.ktlint.core.cli.reporter.core.api.KtlintCliError.Status.FORMAT_IS_AUTOCORRECTED
import io.github.ktlint.core.cli.reporter.core.api.KtlintCliError.Status.KOTLIN_PARSE_EXCEPTION
import io.github.ktlint.core.cli.reporter.core.api.KtlintCliError.Status.LINT_CAN_BE_AUTOCORRECTED
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import java.io.ByteArrayOutputStream
import java.io.PrintStream

class PlainViolationsOnlyReporterTest {
    @Test
    fun `Report normal rule violations`() {
        val out = ByteArrayOutputStream()
        val reporter = PlainViolationsOnlyReporter(PrintStream(out, true))
        reporter.onLintError(
            "file-1.kt",
            @Suppress("ktlint:standard:argument-list-wrapping")
            KtlintCliError(1, 1, "rule-1", "description-error-at-position-1:1", LINT_CAN_BE_AUTOCORRECTED),
        )
        reporter.onLintError(
            "file-1.kt",
            @Suppress("ktlint:standard:argument-list-wrapping")
            KtlintCliError(2, 1, "rule-2", "description-error-at-position-2:1", FORMAT_IS_AUTOCORRECTED),
        )

        reporter.onLintError(
            "file-2.kt",
            @Suppress("ktlint:standard:argument-list-wrapping")
            KtlintCliError(1, 10, "rule-1", "description-error-at-position-1:10", LINT_CAN_BE_AUTOCORRECTED),
        )
        reporter.onLintError(
            "file-2.kt",
            @Suppress("ktlint:standard:argument-list-wrapping")
            KtlintCliError(2, 20, "rule-2", "description-error-at-position-2:20", LINT_CAN_BE_AUTOCORRECTED),
        )

        reporter.onLintError(
            "file-3.kt",
            @Suppress("ktlint:standard:argument-list-wrapping")
            KtlintCliError(1, 1, "rule-1", "description-error-at-position-1:1", FORMAT_IS_AUTOCORRECTED),
        )

        reporter.afterAll()

        assertThat(String(out.toByteArray())).isEqualTo(
            """
            |file-1.kt:1:1: description-error-at-position-1:1 (rule-1)
            |file-2.kt:1:10: description-error-at-position-1:10 (rule-1)
            |file-2.kt:2:20: description-error-at-position-2:20 (rule-2)
            |
            """.trimMargin().replace("\n", System.lineSeparator()),
        )
    }

    @Test
    fun `Report other violations`() {
        val out = ByteArrayOutputStream()
        val reporter = PlainViolationsOnlyReporter(PrintStream(out, true))
        @Suppress("ktlint:standard:max-line-length")
        reporter.onLintError(
            "file-1.kt",
            KtlintCliError(18, 51, "", "Not a valid Kotlin file (18:51 unexpected tokens (use ';' to separate expressions on the same line)) (cannot be auto-corrected) ()", KOTLIN_PARSE_EXCEPTION),
        )
        @Suppress("ktlint:standard:max-line-length")
        reporter.onLintError(
            "file-2.kt",
            KtlintCliError(18, 51, "", "Not a valid Kotlin file (18:51 unexpected tokens (use ';' to separate expressions on the same line)) (cannot be auto-corrected) ()", KOTLIN_PARSE_EXCEPTION),
        )
        @Suppress("ktlint:standard:argument-list-wrapping")
        reporter.onLintError("file-3.kt", KtlintCliError(18, 51, "", "Something else", LINT_CAN_BE_AUTOCORRECTED))
        reporter.afterAll()

        assertThat(String(out.toByteArray())).isEqualTo(
            """
            |file-1.kt:18:51: Not a valid Kotlin file (18:51 unexpected tokens (use ';' to separate expressions on the same line)) (cannot be auto-corrected) () ()
            |file-2.kt:18:51: Not a valid Kotlin file (18:51 unexpected tokens (use ';' to separate expressions on the same line)) (cannot be auto-corrected) () ()
            |file-3.kt:18:51: Something else ()
            |
            """.trimMargin().replace("\n", System.lineSeparator()),
        )
    }
}
