package io.github.ktlint.core.ruleset.standard.rules

import com.intellij.lang.ASTNode
import com.intellij.psi.impl.source.tree.LeafPsiElement
import com.intellij.psi.impl.source.tree.PsiWhiteSpaceImpl
import com.intellij.psi.tree.IElementType
import io.github.ktlint.core.rule.engine.core.api.ElementType.BLOCK
import io.github.ktlint.core.rule.engine.core.api.ElementType.COLON
import io.github.ktlint.core.rule.engine.core.api.ElementType.EOL_COMMENT
import io.github.ktlint.core.rule.engine.core.api.ElementType.EQ
import io.github.ktlint.core.rule.engine.core.api.ElementType.FUN
import io.github.ktlint.core.rule.engine.core.api.ElementType.IDENTIFIER
import io.github.ktlint.core.rule.engine.core.api.ElementType.LABEL
import io.github.ktlint.core.rule.engine.core.api.ElementType.LABEL_QUALIFIER
import io.github.ktlint.core.rule.engine.core.api.ElementType.LBRACE
import io.github.ktlint.core.rule.engine.core.api.ElementType.RBRACE
import io.github.ktlint.core.rule.engine.core.api.ElementType.REFERENCE_EXPRESSION
import io.github.ktlint.core.rule.engine.core.api.ElementType.RETURN
import io.github.ktlint.core.rule.engine.core.api.ElementType.RETURN_KEYWORD
import io.github.ktlint.core.rule.engine.core.api.ElementType.THROW
import io.github.ktlint.core.rule.engine.core.api.ElementType.TYPE_REFERENCE
import io.github.ktlint.core.rule.engine.core.api.ElementType.VALUE_PARAMETER_LIST
import io.github.ktlint.core.rule.engine.core.api.ElementType.WHITE_SPACE
import io.github.ktlint.core.rule.engine.core.api.IndentConfig
import io.github.ktlint.core.rule.engine.core.api.KtlintKotlinCompiler
import io.github.ktlint.core.rule.engine.core.api.RuleId
import io.github.ktlint.core.rule.engine.core.api.SinceKtlint
import io.github.ktlint.core.rule.engine.core.api.SinceKtlint.Status.EXPERIMENTAL
import io.github.ktlint.core.rule.engine.core.api.SinceKtlint.Status.STABLE
import io.github.ktlint.core.rule.engine.core.api.children
import io.github.ktlint.core.rule.engine.core.api.editorconfig.CODE_STYLE_PROPERTY
import io.github.ktlint.core.rule.engine.core.api.editorconfig.EditorConfig
import io.github.ktlint.core.rule.engine.core.api.editorconfig.INDENT_SIZE_PROPERTY
import io.github.ktlint.core.rule.engine.core.api.editorconfig.INDENT_STYLE_PROPERTY
import io.github.ktlint.core.rule.engine.core.api.firstChildLeafOrSelf
import io.github.ktlint.core.rule.engine.core.api.isPartOfComment
import io.github.ktlint.core.rule.engine.core.api.isWhiteSpace
import io.github.ktlint.core.rule.engine.core.api.lastChildLeafOrSelf
import io.github.ktlint.core.rule.engine.core.api.leavesInClosedRange
import io.github.ktlint.core.rule.engine.core.api.nextLeaf
import io.github.ktlint.core.rule.engine.core.api.nextSibling
import io.github.ktlint.core.rule.engine.core.api.parent
import io.github.ktlint.core.rule.engine.core.api.prevLeaf
import io.github.ktlint.core.rule.engine.core.api.prevSibling
import io.github.ktlint.core.rule.engine.core.api.remove
import io.github.ktlint.core.ruleset.standard.StandardRule

/**
 * [Kotlin Coding Conventions](https://kotlinlang.org/docs/coding-conventions.html#functions):
 * Prefer using an expression body for functions with the body consisting of a single expression.
 * ```
 * override fun toString(): String {
 *     return "Hey"
 * }
 * >
 * override fun toString(): String = "Hey"
 * ```
 *
 * [Android Kotlin styleguide](https://developer.android.com/kotlin/style-guide#expression_functions):
 *
 * When a function contains only a single expression it can be represented as an [expression function]
 * ```
 * override fun toString(): String {
 *     return "Hey"
 * }
 * >
 * override fun toString(): String {
 *     return "Hey"
 * }
 * ```
 */
@SinceKtlint("1.0", EXPERIMENTAL)
@SinceKtlint("1.3", STABLE)
public class FunctionExpressionBodyRule :
    StandardRule(
        id = "function-expression-body",
        usesEditorConfigProperties = setOf(CODE_STYLE_PROPERTY, INDENT_SIZE_PROPERTY, INDENT_STYLE_PROPERTY),
    ) {
    private var codeStyle = CODE_STYLE_PROPERTY.defaultValue
    private var indentConfig = IndentConfig.DEFAULT_INDENT_CONFIG

    override fun beforeFirstNode(editorConfig: EditorConfig) {
        codeStyle = editorConfig[CODE_STYLE_PROPERTY]
        indentConfig =
            IndentConfig(indentStyle = editorConfig[INDENT_STYLE_PROPERTY], tabWidth = editorConfig[INDENT_SIZE_PROPERTY])
        if (indentConfig.disabled) {
            stopTraversalOfAST()
        }
    }

    override fun beforeVisitChildNodes(node: ASTNode) {
        node
            .takeIf { it.elementType == BLOCK && it.parent?.elementType == FUN }
            ?.let { node.visitFunctionBody() }
    }

    private fun ASTNode.visitFunctionBody() {
        require(elementType == BLOCK)
        takeIf { it.containingOnly(RETURN) }
            ?.takeUnless { it.countReturnKeywords() > 1 }
            ?.findChildByType(RETURN)
            ?.takeIf { it.returnsFromFunction(parent!!) }
            ?.findChildByType(RETURN_KEYWORD)
            ?.nextSibling { !it.isWhiteSpace && it.elementType != LABEL_QUALIFIER }
            ?.takeUnless { it.isPartOfComment }
            ?.let { codeSibling ->
                emit(startOffset, "Function body should be replaced with body expression") {
                    parent!!.let { parent ->
                        if (parent.findChildByType(COLON) == null && codeSibling.referencesFunction(parent)) {
                            // A recursive function without explicit return type can not be inferred, so Unit has to be added explicitly
                            parent.insertUnitReturnType(this)
                            if (!prevSibling.isWhiteSpace) {
                                parent.addChild(PsiWhiteSpaceImpl(" "), this)
                            }
                        }
                        // Insert the code sibling before the block
                        parent.addChild(LeafPsiElement(EQ, "="), this)
                        // Retain the whitespace from the block
                        //     fun foo() {
                        //         return "foo"
                        //     }
                        // becomes:
                        //     fun foo() =
                        //         "foo"
                        // While `fun foo() { return "foo" }` becomes `fun foo() = "foo"`. It is up to the function signature rule to decide
                        // whether the body is concatenated on same line as function signature, or that it is placed on a separate line.
                        val whitespace =
                            findChildByType(LBRACE)
                                ?.nextLeaf
                                ?.takeIf { it.isWhiteSpace }
                                ?: PsiWhiteSpaceImpl(" ")
                        parent.addChild(whitespace, this)
                        parent.addChild(codeSibling, this)
                    }
                    remove(BLOCK)
                }
            }
        takeIf { it.containingOnly(THROW) }
            ?.findChildByType(THROW)
            ?.let { throwNode ->
                // Remove whitespace before block, unless it follows an EOL comment as the "=" would be moved into that comment
                val beforePreviousWhitespace = prevLeaf { !it.isWhiteSpace }
                if (beforePreviousWhitespace?.elementType == EOL_COMMENT) {
                    emit(beforePreviousWhitespace.startOffset, "Unexpected EOL-comment")
                } else {
                    emit(startOffset, "Function body should be replaced with body expression") {
                        parent!!.let { parent ->
                            prevSibling
                                .takeIf { it.isWhiteSpace }
                                ?.remove(WHITE_SPACE)
                            if (parent.findChildByType(COLON) == null) {
                                parent.insertUnitReturnType(this)
                            }
                            parent.addChild(PsiWhiteSpaceImpl(" "), this)
                            parent.addChild(LeafPsiElement(EQ, "="), this)
                            parent.addChild(PsiWhiteSpaceImpl(" "), this)
                            parent.addChild(throwNode, this)
                        }
                        remove(BLOCK)
                    }
                }
            }
    }

    private fun ASTNode.insertUnitReturnType(block: ASTNode) {
        val returnTypeAnchor = requireNotNull(findChildByType(VALUE_PARAMETER_LIST)).nextSibling
        addChild(LeafPsiElement(COLON, ":"), returnTypeAnchor)
        addChild(PsiWhiteSpaceImpl(" "), returnTypeAnchor)
        addChild(createUnitTypeReference(), returnTypeAnchor)
        if (returnTypeAnchor != block && !returnTypeAnchor.isWhiteSpace) {
            addChild(PsiWhiteSpaceImpl(" "), returnTypeAnchor)
        }
    }

    private fun ASTNode.referencesFunction(function: ASTNode): Boolean =
        function
            .identifier()
            ?.let { functionIdentifier ->
                leavesInClosedRange(firstChildLeafOrSelf, lastChildLeafOrSelf)
                    .any {
                        it.parent?.elementType == REFERENCE_EXPRESSION &&
                            it.elementType == IDENTIFIER &&
                            it.text == functionIdentifier
                    }
            }
            ?: false

    private fun ASTNode.containingOnly(iElementType: IElementType) =
        iElementType ==
            children
                .filterNot { it.elementType == LBRACE || it.elementType == RBRACE || it.isWhiteSpace }
                .singleOrNull()
                ?.elementType

    /**
     * In an anonymous function that is passed to an inline function, the label can refer to an outer function:
     * ```
     * fun foo(bars: List<Int>): Int {
     *     bars.map(fun(bar: Int): Int { return@foo bar })
     *     return 0
     * }
     * ```
     * So, a labeled return is only known to return from [function] when the label is equal to the name of that function.
     */
    private fun ASTNode.returnsFromFunction(function: ASTNode): Boolean {
        require(this.elementType == RETURN)
        return returnLabelIdentifier()
            ?.let { it == function.identifier() }
            ?: true
    }

    private fun ASTNode.returnLabelIdentifier(): String? {
        require(this.elementType == RETURN)
        return findChildByType(LABEL_QUALIFIER)
            ?.findChildByType(LABEL)
            ?.identifier()
    }

    private fun ASTNode.identifier(): String? = findChildByType(IDENTIFIER)?.text

    private fun ASTNode.countReturnKeywords() =
        leavesInClosedRange(firstChildLeafOrSelf, lastChildLeafOrSelf)
            .count { it.elementType == RETURN_KEYWORD }

    private fun createUnitTypeReference() =
        KtlintKotlinCompiler
            .createASTNodeFromText("fun foo(): Unit {}")
            ?.findChildByType(FUN)
            ?.findChildByType(TYPE_REFERENCE)
            ?: error("Can not create function with unit type reference")
}

public val FUNCTION_EXPRESSION_BODY_RULE_ID: RuleId = FunctionExpressionBodyRule().ruleId
