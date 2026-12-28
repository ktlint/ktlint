package io.github.ktlint.core.ruleset.standard.rules

import com.intellij.lang.ASTNode
import io.github.ktlint.core.rule.engine.core.api.ElementType.EOL_COMMENT
import io.github.ktlint.core.rule.engine.core.api.ElementType.QUEST
import io.github.ktlint.core.rule.engine.core.api.ElementType.WHITE_SPACE
import io.github.ktlint.core.rule.engine.core.api.RuleId
import io.github.ktlint.core.rule.engine.core.api.SinceKtlint
import io.github.ktlint.core.rule.engine.core.api.SinceKtlint.Status.EXPERIMENTAL
import io.github.ktlint.core.rule.engine.core.api.SinceKtlint.Status.STABLE
import io.github.ktlint.core.rule.engine.core.api.isWhiteSpace
import io.github.ktlint.core.rule.engine.core.api.prevLeaf
import io.github.ktlint.core.rule.engine.core.api.remove
import io.github.ktlint.core.ruleset.standard.StandardRule

@SinceKtlint("0.46", EXPERIMENTAL)
@SinceKtlint("0.49", STABLE)
public class NullableTypeSpacingRule : StandardRule("nullable-type-spacing") {
    override fun beforeVisitChildNodes(node: ASTNode) {
        node
            .takeIf { node.elementType == QUEST }
            ?.prevLeaf
            ?.takeIf { it.isWhiteSpace }
            ?.let { whiteSpaceBeforeQuest ->
                val eolCommentBeforeWhiteSpace = whiteSpaceBeforeQuest.prevLeaf
                if (eolCommentBeforeWhiteSpace?.elementType == EOL_COMMENT) {
                    // Removing the newline after an EOL comment would move the quest, and the code after it, into that comment
                    emit(eolCommentBeforeWhiteSpace.startOffset, "Unexpected EOL-comment before '?'")
                } else {
                    emit(whiteSpaceBeforeQuest.startOffset, "Unexpected whitespace") {
                        whiteSpaceBeforeQuest.remove(WHITE_SPACE)
                    }
                }
            }
    }
}

public val NULLABLE_TYPE_SPACING_RULE_ID: RuleId = NullableTypeSpacingRule().ruleId
