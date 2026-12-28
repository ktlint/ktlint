package io.github.ktlint.core.cli.reporter.plain

import io.github.ktlint.core.cli.reporter.core.api.ReporterProviderV2
import java.io.PrintStream

public class PlainViolationsOnlyReporterProvider : ReporterProviderV2<PlainViolationsOnlyReporter> {
    override val id: String = "plain-violations-only"

    override fun get(
        out: PrintStream,
        opt: Map<String, String>,
    ): PlainViolationsOnlyReporter = PlainViolationsOnlyReporter(out)
}
