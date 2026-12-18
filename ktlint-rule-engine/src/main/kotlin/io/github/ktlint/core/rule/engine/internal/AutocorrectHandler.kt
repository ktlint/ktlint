package io.github.ktlint.core.rule.engine.internal

import io.github.ktlint.core.rule.engine.api.LintError
import io.github.ktlint.core.rule.engine.core.api.AutocorrectDecision
import io.github.ktlint.core.rule.engine.core.api.AutocorrectDecision.NO_AUTOCORRECT

/**
 * Handler which determines whether autocorrect should be enabled or disabled for the given offset.
 */
internal sealed interface AutocorrectHandler {
    fun autocorrectDecision(lintError: LintError): AutocorrectDecision
}

/**
 * Invokes the [onLint] is for every [LintError], and returns the [NO_AUTOCORRECT] decision.
 */
internal class LintAutocorrectHandler(
    private val onLint: (LintError) -> Unit,
) : AutocorrectHandler {
    override fun autocorrectDecision(lintError: LintError): AutocorrectDecision {
        onLint(lintError)
        return NO_AUTOCORRECT
    }
}

/**
 * Initially, invokes the [onAutocorrect] is for every [LintError], and let API Consumer determine the [AutocorrectDecision]. When [swallowLintErrorsThatCannotBeAutocorrected] has been called, an error which cannot be autocorrected is no longer being forwarded to the [onAutocorrect] but directly answered with [NO_AUTOCORRECT].
 */
internal class FormatAutocorrectHandler(
    private val onAutocorrect: (LintError) -> AutocorrectDecision,
) : AutocorrectHandler {
    var swallowLintErrorThatCannotBeAutocorrected = false

    override fun autocorrectDecision(lintError: LintError) =
        if (swallowLintErrorThatCannotBeAutocorrected && !lintError.canBeAutoCorrected) {
            NO_AUTOCORRECT
        } else {
            onAutocorrect(lintError)
        }

    fun swallowLintErrorsThatCannotBeAutocorrected() {
        swallowLintErrorThatCannotBeAutocorrected = true
    }
}
