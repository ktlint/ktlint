package io.github.ktlint.core.ruleset.standard.rules

import com.intellij.lang.ASTNode
import io.github.ktlint.core.rule.engine.core.api.ElementType.CLASS
import io.github.ktlint.core.rule.engine.core.api.ElementType.CLASS_BODY
import io.github.ktlint.core.rule.engine.core.api.ElementType.COMPANION_KEYWORD
import io.github.ktlint.core.rule.engine.core.api.ElementType.LBRACE
import io.github.ktlint.core.rule.engine.core.api.ElementType.OBJECT_DECLARATION
import io.github.ktlint.core.rule.engine.core.api.ElementType.OBJECT_LITERAL
import io.github.ktlint.core.rule.engine.core.api.ElementType.RBRACE
import io.github.ktlint.core.rule.engine.core.api.ElementType.SECONDARY_CONSTRUCTOR
import io.github.ktlint.core.rule.engine.core.api.ElementType.SEMICOLON
import io.github.ktlint.core.rule.engine.core.api.ElementType.WHITE_SPACE
import io.github.ktlint.core.rule.engine.core.api.RuleId
import io.github.ktlint.core.rule.engine.core.api.SinceKtlint
import io.github.ktlint.core.rule.engine.core.api.SinceKtlint.Status.STABLE
import io.github.ktlint.core.rule.engine.core.api.hasModifier
import io.github.ktlint.core.rule.engine.core.api.isCode
import io.github.ktlint.core.rule.engine.core.api.isPartOf
import io.github.ktlint.core.rule.engine.core.api.isWhiteSpace
import io.github.ktlint.core.rule.engine.core.api.nextLeaf
import io.github.ktlint.core.rule.engine.core.api.nextSibling
import io.github.ktlint.core.rule.engine.core.api.parent
import io.github.ktlint.core.rule.engine.core.api.prevSibling
import io.github.ktlint.core.rule.engine.core.api.remove
import io.github.ktlint.core.ruleset.standard.StandardRule

@SinceKtlint("0.9", STABLE)
public class NoEmptyClassBodyRule : StandardRule("no-empty-class-body") {
    override fun beforeVisitChildNodes(node: ASTNode) {
        if (node.isRemovableEmptyClassBody()) {
            emit(node.startOffset, "Unnecessary block ('{}')") {
                // remove space between declaration and block
                node.prevSibling.takeIf { it.isWhiteSpace }?.remove(WHITE_SPACE)
                // remove block
                node.remove(CLASS_BODY)
            }
        }
    }

    private fun ASTNode.isRemovableEmptyClassBody() =
        elementType == CLASS_BODY &&
            isEmptyBlockBody() &&
            !isPartOf(OBJECT_LITERAL) &&
            isNotCompanion() &&
            !isClassBodyFollowedBySecondaryConstructor()

    private fun ASTNode.isEmptyBlockBody(): Boolean =
        firstChildNode != null &&
            firstChildNode.elementType == LBRACE &&
            firstChildNode.nextLeaf { !it.isWhiteSpace }?.elementType == RBRACE

    // The modifier list is not the first child of the object when the object is preceded by a KDoc or comment
    private fun ASTNode.isNotCompanion(): Boolean = parent?.hasModifier(COMPANION_KEYWORD) != true

    /**
     * An empty class body on an inner class or object may not be removed when it is followed by a secondary constructor of the outer class.
     *     class Foo {
     *         class Bar {}
     *         constructor(foo: String)
     *     }
     * Semicolons in between are skipped, as the `semicolon` rule removes them.
     */
    private fun ASTNode.isClassBodyFollowedBySecondaryConstructor(): Boolean =
        SECONDARY_CONSTRUCTOR ==
            parent
                ?.takeIf { it.elementType == CLASS || it.elementType == OBJECT_DECLARATION }
                ?.nextSibling { it.isCode && it.elementType != SEMICOLON }
                ?.elementType
}

public val NO_EMPTY_CLASS_BODY_RULE_ID: RuleId = NoEmptyClassBodyRule().ruleId
