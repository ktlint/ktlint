package io.github.ktlint.core.ruleset.standard.rules

import com.intellij.lang.ASTNode
import io.github.ktlint.core.rule.engine.core.api.ElementType.EOL_COMMENT
import io.github.ktlint.core.rule.engine.core.api.ElementType.RANGE
import io.github.ktlint.core.rule.engine.core.api.ElementType.RANGE_UNTIL
import io.github.ktlint.core.rule.engine.core.api.ElementType.WHITE_SPACE
import io.github.ktlint.core.rule.engine.core.api.RuleId
import io.github.ktlint.core.rule.engine.core.api.SinceKtlint
import io.github.ktlint.core.rule.engine.core.api.SinceKtlint.Status.STABLE
import io.github.ktlint.core.rule.engine.core.api.isWhiteSpace
import io.github.ktlint.core.rule.engine.core.api.nextLeaf
import io.github.ktlint.core.rule.engine.core.api.prevLeaf
import io.github.ktlint.core.rule.engine.core.api.remove
import io.github.ktlint.core.ruleset.standard.StandardRule

@SinceKtlint("0.13", STABLE)
public class SpacingAroundRangeOperatorRule : StandardRule("range-spacing") {
    override fun beforeVisitChildNodes(node: ASTNode) {
        if (node.elementType == RANGE || node.elementType == RANGE_UNTIL) {
            node.visitRange()
        }
    }

    private fun ASTNode.visitRange() {
        // Removing the newline after an EOL comment would move the range operator and its right operand into that comment
        val isPrecededByEolComment = prevLeaf?.prevLeaf?.elementType == EOL_COMMENT
        when {
            prevLeaf.isWhiteSpace && isFollowedByRemovableWhiteSpace() && !isPrecededByEolComment -> {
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
                    ?.takeIf { isFollowedByRemovableWhiteSpace() }
                    ?.let {
                        emit(it.startOffset, "Unexpected spacing after '$text'") { it.remove(WHITE_SPACE) }
                    }
            }
        }
    }

    private fun ASTNode.isFollowedByRemovableWhiteSpace(): Boolean = nextLeaf.isWhiteSpace && !isRangeToDecimalStartingWithDot()

    /**
     * The whitespace in `0.0.. .5` may not be removed as `0.0...5` is not valid Kotlin.
     */
    private fun ASTNode.isRangeToDecimalStartingWithDot(): Boolean =
        elementType == RANGE &&
            nextLeaf
                ?.nextLeaf
                ?.text
                .orEmpty()
                .startsWith(".")
}

public val SPACING_AROUND_RANGE_OPERATOR_RULE_ID: RuleId = SpacingAroundRangeOperatorRule().ruleId
