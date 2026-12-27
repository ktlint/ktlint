package io.github.ktlint.core.ruleset.standard.rules

import com.intellij.lang.ASTNode
import io.github.ktlint.core.rule.engine.core.api.ElementType.BINARY_EXPRESSION
import io.github.ktlint.core.rule.engine.core.api.ElementType.ELVIS
import io.github.ktlint.core.rule.engine.core.api.ElementType.LONG_STRING_TEMPLATE_ENTRY
import io.github.ktlint.core.rule.engine.core.api.ElementType.OPERATION_REFERENCE
import io.github.ktlint.core.rule.engine.core.api.ElementType.RETURN
import io.github.ktlint.core.rule.engine.core.api.ElementType.THROW
import io.github.ktlint.core.rule.engine.core.api.IndentConfig
import io.github.ktlint.core.rule.engine.core.api.RuleId
import io.github.ktlint.core.rule.engine.core.api.RuleV2
import io.github.ktlint.core.rule.engine.core.api.SinceKtlint
import io.github.ktlint.core.rule.engine.core.api.SinceKtlint.Status.EXPERIMENTAL
import io.github.ktlint.core.rule.engine.core.api.editorconfig.EditorConfig
import io.github.ktlint.core.rule.engine.core.api.editorconfig.INDENT_SIZE_PROPERTY
import io.github.ktlint.core.rule.engine.core.api.editorconfig.INDENT_STYLE_PROPERTY
import io.github.ktlint.core.rule.engine.core.api.isPartOf
import io.github.ktlint.core.rule.engine.core.api.isPartOfComment
import io.github.ktlint.core.rule.engine.core.api.isWhiteSpaceWithNewline
import io.github.ktlint.core.rule.engine.core.api.isWhiteSpaceWithoutNewline
import io.github.ktlint.core.rule.engine.core.api.noNewLineInClosedRange
import io.github.ktlint.core.rule.engine.core.api.parent
import io.github.ktlint.core.rule.engine.core.api.prevLeaf
import io.github.ktlint.core.rule.engine.core.api.upsertWhitespaceBeforeMe
import io.github.ktlint.core.ruleset.standard.StandardRule

/**
 * Wraps each elvis operator of a chain of elvis operators to a separate line, regardless of the maximum line length, when
 * - two or more elvis operators of that chain are on the same line, or
 * - at least one, but not all, elvis operators of that chain are wrapped already.
 *
 * The elvis operators in the value of a `return` or `throw` operand, like `a ?: return b ?: c`, are part of the chain as well.
 *
 * An expression with a single elvis operator is never changed. The setting `ij_kotlin_wrap_elvis_expressions` is ignored.
 */
@SinceKtlint("2.1", EXPERIMENTAL)
public class ElvisChainWrappingRule :
    StandardRule(id = "elvis-chain-wrapping", usesEditorConfigProperties = setOf(INDENT_SIZE_PROPERTY, INDENT_STYLE_PROPERTY)),
    RuleV2.Experimental,
    RuleV2.OfficialCodeStyle {
    private var indentConfig = IndentConfig.DEFAULT_INDENT_CONFIG

    override fun beforeFirstNode(editorConfig: EditorConfig) {
        indentConfig =
            IndentConfig(indentStyle = editorConfig[INDENT_STYLE_PROPERTY], tabWidth = editorConfig[INDENT_SIZE_PROPERTY])
    }

    override fun beforeVisitChildNodes(node: ASTNode) {
        node
            .takeIf { it.isRootOfElvisChain() }
            ?.takeUnless {
                // Avoid creating a multiline string template which is harder to read
                it.isPartOfStringTemplate()
            }?.visitElvisChain()
    }

    private fun ASTNode.isRootOfElvisChain() =
        isElvisExpression() &&
            parent
                ?.let { if (it.isReturnOrThrow()) it.parent else it }
                ?.isElvisExpression() != true

    private fun ASTNode.isReturnOrThrow() = elementType == RETURN || elementType == THROW

    private fun ASTNode.isElvisExpression() = elementType == BINARY_EXPRESSION && elvisOperatorOrNull() != null

    private fun ASTNode.elvisOperatorOrNull() =
        findChildByType(OPERATION_REFERENCE)
            ?.takeIf { it.firstChildNode.elementType == ELVIS }

    private fun ASTNode.isPartOfStringTemplate() = isPartOf(LONG_STRING_TEMPLATE_ENTRY)

    private fun ASTNode.visitElvisChain() {
        elvisOperatorsInChain()
            .takeIf { it.size > 1 }
            ?.takeIf { it.shouldWrapElvisOperators() }
            ?.filterNot { it.isWrapped() }
            ?.forEach { elvisOperator ->
                emit(elvisOperator.startOffset, "Newline expected before '?:' in a chain of elvis operators") {
                    // Elvis operators after a `return` or `throw` are indented relative to that `return` or `throw`
                    elvisOperator.upsertWhitespaceBeforeMe(indentConfig.childIndentOf(elvisOperator.parent!!))
                }
            }
    }

    /**
     * The elvis operator is left-associative. So `a ?: b ?: c` is parsed as `(a ?: b) ?: c`, and the root contains the last operator.
     * A `return` or `throw` takes the remainder of the chain as its value. So `a ?: return b ?: c` is parsed as `a ?: (return (b ?: c))`.
     */
    private fun ASTNode.elvisOperatorsInChain(): List<ASTNode> =
        elvisOperatorOrNull()
            ?.let { elvisOperator ->
                firstChildNode.elvisOperatorsInChain() +
                    elvisOperator +
                    lastChildNode
                        .takeIf { it.isReturnOrThrow() }
                        ?.lastChildNode
                        ?.elvisOperatorsInChain()
                        .orEmpty()
            }.orEmpty()

    private fun List<ASTNode>.shouldWrapElvisOperators() = anyOnSameLine() || any { it.isWrapped() }

    private fun List<ASTNode>.anyOnSameLine() = zipWithNext().any { (current, next) -> noNewLineInClosedRange(current, next) }

    /**
     * The elvis operator is also wrapped when only a comment precedes it on the line.
     */
    private fun ASTNode.isWrapped() = prevLeaf { !it.isWhiteSpaceWithoutNewline && !it.isPartOfComment }.isWhiteSpaceWithNewline
}

public val ELVIS_CHAIN_WRAPPING_RULE_ID: RuleId = ElvisChainWrappingRule().ruleId
