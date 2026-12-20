package io.github.ktlint.core.ruleset.standard.rules

import com.intellij.lang.ASTNode
import io.github.ktlint.core.rule.engine.core.api.ElementType.CALL_EXPRESSION
import io.github.ktlint.core.rule.engine.core.api.ElementType.COMMA
import io.github.ktlint.core.rule.engine.core.api.ElementType.LPAR
import io.github.ktlint.core.rule.engine.core.api.ElementType.RPAR
import io.github.ktlint.core.rule.engine.core.api.ElementType.VALUE_ARGUMENT
import io.github.ktlint.core.rule.engine.core.api.ElementType.VALUE_ARGUMENT_LIST
import io.github.ktlint.core.rule.engine.core.api.RuleId
import io.github.ktlint.core.rule.engine.core.api.RuleV2
import io.github.ktlint.core.rule.engine.core.api.SinceKtlint
import io.github.ktlint.core.rule.engine.core.api.SinceKtlint.Status.EXPERIMENTAL
import io.github.ktlint.core.rule.engine.core.api.children
import io.github.ktlint.core.rule.engine.core.api.editorconfig.EditorConfig
import io.github.ktlint.core.rule.engine.core.api.editorconfig.MAX_LINE_LENGTH_PROPERTY
import io.github.ktlint.core.rule.engine.core.api.isPartOfComment
import io.github.ktlint.core.rule.engine.core.api.isWhiteSpaceWithNewline
import io.github.ktlint.core.rule.engine.core.api.nextLeaf
import io.github.ktlint.core.rule.engine.core.api.nextSibling
import io.github.ktlint.core.rule.engine.core.api.parent
import io.github.ktlint.core.rule.engine.core.api.prevLeaf
import io.github.ktlint.core.rule.engine.core.api.prevSibling
import io.github.ktlint.core.rule.engine.core.api.remove
import io.github.ktlint.core.rule.engine.core.api.replaceTextWith
import io.github.ktlint.core.ruleset.standard.StandardRule
import io.github.ktlint.core.ruleset.standard.rules.ArgumentListWrappingRule.Companion.IGNORE_WHEN_PARAMETER_COUNT_GREATER_OR_EQUAL_THAN_PROPERTY

/**
 * Joins the argument list of a call expression to a single line when
 * - every argument is written on a single line,
 * - the argument list contains no comments, and
 * - the joined call fits within the maximum line length.
 * The trailing comma, if any, is removed. A trailing lambda outside the parentheses is not part of the argument list.
 */
@SinceKtlint("2.1", EXPERIMENTAL)
public class ArgumentListJoiningRule :
    StandardRule(
        id = "argument-list-joining",
        usesEditorConfigProperties =
            setOf(
                IGNORE_WHEN_PARAMETER_COUNT_GREATER_OR_EQUAL_THAN_PROPERTY,
                MAX_LINE_LENGTH_PROPERTY,
            ),
    ),
    RuleV2.Experimental {
    private var maxLineLength = MAX_LINE_LENGTH_PROPERTY.defaultValue
    private var ignoreWhenParameterCountGreaterOrEqualThan = IGNORE_WHEN_PARAMETER_COUNT_GREATER_OR_EQUAL_THAN_PROPERTY.defaultValue

    override fun beforeFirstNode(editorConfig: EditorConfig) {
        maxLineLength = editorConfig.maxLineLength()
        ignoreWhenParameterCountGreaterOrEqualThan = editorConfig[IGNORE_WHEN_PARAMETER_COUNT_GREATER_OR_EQUAL_THAN_PROPERTY]
    }

    override fun beforeVisitChildNodes(node: ASTNode) {
        if (node.elementType == VALUE_ARGUMENT_LIST && node.parent?.elementType == CALL_EXPRESSION && node.canBeJoined()) {
            emit(node.startOffset, "Argument list can be written on a single line") { rewriteToSingleLine(node) }
        }
    }

    private fun ASTNode.canBeJoined(): Boolean {
        val arguments = children.filter { it.elementType == VALUE_ARGUMENT }.toList()
        return arguments.isNotEmpty() &&
            textContains('\n') &&
            arguments.size < ignoreWhenParameterCountGreaterOrEqualThan &&
            arguments.none { it.textContains('\n') } &&
            !containsComment() &&
            joinedLineLength(arguments) <= maxLineLength
    }

    private fun ASTNode.containsComment(): Boolean = children.any { it.isPartOfComment || it.containsComment() }

    private fun ASTNode.joinedLineLength(arguments: List<ASTNode>): Int {
        val before = lengthBeforeOnSameLine()
        val after = lengthAfterOnSameLine()
        return before + 1 + arguments.joinToString(", ") { it.text }.length + 1 + after
    }

    private fun ASTNode.lengthBeforeOnSameLine(): Int {
        var length = 0
        var leaf = prevLeaf
        while (leaf != null) {
            val newlineIndex = leaf.text.lastIndexOf('\n')
            if (newlineIndex >= 0) {
                length += leaf.textLength - newlineIndex - 1
                break
            }
            length += leaf.textLength
            leaf = leaf.prevLeaf
        }
        return length
    }

    private fun ASTNode.lengthAfterOnSameLine(): Int {
        var length = 0
        var leaf = lastChildNode.nextLeaf
        while (leaf != null) {
            val newlineIndex = leaf.text.indexOf('\n')
            if (newlineIndex >= 0) {
                length += newlineIndex
                break
            }
            length += leaf.textLength
            leaf = leaf.nextLeaf
        }
        return length
    }

    private fun rewriteToSingleLine(argumentList: ASTNode) {
        argumentList
            .children
            .toList()
            .forEach { child ->
                val next = child.nextSibling
                when {
                    child.elementType == COMMA && next?.skipWhiteSpace()?.elementType == RPAR -> {
                        child.remove()
                    }

                    child.isWhiteSpaceWithNewline &&
                        (child.prevSibling?.elementType == LPAR || next?.elementType == RPAR || next?.elementType == COMMA) -> {
                        child.remove()
                    }

                    child.isWhiteSpaceWithNewline -> {
                        child.replaceTextWith(" ")
                    }
                }
            }
    }

    private fun ASTNode.skipWhiteSpace(): ASTNode? = if (isWhiteSpaceWithNewline) treeNext else this
}

public val ARGUMENT_LIST_JOINING_RULE_ID: RuleId = ArgumentListJoiningRule().ruleId
