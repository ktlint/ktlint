package io.github.ktlint.core.cli.reporter.sarif

import io.github.detekt.sarif4k.Run
import io.github.detekt.sarif4k.SarifSerializer
import io.github.ktlint.core.cli.reporter.core.api.KtlintCliError
import io.github.ktlint.core.cli.reporter.core.api.KtlintCliError.Status.FORMAT_IS_AUTOCORRECTED
import io.github.ktlint.core.cli.reporter.core.api.KtlintCliError.Status.LINT_CAN_BE_AUTOCORRECTED
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.condition.EnabledOnOs
import org.junit.jupiter.api.condition.OS
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.PrintStream
import java.net.URI
import kotlin.io.path.Path

class SarifReporterTest {
    private val home = Path(System.getProperty("user.home"))
    private val homeUri = home.toUri().toASCIIString().removeSuffix("/") + "/"

    @Test
    fun `Nested file is resolved against the home directory URI`() {
        val file = home.resolve("proj/src/Main.kt")
        val run = report(file.toString())
        val base = requireNotNull(run.originalURIBaseIDS?.get("%SRCROOT%")?.uri)
        val location = run.artifactLocation()

        assertThat(base).isEqualTo(homeUri)
        assertThat(location.uriBaseID).isEqualTo("%SRCROOT%")
        assertThat(location.uri).isEqualTo("proj/src/Main.kt")
        assertThat(URI(base).resolve(location.uri)).isEqualTo(file.toUri())
    }

    @Test
    fun `Special characters are encoded once`() {
        val file = home.resolve("my app/Report#1%.kt")
        val run = report(file.toString())
        val base = requireNotNull(run.originalURIBaseIDS?.get("%SRCROOT%")?.uri)
        val location = run.artifactLocation()

        assertThat(location.uri).isEqualTo("my%20app/Report%231%25.kt")
        assertThat(URI(base).resolve(location.uri)).isEqualTo(file.toUri())
    }

    @Test
    fun `Relative path stays relative`() {
        val location = report(Path("src", "my app", "Main.kt").toString()).artifactLocation()
        assertThat(location.uri).isEqualTo("src/my%20app/Main.kt")
        assertThat(location.uriBaseID).isNull()
    }

    @Test
    fun `Standard input is encoded as a URI reference`() {
        val location = report("<stdin>").artifactLocation()
        assertThat(location.uri).isEqualTo("%3Cstdin%3E")
        assertThat(location.uriBaseID).isNull()
    }

    @Test
    fun `File outside the home directory has an absolute URI without a base`() {
        val file = home.resolveSibling("ktlint-other/Main.kt")
        val location = report(file.toString()).artifactLocation()

        assertThat(location.uri).isEqualTo(file.toUri().toASCIIString())
        assertThat(location.uriBaseID).isNull()
    }

    @Test
    fun `First segment resembling a URI scheme stays relative`() {
        assertThat(report("foo:bar/Main.kt").artifactLocation().uri).isEqualTo("./foo:bar/Main.kt")
    }

    @Test
    fun `First segment with a colon after a leading digit stays relative`() {
        assertThat(report("1a:b/Main.kt").artifactLocation().uri).isEqualTo("./1a:b/Main.kt")
    }

    @Test
    @EnabledOnOs(OS.WINDOWS)
    fun `File on another drive has an absolute URI without a base`() {
        val drive = if (home.startsWith("D:/")) "C:/" else "D:/"
        val file = Path(drive, "repo", "Main.kt")
        val location = report(file.toString()).artifactLocation()

        assertThat(location.uri).isEqualTo(file.toUri().toASCIIString())
        assertThat(location.uriBaseID).isNull()
    }

    private fun report(file: String): Run {
        val out = ByteArrayOutputStream()
        val reporter = SarifReporter(PrintStream(out))
        reporter.beforeAll()
        reporter.onLintError(file, KtlintCliError(1, 1, "rule-1", "detail", LINT_CAN_BE_AUTOCORRECTED))
        reporter.afterAll()
        return SarifSerializer.fromJson(out.toString()).runs.single()
    }

    private fun Run.artifactLocation() =
        requireNotNull(
            results
                ?.single()
                ?.locations
                ?.single()
                ?.physicalLocation
                ?.artifactLocation,
        )

    @Test
    fun testReportGeneration() {
        val workingDirectory = home.toString()
        val out = ByteArrayOutputStream()
        val reporter = SarifReporter(PrintStream(out))
        reporter.beforeAll()
        reporter.onLintError(
            "$workingDirectory/one-fixed-and-one-not.kt",
            KtlintCliError(1, 1, "rule-1", "<\"&'>", LINT_CAN_BE_AUTOCORRECTED),
        )
        reporter.onLintError(
            "$workingDirectory/one-fixed-and-one-not.kt",
            KtlintCliError(2, 1, "rule-2", "And if you see my friend", FORMAT_IS_AUTOCORRECTED),
        )
        reporter.onLintError(
            "$workingDirectory/two-not-fixed.kt",
            KtlintCliError(1, 10, "rule-1", "I thought I would again", LINT_CAN_BE_AUTOCORRECTED),
        )
        reporter.onLintError(
            "$workingDirectory/two-not-fixed.kt",
            KtlintCliError(2, 20, "rule-2", "A single thin straight line", LINT_CAN_BE_AUTOCORRECTED),
        )
        reporter.onLintError(
            "$workingDirectory/all-corrected.kt",
            KtlintCliError(1, 1, "rule-1", "I thought we had more time", FORMAT_IS_AUTOCORRECTED),
        )
        reporter.afterAll()

        val actual = String(out.toByteArray()).replace("\\s".toRegex(), "")
        val expected =
            File(javaClass.getResource("/relative-path.sarif").path)
                .readText()
                .replace("{WORKING_DIR_URI}", homeUri)
                .replace("\\s".toRegex(), "")
        assertThat(actual).isEqualTo(expected)
    }
}
