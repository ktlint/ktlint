package io.github.ktlint.core.ruleset.standard.rules.internal

import com.intellij.lang.ASTNode
import io.github.ktlint.core.rule.engine.core.api.ElementType.KDOC
import io.github.ktlint.core.rule.engine.core.api.isPartOfComment
import io.github.ktlint.core.rule.engine.core.api.isWhiteSpace
import io.github.ktlint.core.rule.engine.core.api.isWhiteSpaceWithoutNewline
import io.github.ktlint.core.rule.engine.core.api.parent
import org.jetbrains.kotlin.psi.psiUtil.leaves

/**
 * Returns true when a KDoc is found between this node and the code before it, or after this node on the same line. A KDoc has no meaning at
 * those places, and it is unclear to what code it belongs. So it should not be moved into a block together with this node.
 */
internal fun ASTNode.isNextToKDoc(): Boolean {
    val commentsBefore = leaves(forward = false).takeWhile { it.isWhiteSpace || it.isPartOfComment }
    val commentsAfter = leaves(forward = true).takeWhile { it.isWhiteSpaceWithoutNewline || it.isPartOfComment }
    return (commentsBefore + commentsAfter).any { leaf -> leaf.parent { it.elementType == KDOC } != null }
}
