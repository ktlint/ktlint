package io.github.ktlint.core.ruleset.standard.rules

import com.intellij.lang.ASTNode
import com.intellij.psi.impl.source.tree.LeafPsiElement
import com.intellij.psi.impl.source.tree.PsiWhiteSpaceImpl
import io.github.ktlint.core.rule.engine.core.api.ElementType.ANNOTATION_ENTRY
import io.github.ktlint.core.rule.engine.core.api.ElementType.BLOCK_COMMENT
import io.github.ktlint.core.rule.engine.core.api.ElementType.KDOC
import io.github.ktlint.core.rule.engine.core.api.ElementType.MODIFIER_LIST
import io.github.ktlint.core.rule.engine.core.api.ElementType.WHITE_SPACE
import io.github.ktlint.core.rule.engine.core.api.RuleId
import io.github.ktlint.core.rule.engine.core.api.SinceKtlint
import io.github.ktlint.core.rule.engine.core.api.SinceKtlint.Status.EXPERIMENTAL
import io.github.ktlint.core.rule.engine.core.api.SinceKtlint.Status.STABLE
import io.github.ktlint.core.rule.engine.core.api.TokenSets.COMMENTS
import io.github.ktlint.core.rule.engine.core.api.isCode
import io.github.ktlint.core.rule.engine.core.api.isPartOfComment
import io.github.ktlint.core.rule.engine.core.api.isWhiteSpace
import io.github.ktlint.core.rule.engine.core.api.isWhiteSpaceWithNewline
import io.github.ktlint.core.rule.engine.core.api.nextLeaf
import io.github.ktlint.core.rule.engine.core.api.nextSibling
import io.github.ktlint.core.rule.engine.core.api.parent
import io.github.ktlint.core.rule.engine.core.api.prevSibling
import io.github.ktlint.core.rule.engine.core.api.remove
import io.github.ktlint.core.rule.engine.core.api.replaceTextWith
import io.github.ktlint.core.rule.engine.core.util.safeAs
import io.github.ktlint.core.ruleset.standard.StandardRule
import org.jetbrains.kotlin.psi.psiUtil.children
import org.jetbrains.kotlin.psi.psiUtil.leaves
import org.jetbrains.kotlin.psi.psiUtil.siblings

/**
 * Ensures annotations occur immediately prior to the annotated construct
 *
 * https://kotlinlang.org/docs/reference/coding-conventions.html#annotation-formatting
 */
@SinceKtlint("0.39", EXPERIMENTAL)
@SinceKtlint("0.46", STABLE)
public class AnnotationSpacingRule : StandardRule("annotation-spacing") {
    override fun beforeVisitChildNodes(node: ASTNode) {
        if (node.elementType != MODIFIER_LIST) {
            return
        }

        val annotations =
            node
                .children()
                .filter { it.elementType == ANNOTATION_ENTRY }
                .toList()
                .ifEmpty { return }

        node.fixBlankLinesBetweenAnnotationsAndAnnotatedConstruct(annotations)
        node.fixCommentsBetweenAnnotationsAndAnnotatedConstruct()
    }

    private fun ASTNode.fixBlankLinesBetweenAnnotationsAndAnnotatedConstruct(annotations: List<ASTNode>) {
        // Join the nodes that immediately follow the annotations (whitespace), then add the final whitespace
        // if it's not a child of root. This happens when a new line separates the annotations from the annotated
        // construct. In the following example, there are no whitespace children of root, but root's next sibling is the
        // new line whitespace.
        //
        //      @JvmField
        //      val s: Any
        //
        val whiteSpaces =
            (annotations.asSequence().map { it.nextSibling } + nextSibling)
                .filterNotNull()
                .filter { it.isWhiteSpace }
                .take(annotations.size)
                .toList()
        whiteSpaces
            .filter { it.containsMultipleNewlines() }
            .forEach {
                emit(it.startOffset + 1, "No blank line(s) expected between annotation and annotated construct") {
                    removeIntraLineBreaks(annotations.last())
                    removeExtraLineBreaks()
                }
            }
    }

    private fun ASTNode.fixCommentsBetweenAnnotationsAndAnnotatedConstruct() {
        require(elementType == MODIFIER_LIST)
        // Collect all modifiers from the list itself
        val modifiers = children()
        val noneCodeElementsBetweenModifierListAndAnnotatedConstruct = siblings().takeWhile { !it.isCode }
        // Comments that are moved above the annotations are ordered as KDoc, block comment and EOL comment. Comments of the same type keep
        // their relative order. This keeps the KDoc as first element of the annotated construct, so that EOL comments do not get detached
        // from the annotated construct.
        val movedComments = mutableListOf<ASTNode>()
        (modifiers + noneCodeElementsBetweenModifierListAndAnnotatedConstruct)
            .filter { it.isPartOfComment && !it.isCommentOnSameLineAsPrevLeaf() }
            .toList()
            .forEach { comment ->
                emit(comment.startOffset, "No comment(s) expected between annotation and the annotated construct") {
                    // Remove the comment and whitespace preceding it from the modifier list. When code follows the comment on the same line,
                    // the whitespace preceding the comment is needed to separate that code from the annotation.
                    if (comment.nextLeaf.isWhiteSpaceWithNewline) {
                        comment.prevSibling { it.isWhiteSpace }?.remove(WHITE_SPACE)
                    } else {
                        comment.nextSibling?.takeIf { it.isWhiteSpace }?.remove(WHITE_SPACE)
                    }
                    comment.remove(COMMENTS)

                    // Re-insert the comment and newline prior to the modifier list, or prior to the first moved comment of a type which has
                    // to be placed after the comment
                    val insertAt = movedComments.indexOfFirst { it.commentTypeOrder() > comment.commentTypeOrder() }
                    val beforeAnchor = if (insertAt == -1) this else movedComments[insertAt]
                    parent!!
                        .apply {
                            addChild(comment, beforeAnchor)
                            addChild(PsiWhiteSpaceImpl("\n"), beforeAnchor)
                        }
                    if (insertAt == -1) movedComments.add(comment) else movedComments.add(insertAt, comment)
                }
            }
    }

    private fun ASTNode.commentTypeOrder() =
        // KDoc is the official API documentation, and should go first. This also ensures that when the annotation contains different
        // types of comment, that in the next formatting round the `no-consecutive-comments` rule emits a non-auto-correctable
        // violation. Ordering the comment types differently might result in comments getting detached (e.g. separated by a blank line)
        // from the KDoc, and as of that result in loss of contextual information.
        when (elementType) {
            KDOC -> 0
            BLOCK_COMMENT -> 1
            else -> 2
        }

    private fun ASTNode.containsMultipleNewlines() = text.count { it == '\n' } > 1

    private fun ASTNode.removeExtraLineBreaks() {
        nextSibling { it.isWhiteSpaceWithNewline }
            .safeAs<LeafPsiElement>()
            ?.rawReplaceExtraLineBreaks()
    }

    private fun ASTNode.rawReplaceExtraLineBreaks() {
        // Replace the extra white space with a single break
        val firstIndex = text.indexOf("\n") + 1
        val replacementText =
            text.substring(0, firstIndex) +
                text.substringAfter("\n").replace("\n", "")

        replaceTextWith(replacementText)
    }

    private fun ASTNode.removeIntraLineBreaks(lastAnnotationEntryNode: ASTNode) {
        // Pull the next before raw replace, or it will blow up
        val nextLeaf = nextLeaf
        if (isWhiteSpace) {
            if (text.toCharArray().count { it == '\n' } > 1) {
                rawReplaceExtraLineBreaks()
            }
        }

        if (nextLeaf != null && !lastAnnotationEntryNode.text.endsWith(nextLeaf.text)) {
            nextLeaf.removeIntraLineBreaks(lastAnnotationEntryNode)
        }
    }

    private fun ASTNode.isCommentOnSameLineAsPrevLeaf() =
        isPartOfComment && leaves(forward = false).takeWhile { it.isWhiteSpace }.none { "\n" in it.text }
}

public val ANNOTATION_SPACING_RULE_ID: RuleId = AnnotationSpacingRule().ruleId
