package io.github.ktlint.core.ruleset.standard.rules

import com.intellij.lang.ASTNode
import io.github.ktlint.core.rule.engine.core.api.ElementType.OPEN_QUOTE
import io.github.ktlint.core.rule.engine.core.api.ElementType.OPERATION_REFERENCE
import io.github.ktlint.core.rule.engine.core.api.ElementType.POSTFIX_EXPRESSION
import io.github.ktlint.core.rule.engine.core.api.ElementType.PREFIX_EXPRESSION
import io.github.ktlint.core.rule.engine.core.api.ElementType.STRING_TEMPLATE
import io.github.ktlint.core.rule.engine.core.api.ElementType.WHITE_SPACE
import io.github.ktlint.core.rule.engine.core.api.RuleId
import io.github.ktlint.core.rule.engine.core.api.SinceKtlint
import io.github.ktlint.core.rule.engine.core.api.SinceKtlint.Status.EXPERIMENTAL
import io.github.ktlint.core.rule.engine.core.api.SinceKtlint.Status.STABLE
import io.github.ktlint.core.rule.engine.core.api.children
import io.github.ktlint.core.rule.engine.core.api.firstChildLeafOrSelf
import io.github.ktlint.core.rule.engine.core.api.isPartOfComment
import io.github.ktlint.core.rule.engine.core.api.isWhiteSpace
import io.github.ktlint.core.rule.engine.core.api.isWhiteSpaceWithNewline
import io.github.ktlint.core.rule.engine.core.api.nextCodeSibling
import io.github.ktlint.core.rule.engine.core.api.parent
import io.github.ktlint.core.rule.engine.core.api.remove
import io.github.ktlint.core.ruleset.standard.StandardRule

/**
 * Ensures there are no spaces around unary operators
 *
 * @see [Kotlin Style Guide](https://kotlinlang.org/docs/reference/coding-conventions.html#horizontal-whitespace)
 */
@SinceKtlint("0.38", EXPERIMENTAL)
@SinceKtlint("0.46", STABLE)
public class SpacingAroundUnaryOperatorRule : StandardRule("unary-op-spacing") {
    override fun beforeVisitChildNodes(node: ASTNode) {
        if (node.elementType == PREFIX_EXPRESSION || node.elementType == POSTFIX_EXPRESSION) {
            node.visitUnaryExpression()
        }
    }

    private fun ASTNode.visitUnaryExpression() {
        children
            .takeUnless {
                // ignore: var a = + /* comment */ 1
                it.containsComment()
            }?.firstOrNull { it.isWhiteSpace }
            ?.takeUnless {
                /*
                 * Allow a newline between a prefix operator and a multiline raw string literal operand to avoid conflict with the
                 * 'string-template-indent' rule:
                 * ```
                 * +
                 *     """
                 *     bar
                 *     """.trimIndent()
                 * ```

                 */
                it.isWhiteSpaceWithNewline && isPrefixOperationOnMultilineStringTemplate()
            }?.takeUnless {
                // Removing the whitespace in "- -1", "+ +1" or "! !foo" results in another operator ("--", "++" or "!!")
                isPrefixOperationOnOperandStartingWithSameOperatorCharacter()
            }?.let { whiteSpace ->
                emit(whiteSpace.startOffset, "Unexpected spacing in ${text.replace("\n", "\\n")}") { whiteSpace.remove(WHITE_SPACE) }
            }
    }

    private fun Sequence<ASTNode>.containsComment(): Boolean = any { it.isPartOfComment }

    private fun ASTNode.isPrefixOperationOnOperandStartingWithSameOperatorCharacter(): Boolean =
        takeIf { it.elementType == PREFIX_EXPRESSION }
            ?.findChildByType(OPERATION_REFERENCE)
            ?.let { operationReference ->
                operationReference.text.last() ==
                    operationReference
                        .nextCodeSibling
                        ?.firstChildLeafOrSelf
                        ?.text
                        ?.firstOrNull()
            }
            ?: false

    private fun ASTNode.isPrefixOperationOnMultilineStringTemplate(): Boolean =
        takeIf { it.elementType == PREFIX_EXPRESSION }
            ?.findChildByType(OPERATION_REFERENCE)
            ?.nextCodeSibling
            ?.firstChildLeafOrSelf
            ?.takeIf { it.elementType == OPEN_QUOTE }
            ?.parent
            ?.takeIf { it.elementType == STRING_TEMPLATE }
            ?.textContains('\n')
            ?: false
}

public val SPACING_AROUND_UNARY_OPERATOR_RULE_ID: RuleId = SpacingAroundUnaryOperatorRule().ruleId
