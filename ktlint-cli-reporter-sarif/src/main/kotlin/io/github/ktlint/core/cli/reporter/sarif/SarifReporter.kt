package io.github.ktlint.core.cli.reporter.sarif

import io.github.detekt.sarif4k.ArtifactLocation
import io.github.detekt.sarif4k.Level
import io.github.detekt.sarif4k.Location
import io.github.detekt.sarif4k.Message
import io.github.detekt.sarif4k.PhysicalLocation
import io.github.detekt.sarif4k.Region
import io.github.detekt.sarif4k.Result
import io.github.detekt.sarif4k.Run
import io.github.detekt.sarif4k.SarifSchema210
import io.github.detekt.sarif4k.SarifSerializer
import io.github.detekt.sarif4k.Tool
import io.github.detekt.sarif4k.ToolComponent
import io.github.detekt.sarif4k.Version
import io.github.ktlint.core.cli.reporter.core.api.KtlintCliError
import io.github.ktlint.core.cli.reporter.core.api.ReporterV2
import io.github.ktlint.core.cli.reporter.core.api.ktlintVersion
import java.io.PrintStream
import java.net.URI
import java.nio.file.InvalidPathException
import java.nio.file.Path
import kotlin.io.path.Path
import kotlin.io.path.invariantSeparatorsPathString

private const val SRCROOT = "%SRCROOT%"

public class SarifReporter(
    private val out: PrintStream,
) : ReporterV2 {
    private val results: MutableList<Result> = mutableListOf()
    private var workingDirectory: Path? = null

    override fun beforeAll() {
        workingDirectory = System.getProperty("user.home")?.let(::pathOrNull)?.normalize()
    }

    override fun onLintError(
        file: String,
        ktlintCliError: KtlintCliError,
    ) {
        results.add(
            Result(
                ruleID = ktlintCliError.ruleId,
                level = Level.Error,
                locations =
                    listOf(
                        Location(
                            physicalLocation =
                                PhysicalLocation(
                                    region = Region(startLine = ktlintCliError.line.toLong(), startColumn = ktlintCliError.col.toLong()),
                                    artifactLocation = artifactLocation(file),
                                ),
                        ),
                    ),
                message = Message(text = ktlintCliError.detail),
            ),
        )
    }

    private fun artifactLocation(file: String): ArtifactLocation {
        val base = workingDirectory
        val path = pathOrNull(file)
        return when {
            path == null || !path.isAbsolute -> {
                ArtifactLocation(uri = relativeUri(path?.invariantSeparatorsPathString ?: file))
            }

            base != null && path.normalize().startsWith(base) -> {
                ArtifactLocation(uri = relativeUri(base.relativize(path).invariantSeparatorsPathString), uriBaseID = SRCROOT)
            }

            else -> {
                ArtifactLocation(uri = path.toUri().toASCIIString())
            }
        }
    }

    private fun pathOrNull(value: String): Path? =
        try {
            Path(value)
        } catch (_: InvalidPathException) {
            null
        }

    private fun relativeUri(path: String): String {
        // A colon in the first segment would introduce a URI scheme (RFC 3986, section 4.2).
        val reference = if (':' in path.substringBefore('/')) "./$path" else path
        return URI(null, null, reference, null).toASCIIString()
    }

    override fun afterAll() {
        val version = ktlintVersion(SarifReporter::class.java)
        val sarifSchema210 =
            SarifSchema210(
                schema = "https://raw.githubusercontent.com/oasis-tcs/sarif-spec/master/Schemata/sarif-schema-2.1.0.json",
                version = Version.The210,
                runs =
                    listOf(
                        Run(
                            tool =
                                Tool(
                                    driver =
                                        ToolComponent(
                                            downloadURI = "https://github.com/ktlint/ktlint/releases/tag/$version",
                                            fullName = "ktlint",
                                            informationURI = "https://github.com/ktlint/ktlint/",
                                            language = "en",
                                            name = "ktlint",
                                            rules = listOf(),
                                            organization = "ktlint",
                                            semanticVersion = version,
                                            version = version,
                                        ),
                                ),
                            originalURIBaseIDS =
                                workingDirectory?.let {
                                    val uri = it.toUri().toASCIIString().removeSuffix("/") + "/"
                                    mapOf(SRCROOT to ArtifactLocation(uri = uri))
                                },
                            results = results,
                        ),
                    ),
            )
        out.println(SarifSerializer.toJson(sarifSchema210))
    }
}
