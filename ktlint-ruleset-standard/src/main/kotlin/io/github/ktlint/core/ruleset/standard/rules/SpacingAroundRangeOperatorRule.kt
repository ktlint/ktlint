package io.github.ktlint.core.ruleset.standard.rules

import com.intellij.lang.ASTNode
import io.github.ktlint.core.rule.engine.core.api.ElementType.EOL_COMMENT
import io.github.ktlint.core.rule.engine.core.api.ElementType.RANGE
import io.github.ktlint.core.rule.engine.core.api.ElementType.RANGE_UNTIL
import io.github.ktlint.core.rule.engine.core.api.ElementType.WHITE_SPACE
import io.github.ktlint.core.rule.engine.core.api.RuleId
import io.github.ktlint.core.rule.engine.core.api.SinceKtlint
import io.github.ktlint.core.rule.engine.core.api.SinceKtlint.Status.STABLE
import io.github.ktlint.core.rule.engine.core.api.isCode
import io.github.ktlint.core.rule.engine.core.api.isWhiteSpace
import io.github.ktlint.core.rule.engine.core.api.isWhiteSpaceWithNewline
import io.github.ktlint.core.rule.engine.core.api.nextCodeSibling
import io.github.ktlint.core.rule.engine.core.api.nextLeaf
import io.github.ktlint.core.rule.engine.core.api.parent
import io.github.ktlint.core.rule.engine.core.api.prevLeaf
import io.github.ktlint.core.rule.engine.core.api.remove
import io.github.ktlint.core.rule.engine.core.api.replaceTextWith
import io.github.ktlint.core.ruleset.standard.StandardRule

@SinceKtlint("0.13", STABLE)
public class SpacingAroundRangeOperatorRule : StandardRule("range-spacing") {
    override fun beforeVisitChildNodes(node: ASTNode) {
        if ((node.elementType == RANGE || node.elementType == RANGE_UNTIL)) {
            node.visitRange()
        }
    }

    private fun ASTNode.visitRange() {
        if (isRangeToDecimalStartingWithDot()) {
            replaceWhiteSpaceAroundRange()
        } else {
            removeWhiteSpaceAroundRange()
        }
    }

    private fun ASTNode.replaceWhiteSpaceAroundRange() {
        require(elementType == RANGE)
        prevLeaf
            ?.takeIf { it.isWhiteSpace && it.text != " " }
            ?.let { whiteSpace ->
                val beforeWhiteSpace = whiteSpace.prevLeaf
                if (whiteSpace.isWhiteSpaceWithNewline && beforeWhiteSpace?.elementType == EOL_COMMENT) {
                    // Removing the newline after an EOL comment would move the range operator into the comment
                    emit(beforeWhiteSpace.startOffset, "Unexpected EOL-comment before '$text'")
                } else {
                    emit(whiteSpace.startOffset, "Unexpected spacing before '$text', replace with ' '") {
                        whiteSpace.replaceTextWith(" ")
                    }
                }
            }
        parent!!
            .nextCodeSibling
            ?.prevLeaf
            ?.takeIf { it.isWhiteSpace && it.text != " " }
            ?.let { whiteSpace ->
                val beforeWhiteSpace = whiteSpace.prevLeaf
                if (whiteSpace.isWhiteSpaceWithNewline && beforeWhiteSpace?.elementType == EOL_COMMENT) {
                    // Removing the newline after an EOL comment would move the right hand side operand into the comment
                    emit(beforeWhiteSpace.startOffset, "Unexpected EOL-comment after '$text'")
                } else {
                    emit(whiteSpace.startOffset, "Unexpected spacing after '$text', replace with ' '") {
                        whiteSpace.replaceTextWith(" ")
                    }
                }
            }
    }

    private fun ASTNode.removeWhiteSpaceAroundRange() {
        // Removing the newline after an EOL comment would move the range operator and its right operand into that comment
        val isPrecededByEolComment = prevLeaf?.prevLeaf?.elementType == EOL_COMMENT
        when {
            prevLeaf.isWhiteSpace && nextLeaf.isWhiteSpace && !isPrecededByEolComment -> {
                emit(this.startOffset, "Unexpected spacing around '$text'") {
                    prevLeaf?.remove(WHITE_SPACE)
                    nextLeaf?.remove(WHITE_SPACE)
                }
            }

            else -> {
                prevLeaf
                    ?.takeIf { it.isWhiteSpace }
                    ?.let {
                        if (isPrecededByEolComment) {
                            emit(it.startOffset, "Unexpected EOL-comment before '$text'")
                        } else {
                            emit(it.startOffset, "Unexpected spacing before '$text'") { it.remove(WHITE_SPACE) }
                        }
                    }
                nextLeaf
                    ?.takeIf { it.isWhiteSpace }
                    ?.let {
                        emit(it.startOffset, "Unexpected spacing after '$text'") { it.remove(WHITE_SPACE) }
                    }
            }
        }
    }

    /**
     * The whitespace in `0.0 .. .5` may not be removed as `0.0...5` is not valid Kotlin. As the result of removing only a part of the
     * whitespace (`0.0.. .5`) is inconsistent, the range operator is left untouched completely.
     */
    private fun ASTNode.isRangeToDecimalStartingWithDot(): Boolean =
        elementType == RANGE &&
            nextLeaf
                ?.nextLeaf { it.isCode }
                ?.text
                .orEmpty()
                .startsWith(".")
}

public val SPACING_AROUND_RANGE_OPERATOR_RULE_ID: RuleId = SpacingAroundRangeOperatorRule().ruleId
