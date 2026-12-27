package io.github.ktlint.core.ruleset.standard.rules

import com.intellij.lang.ASTNode
import com.intellij.psi.tree.TokenSet
import io.github.ktlint.core.rule.engine.core.api.ElementType.ANNOTATION_ENTRY
import io.github.ktlint.core.rule.engine.core.api.ElementType.CALL_EXPRESSION
import io.github.ktlint.core.rule.engine.core.api.ElementType.COMMA
import io.github.ktlint.core.rule.engine.core.api.ElementType.CONSTRUCTOR_DELEGATION_CALL
import io.github.ktlint.core.rule.engine.core.api.ElementType.DOT
import io.github.ktlint.core.rule.engine.core.api.ElementType.DOT_QUALIFIED_EXPRESSION
import io.github.ktlint.core.rule.engine.core.api.ElementType.EQ
import io.github.ktlint.core.rule.engine.core.api.ElementType.EXCLEXCL
import io.github.ktlint.core.rule.engine.core.api.ElementType.LPAR
import io.github.ktlint.core.rule.engine.core.api.ElementType.RPAR
import io.github.ktlint.core.rule.engine.core.api.ElementType.SAFE_ACCESS
import io.github.ktlint.core.rule.engine.core.api.ElementType.SAFE_ACCESS_EXPRESSION
import io.github.ktlint.core.rule.engine.core.api.ElementType.SUPER_TYPE_CALL_ENTRY
import io.github.ktlint.core.rule.engine.core.api.ElementType.VALUE_ARGUMENT
import io.github.ktlint.core.rule.engine.core.api.ElementType.VALUE_ARGUMENT_LIST
import io.github.ktlint.core.rule.engine.core.api.ElementType.WHITE_SPACE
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
import io.github.ktlint.core.rule.engine.core.api.editorconfig.MAX_LINE_LENGTH_PROPERTY_OFF
import io.github.ktlint.core.rule.engine.core.api.firstChildLeafOrSelf
import io.github.ktlint.core.rule.engine.core.api.isCode
import io.github.ktlint.core.rule.engine.core.api.isPartOfComment
import io.github.ktlint.core.rule.engine.core.api.isWhiteSpaceWithNewline
import io.github.ktlint.core.rule.engine.core.api.lastChildLeafOrSelf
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
import org.jetbrains.kotlin.psi.psiUtil.parents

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
        if (maxLineLength == MAX_LINE_LENGTH_PROPERTY_OFF) {
            stopTraversalOfAST()
            return
        }
        ignoreWhenParameterCountGreaterOrEqualThan = editorConfig[IGNORE_WHEN_PARAMETER_COUNT_GREATER_OR_EQUAL_THAN_PROPERTY]
    }

    override fun afterVisitChildNodes(node: ASTNode) {
        if (node.elementType == VALUE_ARGUMENT_LIST) {
            node
                .takeIf { it.shouldRewriteToSingleLine() }
                ?.rewriteToSingleLine()
        } else if (node.elementType == VALUE_ARGUMENT) {
            node
                .valueOnNextLineWhiteSpace()
                ?.takeIf { whiteSpace -> whiteSpace.valueFitsOnSameLineAsName() }
                ?.let { whiteSpace ->
                    emit(whiteSpace.startOffset, "Value of named argument can be written on the same line as the argument name") {
                        whiteSpace.replaceTextWith(" ")
                    }
                }
        }
    }

    private fun ASTNode.shouldRewriteToSingleLine(): Boolean {
        val arguments = children.filter { it.elementType == VALUE_ARGUMENT }.toList()
        return !(
            arguments.isEmpty() ||
                !textContains('\n') ||
                arguments.size >= ignoreWhenParameterCountGreaterOrEqualThan ||
                arguments.any { it.singleLineText().contains('\n') } ||
                containsComment()
        )
    }

    /**
     * The whitespace between the equals sign of a named argument and the value of that argument, if that whitespace contains a newline and
     * the argument contains no other newline or comment.
     */
    private fun ASTNode.valueOnNextLineWhiteSpace(): ASTNode? =
        findChildByType(EQ)
            ?.nextSibling
            ?.takeIf { it.isWhiteSpaceWithNewline && it.nextSibling != null }
            ?.takeIf { whiteSpace -> !shallowSingleLineText().contains('\n') && !containsComment() && whiteSpace.parent == this }

    private fun ASTNode.containsComment(): Boolean = children.any { it.isPartOfComment || it.containsComment() }

    /**
     * The text of the value argument in which the newline between the name and the value of a named argument is replaced with a space.
     * Nested nodes are not changed.
     */
    private fun ASTNode.shallowSingleLineText(): String =
        children.joinToString("") { child ->
            if (child.isWhiteSpaceWithNewline && child.prevSibling?.elementType == EQ) {
                " "
            } else {
                child.text
            }
        }

    /**
     * The text of the node as it would be after joining. Nested value argument lists which can be joined to a single line are joined as
     * well, so that a parent can be reported when it can be joined once its children have been joined.
     */
    private fun ASTNode.singleLineText(): String =
        when {
            firstChildNode == null -> {
                text
            }

            elementType == VALUE_ARGUMENT_LIST && shouldRewriteToSingleLine() -> {
                children
                    .filter { it.elementType == VALUE_ARGUMENT }
                    .joinToString(separator = ", ", prefix = "(", postfix = ")") { it.singleLineText() }
            }

            else -> {
                children.joinToString("") { child ->
                    if (elementType == VALUE_ARGUMENT && child.isWhiteSpaceWithNewline && child.prevSibling?.elementType == EQ) {
                        " "
                    } else {
                        child.singleLineText()
                    }
                }
            }
        }

    private val allowedElementTypes =
        TokenSet.create(CALL_EXPRESSION, SUPER_TYPE_CALL_ENTRY, ANNOTATION_ENTRY, CONSTRUCTOR_DELEGATION_CALL)

    private fun ASTNode.rewriteToSingleLine() {
        val joinedLength = calculateJoinedLength()
        if (joinedLength + lengthAfterOnSameLine() <= maxLineLength) {
            require(parent?.elementType in allowedElementTypes)
            emit(startOffset, "Argument list can be written on a single line") {
                rewriteValueArgumentListToSingleLine()
            }
        } else {
            nextChainOperatorOnSameLineOrNull()
                ?.takeIf { joinedLength + lengthUpTo(it) <= maxLineLength }
                ?.let { chainOperatorOnSameLineOrNull ->
                    require(parent?.elementType in allowedElementTypes)
                    emit(startOffset, "Argument list can be written on a single line") {
                        rewriteValueArgumentListToSingleLine()
                        chainOperatorOnSameLineOrNull.upsertWhitespaceBeforeMe(indentConfig.childIndentOf(findRootOfMethodChain()!!))
                    }
                }
        }
    }

    private fun ASTNode.calculateJoinedLength(): Int {
        require(elementType == VALUE_ARGUMENT_LIST)
        val lengthOfValueArguments =
            children
                .filter { it.elementType == VALUE_ARGUMENT }
                .joinToString(", ") { it.singleLineText() }
                .length
        return lengthBeforeOnSameLine() +
            1 + // LPAR
            lengthOfValueArguments +
            1 // RPAR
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

    private fun ASTNode.rewriteValueArgumentListToSingleLine() {
        require(elementType == VALUE_ARGUMENT_LIST)
        children
            .toList()
            .forEach { child ->
                val next = child.nextSibling
                when {
                    child.elementType == COMMA && next?.skipWhiteSpace()?.elementType == RPAR -> {
                        child.remove(COMMA)
                    }

                    child.isWhiteSpaceWithNewline &&
                        (child.prevSibling?.elementType == LPAR || next?.elementType == RPAR || next?.elementType == COMMA) -> {
                        child.remove(WHITE_SPACE)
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

    private fun ASTNode.skipWhiteSpace(): ASTNode? = if (isWhiteSpaceWithNewline) treeNext else this

    private fun ASTNode.findRootOfMethodChain(): ASTNode? =
        parents()
            .dropWhile { it.elementType !in CHAIN_EXPRESSIONS }
            .takeWhile { it.elementType in CHAIN_EXPRESSIONS }
            .lastOrNull()

    /**
     * Finds the chain operator (`.` or `?.`) that follows the call expression directly, ignoring a postfix `!!` which has to stay with the
     * call expression.
     */
    private fun ASTNode.nextChainOperatorOnSameLineOrNull(): ASTNode? {
        require(elementType == VALUE_ARGUMENT_LIST)
        return parent
            ?.takeIf { it.isCallExpressionInMethodChain() }
            ?.lastChildLeafOrSelf
            ?.let { lastLeafOfCallExpression ->
                lastLeafOfCallExpression
                    .findNextChainOperatorOrNull()
                    ?.takeIf { operator -> lastChildNode.leavesUpTo(operator).none { it.textContains('\n') } }
            }
    }

    private fun ASTNode.isCallExpressionInMethodChain() = elementType == CALL_EXPRESSION && parent?.elementType in CHAIN_EXPRESSIONS

    private fun ASTNode.findNextChainOperatorOrNull(): ASTNode? =
        nextLeaf { it.isCode && it.elementType != EXCLEXCL }
            ?.takeIf { it.elementType == DOT || it.elementType == SAFE_ACCESS }

    private fun ASTNode.leavesUpTo(stop: ASTNode): List<ASTNode> =
        generateSequence(nextLeaf) { it.nextLeaf }
            .takeWhile { it != stop.firstChildLeafOrSelf }
            .toList()

    private fun ASTNode.lengthUpTo(stop: ASTNode): Int = lastChildNode.leavesUpTo(stop).sumOf { it.textLength }

    private fun ASTNode.valueFitsOnSameLineAsName(): Boolean {
        val value = nextSibling ?: return false
        return maxLineLength >=
            lengthBeforeOnSameLine() + // indent + name of variable + equal sign
            1 + // space
            value.textLength + // value
            value.lastChildLeafOrSelf.lengthAfterOnSameLine() // nodes after value
    }

    private companion object {
        val CHAIN_EXPRESSIONS = setOf(DOT_QUALIFIED_EXPRESSION, SAFE_ACCESS_EXPRESSION)
    }
}

public val ARGUMENT_LIST_JOINING_RULE_ID: RuleId = ArgumentListJoiningRule().ruleId
