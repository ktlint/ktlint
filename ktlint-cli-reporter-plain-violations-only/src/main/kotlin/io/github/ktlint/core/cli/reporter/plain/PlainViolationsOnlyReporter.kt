package io.github.ktlint.core.cli.reporter.plain

import io.github.ktlint.core.cli.reporter.core.api.KtlintCliError
import io.github.ktlint.core.cli.reporter.core.api.KtlintCliError.Status.FORMAT_IS_AUTOCORRECTED
import io.github.ktlint.core.cli.reporter.core.api.ReporterV2
import java.io.PrintStream

/**
 * Reports [KtlintCliError]s which have not been autocorrected of the violations found.
 */
public class PlainViolationsOnlyReporter(
    private val out: PrintStream,
) : ReporterV2 {
    override fun onLintError(
        file: String,
        ktlintCliError: KtlintCliError,
    ) {
        if (ktlintCliError.status != FORMAT_IS_AUTOCORRECTED) {
            ktlintCliError.printError(file)
        }
    }

    private fun KtlintCliError.printError(file: String) {
        out.println("$file:$line:$col: $detail ($ruleId)")
    }
}
