package io.github.ktlint.core.ruleset.standard.rules

import com.intellij.lang.ASTNode
import io.github.ktlint.core.rule.engine.core.api.ElementType.BLOCK_COMMENT
import io.github.ktlint.core.rule.engine.core.api.ElementType.CLASS_BODY
import io.github.ktlint.core.rule.engine.core.api.IndentConfig
import io.github.ktlint.core.rule.engine.core.api.RuleId
import io.github.ktlint.core.rule.engine.core.api.RuleV2
import io.github.ktlint.core.rule.engine.core.api.SinceKtlint
import io.github.ktlint.core.rule.engine.core.api.SinceKtlint.Status.EXPERIMENTAL
import io.github.ktlint.core.rule.engine.core.api.SinceKtlint.Status.STABLE
import io.github.ktlint.core.rule.engine.core.api.editorconfig.EditorConfig
import io.github.ktlint.core.rule.engine.core.api.editorconfig.INDENT_SIZE_PROPERTY
import io.github.ktlint.core.rule.engine.core.api.editorconfig.INDENT_STYLE_PROPERTY
import io.github.ktlint.core.rule.engine.core.api.isWhiteSpaceWithNewline
import io.github.ktlint.core.rule.engine.core.api.nextLeaf
import io.github.ktlint.core.rule.engine.core.api.parent
import io.github.ktlint.core.rule.engine.core.api.replaceTextWith
import io.github.ktlint.core.ruleset.standard.StandardRule

@SinceKtlint("0.49", EXPERIMENTAL)
@SinceKtlint("1.0", STABLE)
public class NoEmptyFirstLineInClassBodyRule :
    StandardRule(id = "no-empty-first-line-in-class-body", usesEditorConfigProperties = setOf(INDENT_SIZE_PROPERTY, INDENT_STYLE_PROPERTY)),
    RuleV2.OfficialCodeStyle {
    private var indentConfig = IndentConfig.DEFAULT_INDENT_CONFIG

    override fun beforeFirstNode(editorConfig: EditorConfig) {
        indentConfig =
            IndentConfig(indentStyle = editorConfig[INDENT_STYLE_PROPERTY], tabWidth = editorConfig[INDENT_SIZE_PROPERTY])
    }

    override fun beforeVisitChildNodes(node: ASTNode) {
        if (node.elementType == CLASS_BODY) {
            node
                .firstChildNode // LBRACE
                .nextLeaf
                .takeIf { it.isWhiteSpaceWithNewline }
                ?.let { whitespace ->
                    val countNewlines =
                        whitespace
                            .text
                            .count { it == '\n' }
                    if (countNewlines > 1) {
                        emit(whitespace.startOffset + 1, "Class body should not start with blank line") {
                            val childIndent = indentConfig.childIndentOf(node.parent!!)
                            whitespace
                                .nextLeaf
                                ?.takeIf { it.elementType == BLOCK_COMMENT }
                                ?.let { blockComment ->
                                    // The opening of the block comment moves to the child indent, so its
                                    // continuation lines have to move by the same amount to stay aligned.
                                    val oldIndent = whitespace.text.substringAfterLast('\n')
                                    val newIndent = childIndent.substringAfterLast('\n')
                                    if (oldIndent != newIndent) {
                                        blockComment.replaceTextWith(
                                            blockComment
                                                .text
                                                .split('\n')
                                                .mapIndexed { index, line ->
                                                    if (index > 0 && line.startsWith(oldIndent)) {
                                                        newIndent + line.removePrefix(oldIndent)
                                                    } else {
                                                        line
                                                    }
                                                }.joinToString("\n"),
                                        )
                                    }
                                }
                            whitespace.replaceTextWith(childIndent)
                        }
                    }
                }
        }
    }
}

public val NO_EMPTY_FIRST_LINE_IN_CLASS_BODY_RULE_ID: RuleId = NoEmptyFirstLineInClassBodyRule().ruleId
