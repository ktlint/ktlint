package io.github.ktlint.core.ruleset.standard.rules

import com.intellij.lang.ASTNode
import io.github.ktlint.core.rule.engine.core.api.ElementType.CALL_EXPRESSION
import io.github.ktlint.core.rule.engine.core.api.ElementType.COMMA
import io.github.ktlint.core.rule.engine.core.api.ElementType.DOT
import io.github.ktlint.core.rule.engine.core.api.ElementType.DOT_QUALIFIED_EXPRESSION
import io.github.ktlint.core.rule.engine.core.api.ElementType.EQ
import io.github.ktlint.core.rule.engine.core.api.ElementType.EXCLEXCL
import io.github.ktlint.core.rule.engine.core.api.ElementType.LPAR
import io.github.ktlint.core.rule.engine.core.api.ElementType.POSTFIX_EXPRESSION
import io.github.ktlint.core.rule.engine.core.api.ElementType.RPAR
import io.github.ktlint.core.rule.engine.core.api.ElementType.SAFE_ACCESS
import io.github.ktlint.core.rule.engine.core.api.ElementType.SAFE_ACCESS_EXPRESSION
import io.github.ktlint.core.rule.engine.core.api.ElementType.VALUE_ARGUMENT
import io.github.ktlint.core.rule.engine.core.api.ElementType.VALUE_ARGUMENT_LIST
import io.github.ktlint.core.rule.engine.core.api.IndentConfig
import io.github.ktlint.core.rule.engine.core.api.RuleId
import io.github.ktlint.core.rule.engine.core.api.RuleV2
import io.github.ktlint.core.rule.engine.core.api.SinceKtlint
import io.github.ktlint.core.rule.engine.core.api.SinceKtlint.Status.EXPERIMENTAL
import io.github.ktlint.core.rule.engine.core.api.children
import io.github.ktlint.core.rule.engine.core.api.editorconfig.EditorConfig
import io.github.ktlint.core.rule.engine.core.api.editorconfig.INDENT_SIZE_PROPERTY
import io.github.ktlint.core.rule.engine.core.api.editorconfig.INDENT_STYLE_PROPERTY
import io.github.ktlint.core.rule.engine.core.api.editorconfig.MAX_LINE_LENGTH_PROPERTY
import io.github.ktlint.core.rule.engine.core.api.firstChildLeafOrSelf
import io.github.ktlint.core.rule.engine.core.api.isPartOfComment
import io.github.ktlint.core.rule.engine.core.api.isWhiteSpaceWithNewline
import io.github.ktlint.core.rule.engine.core.api.nextLeaf
import io.github.ktlint.core.rule.engine.core.api.nextSibling
import io.github.ktlint.core.rule.engine.core.api.parent
import io.github.ktlint.core.rule.engine.core.api.prevLeaf
import io.github.ktlint.core.rule.engine.core.api.prevSibling
import io.github.ktlint.core.rule.engine.core.api.remove
import io.github.ktlint.core.rule.engine.core.api.replaceTextWith
import io.github.ktlint.core.rule.engine.core.api.upsertWhitespaceBeforeMe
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
                INDENT_SIZE_PROPERTY,
                INDENT_STYLE_PROPERTY,
                MAX_LINE_LENGTH_PROPERTY,
            ),
    ),
    RuleV2.Experimental {
    private var indentConfig = IndentConfig.DEFAULT_INDENT_CONFIG
    private var maxLineLength = MAX_LINE_LENGTH_PROPERTY.defaultValue
    private var ignoreWhenParameterCountGreaterOrEqualThan = IGNORE_WHEN_PARAMETER_COUNT_GREATER_OR_EQUAL_THAN_PROPERTY.defaultValue

    override fun beforeFirstNode(editorConfig: EditorConfig) {
        indentConfig =
            IndentConfig(indentStyle = editorConfig[INDENT_STYLE_PROPERTY], tabWidth = editorConfig[INDENT_SIZE_PROPERTY])
        maxLineLength = editorConfig.maxLineLength()
        ignoreWhenParameterCountGreaterOrEqualThan = editorConfig[IGNORE_WHEN_PARAMETER_COUNT_GREATER_OR_EQUAL_THAN_PROPERTY]
    }

    override fun beforeVisitChildNodes(node: ASTNode) {
        if (node.elementType == VALUE_ARGUMENT_LIST && node.parent?.elementType == CALL_EXPRESSION) {
            node
                .joinPlan()
                ?.let { plan ->
                    emit(node.startOffset, "Argument list can be written on a single line") {
                        rewriteToSingleLine(node)
                        plan.wrapBefore?.upsertWhitespaceBeforeMe(plan.indent)
                    }
                }
        } else if (node.elementType == VALUE_ARGUMENT && node.parent?.parent?.elementType == CALL_EXPRESSION) {
            node
                .valueOnNextLineWhiteSpace()
                ?.takeIf { whiteSpace -> node.parent?.joinPlan() == null && whiteSpace.valueFitsOnSameLineAsName() }
                ?.let { whiteSpace ->
                    emit(whiteSpace.startOffset, "Value of named argument can be written on the same line as the argument name") {
                        whiteSpace.replaceTextWith(" ")
                    }
                }
        }
    }

    /**
     * The whitespace between the equals sign of a named argument and the value of that argument, if that whitespace contains a newline and
     * the argument contains no other newline or comment.
     */
    private fun ASTNode.valueOnNextLineWhiteSpace(): ASTNode? =
        findChildByType(EQ)
            ?.nextSibling
            ?.takeIf { it.isWhiteSpaceWithNewline && it.nextSibling != null }
            ?.takeIf { whiteSpace -> !singleLineText().contains('\n') && !containsComment() && whiteSpace.parent == this }

    private fun ASTNode.valueFitsOnSameLineAsName(): Boolean {
        val value = nextSibling ?: return false
        return lengthBeforeOnSameLine() + 1 + value.textLength + value.lengthAfterOnSameLine() <= maxLineLength
    }

    private fun ASTNode.isSingleLineArgument() = !textContains('\n') || valueOnNextLineWhiteSpace() != null

    /**
     * The text of the value argument in which the newline between the name and the value of a named argument is replaced with a space.
     */
    private fun ASTNode.singleLineText(): String =
        children.joinToString("") { child ->
            if (child.isWhiteSpaceWithNewline && child.prevSibling?.elementType == EQ) " " else child.text
        }

    /**
     * [wrapBefore] is the chain operator which has to be wrapped to a new line with [indent] as the joined call plus the remainder of the
     * line does not fit on a single line.
     */
    private class JoinPlan(
        val wrapBefore: ASTNode?,
        val indent: String,
    )

    private fun ASTNode.joinPlan(): JoinPlan? {
        val arguments = children.filter { it.elementType == VALUE_ARGUMENT }.toList()
        if (arguments.isEmpty() ||
            !textContains('\n') ||
            arguments.size >= ignoreWhenParameterCountGreaterOrEqualThan ||
            arguments.any { !it.isSingleLineArgument() } ||
            containsComment()
        ) {
            return null
        }
        val joinedLength = lengthBeforeOnSameLine() + 1 + arguments.joinToString(", ") { it.singleLineText() }.length + 1
        if (joinedLength + lengthAfterOnSameLine() <= maxLineLength) {
            return JoinPlan(null, "")
        }
        // The remainder of the line does not fit. When the call is part of a method chain, wrap before the next chain operator
        val chainOperator = nextChainOperatorOnSameLine() ?: return null
        val indent = indentOfLineStartingWithChainOperator() ?: indentConfig.childIndentOf(this)
        val lengthUpToChainOperator = lengthUpTo(chainOperator)
        return if (joinedLength + lengthUpToChainOperator <= maxLineLength) {
            JoinPlan(chainOperator, indent)
        } else {
            null
        }
    }

    /**
     * Finds the chain operator (`.` or `?.`) that follows the call expression directly, ignoring a postfix `!!` which has to stay with the
     * call expression.
     */
    private fun ASTNode.nextChainOperatorOnSameLine(): ASTNode? {
        var node = parent?.takeIf { it.elementType == CALL_EXPRESSION } ?: return null
        node
            .parent
            ?.takeIf { it.elementType in CHAIN_EXPRESSIONS && it.lastChildNode == node }
            ?.let { node = it }
        while (true) {
            val parent = node.parent ?: return null
            when {
                parent.elementType == POSTFIX_EXPRESSION &&
                    parent.firstChildNode == node &&
                    node.nextSibling?.firstChildLeafOrSelf?.elementType == EXCLEXCL -> {
                    node = parent
                }

                parent.elementType in CHAIN_EXPRESSIONS && parent.firstChildNode == node -> {
                    return node
                        .nextSibling
                        ?.takeIf { it.elementType == DOT || it.elementType == SAFE_ACCESS }
                        ?.takeIf { operator -> !lastChildNode.leavesUpTo(operator).any { it.textContains('\n') } }
                }

                else -> {
                    return null
                }
            }
        }
    }

    private fun ASTNode.leavesUpTo(stop: ASTNode): List<ASTNode> =
        generateSequence(nextLeaf) { it.nextLeaf }
            .takeWhile { it != stop.firstChildLeafOrSelf }
            .toList()

    private fun ASTNode.lengthUpTo(stop: ASTNode): Int = lastChildNode.leavesUpTo(stop).sumOf { it.textLength }

    private fun ASTNode.indentOfLineStartingWithChainOperator(): String? {
        val whiteSpace = prevLeaf { it.isWhiteSpaceWithNewline } ?: return null
        return whiteSpace
            .takeIf { it.nextLeaf?.elementType == DOT || it.nextLeaf?.elementType == SAFE_ACCESS }
            ?.text
            ?.let { "\n" + it.substringAfterLast('\n') }
    }

    private fun ASTNode.containsComment(): Boolean = children.any { it.isPartOfComment || it.containsComment() }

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
        var leaf = (lastChildNode ?: this).nextLeaf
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

                    child.elementType == VALUE_ARGUMENT -> {
                        child.valueOnNextLineWhiteSpace()?.replaceTextWith(" ")
                    }

                    child.isWhiteSpaceWithNewline -> {
                        child.replaceTextWith(" ")
                    }
                }
            }
    }

    private companion object {
        val CHAIN_EXPRESSIONS = setOf(DOT_QUALIFIED_EXPRESSION, SAFE_ACCESS_EXPRESSION)
    }

    private fun ASTNode.skipWhiteSpace(): ASTNode? = if (isWhiteSpaceWithNewline) treeNext else this
}

public val ARGUMENT_LIST_JOINING_RULE_ID: RuleId = ArgumentListJoiningRule().ruleId
