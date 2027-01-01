package io.github.ktlint.core.ruleset.standard.rules

import com.intellij.lang.ASTNode
import com.intellij.psi.tree.TokenSet
import io.github.ktlint.core.rule.engine.core.api.ElementType.ANNOTATED_EXPRESSION
import io.github.ktlint.core.rule.engine.core.api.ElementType.BLOCK
import io.github.ktlint.core.rule.engine.core.api.ElementType.BLOCK_COMMENT
import io.github.ktlint.core.rule.engine.core.api.ElementType.BODY
import io.github.ktlint.core.rule.engine.core.api.ElementType.CLASS
import io.github.ktlint.core.rule.engine.core.api.ElementType.CLASS_BODY
import io.github.ktlint.core.rule.engine.core.api.ElementType.ELSE_KEYWORD
import io.github.ktlint.core.rule.engine.core.api.ElementType.ENUM_KEYWORD
import io.github.ktlint.core.rule.engine.core.api.ElementType.EOL_COMMENT
import io.github.ktlint.core.rule.engine.core.api.ElementType.FILE
import io.github.ktlint.core.rule.engine.core.api.ElementType.FOR
import io.github.ktlint.core.rule.engine.core.api.ElementType.FUN
import io.github.ktlint.core.rule.engine.core.api.ElementType.FUNCTION_LITERAL
import io.github.ktlint.core.rule.engine.core.api.ElementType.IF
import io.github.ktlint.core.rule.engine.core.api.ElementType.IMPORT_DIRECTIVE
import io.github.ktlint.core.rule.engine.core.api.ElementType.LAMBDA_EXPRESSION
import io.github.ktlint.core.rule.engine.core.api.ElementType.LBRACE
import io.github.ktlint.core.rule.engine.core.api.ElementType.OBJECT_DECLARATION
import io.github.ktlint.core.rule.engine.core.api.ElementType.OBJECT_KEYWORD
import io.github.ktlint.core.rule.engine.core.api.ElementType.PRIMARY_CONSTRUCTOR
import io.github.ktlint.core.rule.engine.core.api.ElementType.PROPERTY
import io.github.ktlint.core.rule.engine.core.api.ElementType.PROPERTY_ACCESSOR
import io.github.ktlint.core.rule.engine.core.api.ElementType.RBRACE
import io.github.ktlint.core.rule.engine.core.api.ElementType.SECONDARY_CONSTRUCTOR
import io.github.ktlint.core.rule.engine.core.api.ElementType.SEMICOLON
import io.github.ktlint.core.rule.engine.core.api.ElementType.SUPER_TYPE_LIST
import io.github.ktlint.core.rule.engine.core.api.ElementType.THEN
import io.github.ktlint.core.rule.engine.core.api.ElementType.TYPE_CONSTRAINT_LIST
import io.github.ktlint.core.rule.engine.core.api.ElementType.WHILE
import io.github.ktlint.core.rule.engine.core.api.ElementType.WHITE_SPACE
import io.github.ktlint.core.rule.engine.core.api.RuleId
import io.github.ktlint.core.rule.engine.core.api.SinceKtlint
import io.github.ktlint.core.rule.engine.core.api.SinceKtlint.Status.STABLE
import io.github.ktlint.core.rule.engine.core.api.findParentByType
import io.github.ktlint.core.rule.engine.core.api.hasModifier
import io.github.ktlint.core.rule.engine.core.api.indent
import io.github.ktlint.core.rule.engine.core.api.isCode
import io.github.ktlint.core.rule.engine.core.api.isWhiteSpace
import io.github.ktlint.core.rule.engine.core.api.isWhiteSpaceWithNewline
import io.github.ktlint.core.rule.engine.core.api.isWhiteSpaceWithoutNewline
import io.github.ktlint.core.rule.engine.core.api.nextCodeLeaf
import io.github.ktlint.core.rule.engine.core.api.nextCodeSibling
import io.github.ktlint.core.rule.engine.core.api.nextLeaf
import io.github.ktlint.core.rule.engine.core.api.nextSibling
import io.github.ktlint.core.rule.engine.core.api.parent
import io.github.ktlint.core.rule.engine.core.api.prevCodeLeaf
import io.github.ktlint.core.rule.engine.core.api.prevCodeSibling
import io.github.ktlint.core.rule.engine.core.api.prevLeaf
import io.github.ktlint.core.rule.engine.core.api.prevSibling
import io.github.ktlint.core.rule.engine.core.api.remove
import io.github.ktlint.core.rule.engine.core.api.replaceTextWith
import io.github.ktlint.core.rule.engine.core.api.upsertWhitespaceAfterMe
import io.github.ktlint.core.ruleset.standard.StandardRule
import org.jetbrains.kotlin.psi.psiUtil.leaves

@SinceKtlint("0.1", STABLE)
public class SemicolonRule : StandardRule(id = "semicolon") {
    override fun beforeVisitChildNodes(node: ASTNode) {
        if (node.elementType == SEMICOLON) {
            node.visitSemicolon()
        }
    }

    private fun ASTNode.visitSemicolon() {
        if (isRedundantSemicolon()) {
            if (isUnnecessarySemicolon()) {
                // Remove semicolon and whitespace
                emit(this.startOffset, "Unnecessary semicolon") {
                    // Remove spaces before the semicolon as it would otherwise become a trailing whitespace
                    val prevLeaf = prevLeaf
                    val nextLeaf = nextLeaf
                    prevLeaf
                        ?.takeIf { it.isWhiteSpaceWithoutNewline }
                        ?.remove(WHITE_SPACE)
                    if (prevLeaf.isNonNullWhitespace() && nextLeaf.isNonNullWhitespace()) {
                        if (prevLeaf.isWhiteSpaceWithNewline && nextLeaf.isWhiteSpaceWithoutNewline) {
                            // Keep the newline before the semicolon
                            nextLeaf!!.remove(WHITE_SPACE)
                        } else {
                            prevLeaf!!.remove(WHITE_SPACE)
                        }
                    }
                    nextLeaf
                        ?.takeIf { it.isWhiteSpaceWithNewline && it.text.startsWith(" ") }
                        ?.let { it.replaceTextWith("\n" + it.text.substringAfterLast("\n")) }
                    remove(SEMICOLON)
                }
            } else if (nextLeaf.isWhiteSpaceWithoutNewline || !nextLeaf.isWhiteSpace) {
                // Remove semicolon and add a newline
                emit(this.startOffset, """Replace ';' with newline""") {
                    // Remove the whitespace before the semicolon as it would otherwise become a trailing whitespace
                    prevLeaf
                        ?.takeIf { it.isWhiteSpaceWithoutNewline }
                        ?.remove(WHITE_SPACE)
                    upsertWhitespaceAfterMe(prevCodeLeaf!!.indent)
                    remove(SEMICOLON)
                }
            }
        } else if (nextLeaf.isWhiteSpaceWithoutNewline || !nextLeaf.isWhiteSpace) {
            visitRequiredSemicolon()
        }
    }

    private fun ASTNode.visitRequiredSemicolon() {
        if (!prevLeaf.isWhiteSpaceWithNewline && !isFollowedByTrailingComment()) {
            // Preserve the semicolon and add a newline
            emit(this.startOffset + 1, "Missing newline after ';'") {
                upsertWhitespaceAfterMe(indent)
            }
        }
    }

    @Suppress("CyclomaticComplexMethod")
    private fun ASTNode.isRedundantSemicolon(): Boolean {
        require(elementType == SEMICOLON)
        return when {
            prevCodeLeaf?.elementType == OBJECT_KEYWORD -> {
                // https://github.com/ktlint/ktlint/issues/281
                false
            }

            prevCodeLeaf?.parent?.isLoopWithoutBody() ?: false -> {
                // https://github.com/ktlint/ktlint/issues/955
                false
            }

            prevCodeLeaf?.parent?.isIfExpressionWithoutThen() ?: false -> {
                false
            }

            prevCodeLeaf?.elementType == ELSE_KEYWORD -> {
                // Without the semicolon, the next statement would become the else-branch
                //     if (foo) bar() else ;
                false
            }

            isEnumClassWithoutValues() -> {
                false
            }

            isFollowedByFunctionLiteral() -> {
                false
            }

            isClassWithoutBodyFollowedBySecondaryConstructor() -> {
                false
            }

            isLastLeafOrFollowedByRbrace() -> {
                true
            }

            parent?.elementType == IMPORT_DIRECTIVE && nextCodeSibling == null -> {
                // Disallow multiple import directive on the same line
                // import foo; import bar
                true
            }

            isFollowedByPropertyAccessor() -> {
                // Disallow a property accessor to be on the same line as the property
                //     var foo = "foo"; private set
                //     var bar = 0
                //         get() = field; private set
                true
            }

            parent?.elementType == PROPERTY && nextCodeSibling == null -> {
                // Disallow multiple top level property declarations on the same line
                // val foo = "foo"; val bar = "bar"
                true
            }

            parent?.elementType == FUN && nextCodeSibling == null -> {
                // Disallow multiple functions on the same line
                // fun foo() = "foo"; fun bar() = "bar"
                true
            }

            parent?.elementType == CLASS_BODY || parent?.elementType == FILE -> {
                // Disallow multiple declarations on same line
                true
            }

            else -> {
                parent?.elementType == BLOCK &&
                    (
                        nextCodeLeaf?.elementType != LBRACE ||
                            nextLeaf?.isWhiteSpaceWithNewline == true
                    )
            }
        }
    }

    private fun ASTNode.isFollowedByPropertyAccessor(): Boolean {
        require(elementType == SEMICOLON)
        return when (parent?.elementType) {
            PROPERTY if nextCodeSibling?.elementType == PROPERTY_ACCESSOR -> {
                // Semicolon following the property declaration
                //     var foo = "foo"; private set
                true
            }

            PROPERTY_ACCESSOR if parent?.nextCodeSibling?.elementType == PROPERTY_ACCESSOR -> {
                // A semicolon following the expression body of a getter or setter is part of that accessor, and not of the property itself
                //    var bar = 0
                //        get() = field; private set
                true
            }

            else -> {
                false
            }
        }
    }

    private fun ASTNode.isLoopWithoutBody() =
        (elementType == WHILE || elementType == FOR) &&
            findChildByType(BODY)?.firstChildNode == null

    private fun ASTNode.isIfExpressionWithoutThen() = elementType == IF && findChildByType(THEN)?.firstChildNode == null

    private fun ASTNode?.isEnumClassWithoutValues() =
        this
            ?.takeIf { !it.isLastLeafOrFollowedByRbrace() }
            ?.findParentByType(CLASS_BODY)
            ?.takeIf { this == it.firstChildNode.nextCodeSibling }
            ?.findParentByType(CLASS)
            ?.hasModifier(ENUM_KEYWORD)
            ?: false

    private fun ASTNode.isFollowedByFunctionLiteral(): Boolean {
        require(elementType == SEMICOLON)
        return if (nextCodeSibling?.elementType == ANNOTATED_EXPRESSION) {
            null !=
                nextCodeSibling
                    ?.findChildByType(LAMBDA_EXPRESSION)
                    ?.findChildByType(FUNCTION_LITERAL)
                    ?.findChildByType(LBRACE)
        } else {
            nextCodeLeaf
                ?.let { it.elementType == LBRACE && it.parent?.elementType == FUNCTION_LITERAL }
                ?: false
        }
    }

    /**
     * A semicolon after a class, interface or object that can still take a primary constructor may not be removed when it is followed by a
     * secondary constructor of the outer class, as that constructor would otherwise be parsed as the primary constructor of the inner
     * class:
     *     class Foo {
     *         class Bar;
     *         constructor(foo: String)
     *     }
     */
    private fun ASTNode.isClassWithoutBodyFollowedBySecondaryConstructor(): Boolean {
        require(elementType == SEMICOLON)
        return prevCodeSibling
            ?.takeIf { it.elementType == CLASS || it.elementType == OBJECT_DECLARATION }
            ?.takeIf { it.findChildByType(CLASS_ELEMENTS_PREVENTING_PRIMARY_CONSTRUCTOR) == null }
            ?.let {
                // Removal of semicolon before a secondary constructor would attach tne secondary constructor of the outer class to current
                // element.
                nextSibling { it.isCode && it.elementType != SEMICOLON }?.elementType == SECONDARY_CONSTRUCTOR
            }
            ?: false
    }

    /**
     * A comment on the same line as the semicolon is a trailing comment, unless it is followed by code on that same line. A KDoc is not a
     * trailing comment as it belongs to the next declaration.
     */
    private fun ASTNode.isFollowedByTrailingComment(): Boolean {
        require(elementType == SEMICOLON)
        return lastNonKdocCommentOnSameLineOrNull()
            ?.nextLeaf { !it.isWhiteSpaceWithoutNewline }
            ?.isWhiteSpaceWithNewline
            ?: false
    }

    private fun ASTNode.lastNonKdocCommentOnSameLineOrNull(): ASTNode? =
        leaves()
            .takeWhile { it.isWhiteSpaceWithoutNewline || it.elementType in NON_KDOC_COMMENT }
            .lastOrNull { it.elementType in NON_KDOC_COMMENT }

    private fun ASTNode.isLastLeafOrFollowedByRbrace(): Boolean {
        require(elementType == SEMICOLON)
        return nextLeaf == null || nextCodeLeaf?.elementType == RBRACE
    }

    private fun ASTNode.isUnnecessarySemicolon(): Boolean {
        require(elementType == SEMICOLON)
        return isLastLeafOrFollowedByRbrace() ||
            (nextLeaf.isWhiteSpaceWithoutNewline && nextLeaf?.nextLeaf?.elementType == EOL_COMMENT) ||
            prevCodeLeaf == null ||
            prevCodeSibling?.elementType == LBRACE ||
            prevSibling.isWhiteSpaceWithNewline ||
            nextSibling.isWhiteSpaceWithNewline
    }

    private fun ASTNode?.isNonNullWhitespace(): Boolean = this != null && isWhiteSpace

    private companion object {
        val NON_KDOC_COMMENT = TokenSet.create(EOL_COMMENT, BLOCK_COMMENT)
        val CLASS_ELEMENTS_PREVENTING_PRIMARY_CONSTRUCTOR =
            TokenSet.create(PRIMARY_CONSTRUCTOR, SUPER_TYPE_LIST, TYPE_CONSTRAINT_LIST, CLASS_BODY)
    }
}

public val NO_SEMICOLONS_RULE_ID: RuleId = SemicolonRule().ruleId
