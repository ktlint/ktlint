package io.github.ktlint.core.ruleset.standard.rules

import com.intellij.lang.ASTNode
import com.intellij.psi.tree.IElementType
import io.github.ktlint.core.logger.api.ktlintLogger
import io.github.ktlint.core.rule.engine.core.api.ElementType.CALL_EXPRESSION
import io.github.ktlint.core.rule.engine.core.api.ElementType.COLON
import io.github.ktlint.core.rule.engine.core.api.ElementType.DOT_QUALIFIED_EXPRESSION
import io.github.ktlint.core.rule.engine.core.api.ElementType.EQ
import io.github.ktlint.core.rule.engine.core.api.ElementType.IDENTIFIER
import io.github.ktlint.core.rule.engine.core.api.ElementType.PROPERTY
import io.github.ktlint.core.rule.engine.core.api.ElementType.REGULAR_STRING_PART
import io.github.ktlint.core.rule.engine.core.api.ElementType.TYPE_REFERENCE
import io.github.ktlint.core.rule.engine.core.api.ElementType.WHITE_SPACE
import io.github.ktlint.core.rule.engine.core.api.IndentConfig
import io.github.ktlint.core.rule.engine.core.api.IndentConfig.Companion.DEFAULT_INDENT_CONFIG
import io.github.ktlint.core.rule.engine.core.api.RuleId
import io.github.ktlint.core.rule.engine.core.api.SinceKtlint
import io.github.ktlint.core.rule.engine.core.api.editorconfig.EditorConfig
import io.github.ktlint.core.rule.engine.core.api.editorconfig.INDENT_SIZE_PROPERTY
import io.github.ktlint.core.rule.engine.core.api.editorconfig.INDENT_STYLE_PROPERTY
import io.github.ktlint.core.rule.engine.core.api.editorconfig.MAX_LINE_LENGTH_PROPERTY
import io.github.ktlint.core.rule.engine.core.api.firstChildLeafOrSelf
import io.github.ktlint.core.rule.engine.core.api.hasNoMaxLineLengthSuppression
import io.github.ktlint.core.rule.engine.core.api.indentWithoutNewlinePrefix
import io.github.ktlint.core.rule.engine.core.api.isWhiteSpaceWithNewline
import io.github.ktlint.core.rule.engine.core.api.lastChildLeafOrSelf
import io.github.ktlint.core.rule.engine.core.api.leavesBackwardsIncludingSelf
import io.github.ktlint.core.rule.engine.core.api.leavesForwardsIncludingSelf
import io.github.ktlint.core.rule.engine.core.api.nextLeaf
import io.github.ktlint.core.rule.engine.core.api.parent
import io.github.ktlint.core.rule.engine.core.api.prevLeaf
import io.github.ktlint.core.rule.engine.core.api.upsertWhitespaceAfterMe
import io.github.ktlint.core.rule.engine.core.api.upsertWhitespaceBeforeMe
import io.github.ktlint.core.ruleset.standard.StandardRule

private val LOGGER = ktlintLogger {}

/**
 * This rule inserts missing newlines inside a property.
 *
 * Whenever a linebreak is inserted, this rules assumes that the parent node it indented correctly. So the indentation
 * is fixed with respect to indentation of the parent. This is just a simple best effort for the case that the
 * indentation rule is not run.
 *
 * This rule has many similarities with the [ParameterWrappingRule] but some subtle differences.
 */
@SinceKtlint("0.49", SinceKtlint.Status.STABLE)
public class PropertyWrappingRule :
    StandardRule(
        id = "property-wrapping",
        usesEditorConfigProperties = setOf(INDENT_SIZE_PROPERTY, INDENT_STYLE_PROPERTY, MAX_LINE_LENGTH_PROPERTY),
    ) {
    private var line = 1
    private var indentConfig = DEFAULT_INDENT_CONFIG
    private var maxLineLength: Int = MAX_LINE_LENGTH_PROPERTY.defaultValue

    override fun beforeFirstNode(editorConfig: EditorConfig) {
        line = 1
        indentConfig =
            IndentConfig(indentStyle = editorConfig[INDENT_STYLE_PROPERTY], tabWidth = editorConfig[INDENT_SIZE_PROPERTY])
        maxLineLength = editorConfig.maxLineLength()
    }

    override fun beforeVisitChildNodes(node: ASTNode) {
        if (node.elementType == PROPERTY) {
            node.rearrangeProperty()
        }
    }

    private fun ASTNode.rearrangeProperty() {
        require(elementType == PROPERTY)

        val fromNode = findFirstNodeAfterIndentOnSameLineAsTheIdentifier()

        // Only fix the first child that does not fit
        fixChildIfDoesNotFit(COLON, fromNode) { it.requireNewlineAfterLeaf() } ||
            fixChildIfDoesNotFit(TYPE_REFERENCE, fromNode) { it.requireNewlineBeforeLeaf() } ||
            fixChildIfDoesNotFit(EQ, fromNode) {
                // Wrap the line after the colon of the type reference (if available), else wrap the equals itself
                val wrapAfter = findChildByType(COLON) ?: it
                wrapAfter.requireNewlineAfterLeaf()
            } ||
            fixChildIfDoesNotFit(DOT_QUALIFIED_EXPRESSION, fromNode) { it.requireNewlineBeforeLeaf() } ||
            fixChildIfDoesNotFit(CALL_EXPRESSION, fromNode) { it.requireNewlineBeforeLeaf() }
    }

    private fun ASTNode.findFirstNodeAfterIndentOnSameLineAsTheIdentifier(): ASTNode {
        val nodeFirstChildLeafOrSelf = firstChildLeafOrSelf
        val fromNode =
            findChildByType(IDENTIFIER)
                ?.leavesBackwardsIncludingSelf
                ?.firstOrNull { it.prevLeaf.isWhiteSpaceWithNewline || it == nodeFirstChildLeafOrSelf }
                ?: this
        return fromNode
    }

    private fun ASTNode.fixChildIfDoesNotFit(
        elementType: IElementType,
        fromNode: ASTNode,
        fix: (ASTNode) -> Unit,
    ): Boolean =
        findChildByType(elementType)
            ?.takeIf { it.doesNotFitOnSameLineAs(fromNode) }
            ?.let {
                fix(it)
                true
            }
            ?: false

    private fun ASTNode.doesNotFitOnSameLineAs(fromNode: ASTNode): Boolean =
        hasNoMaxLineLengthSuppression() &&
            parent!!.indentWithoutNewlinePrefix.length + fromNode.sumOfTextLengthUntil(this) > maxLineLength

    private fun ASTNode.sumOfTextLengthUntil(astNode: ASTNode): Int {
        val stopAtLeaf = astNode.lastChildLeafOrSelf
        return leavesForwardsIncludingSelf
            .takeWhile { !it.isNewline() && it.prevLeaf != stopAtLeaf }
            .sumOf { it.textLength }
    }

    private fun ASTNode.isNewline() =
        // Handle newline in raw string literal the same as normal whitespace element. In this way the newline after the opening quotes in
        // the raw string literal is seen as the last leaf on the same line as the property declaration.
        //    val foo = """
        //        some long text
        //    """.trimIndent()
        (elementType == WHITE_SPACE || elementType == REGULAR_STRING_PART) && textContains('\n')

    private fun ASTNode.requireNewlineBeforeLeaf() {
        emit(startOffset - 1, "Missing newline before '$text'") {
            LOGGER.trace { "$line: inserted newline before $text" }
            upsertWhitespaceBeforeMe(indentConfig.childIndentOf(this))
        }
    }

    private fun ASTNode.requireNewlineAfterLeaf() {
        if (nextLeaf.isWhiteSpaceWithNewline) {
            // Wrapping again would not make the line any shorter. Leave it to the max-line-length rule.
        } else {
            emit(startOffset + 1, "Missing newline after '$text'") {
                LOGGER.trace { "$line: inserted newline after $text" }
                upsertWhitespaceAfterMe(indentConfig.childIndentOf(this))
            }
        }
    }
}

public val PROPERTY_WRAPPING_RULE_ID: RuleId = PropertyWrappingRule().ruleId
