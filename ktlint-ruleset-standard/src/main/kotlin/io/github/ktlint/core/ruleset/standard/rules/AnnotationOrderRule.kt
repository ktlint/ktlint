package io.github.ktlint.core.ruleset.standard.rules

import com.intellij.lang.ASTNode
import io.github.ktlint.core.rule.engine.core.api.ElementType.ANNOTATED_EXPRESSION
import io.github.ktlint.core.rule.engine.core.api.ElementType.ANNOTATION_ENTRY
import io.github.ktlint.core.rule.engine.core.api.ElementType.CONSTRUCTOR_CALLEE
import io.github.ktlint.core.rule.engine.core.api.ElementType.FILE_ANNOTATION_LIST
import io.github.ktlint.core.rule.engine.core.api.ElementType.IDENTIFIER
import io.github.ktlint.core.rule.engine.core.api.ElementType.MODIFIER_LIST
import io.github.ktlint.core.rule.engine.core.api.ElementType.REFERENCE_EXPRESSION
import io.github.ktlint.core.rule.engine.core.api.ElementType.TYPE_REFERENCE
import io.github.ktlint.core.rule.engine.core.api.ElementType.USER_TYPE
import io.github.ktlint.core.rule.engine.core.api.RuleId
import io.github.ktlint.core.rule.engine.core.api.RuleV2
import io.github.ktlint.core.rule.engine.core.api.SinceKtlint
import io.github.ktlint.core.rule.engine.core.api.SinceKtlint.Status.EXPERIMENTAL
import io.github.ktlint.core.rule.engine.core.api.children
import io.github.ktlint.core.rule.engine.core.api.editorconfig.EditorConfig
import io.github.ktlint.core.rule.engine.core.api.editorconfig.EditorConfigProperty
import io.github.ktlint.core.rule.engine.core.api.isCode
import io.github.ktlint.core.rule.engine.core.api.isPartOfComment
import io.github.ktlint.core.rule.engine.core.api.isWhiteSpace
import io.github.ktlint.core.rule.engine.core.api.isWhiteSpaceWithNewline
import io.github.ktlint.core.rule.engine.core.api.isWhiteSpaceWithoutNewline
import io.github.ktlint.core.rule.engine.core.api.lastChildLeafOrSelf
import io.github.ktlint.core.rule.engine.core.api.nextLeaf
import io.github.ktlint.core.rule.engine.core.api.nextSibling
import io.github.ktlint.core.rule.engine.core.api.parent
import io.github.ktlint.core.ruleset.standard.StandardRule
import org.ec4j.core.model.PropertyType
import org.jetbrains.kotlin.psi.psiUtil.siblings

/**
 * Annotations above a target are sorted alphabetically, with optional pinned ordering configured via [KTLINT_ANNOTATION_ORDERING_PROPERTY].
 * Annotations listed in that property come first in the specified order; remaining annotations are sorted alphabetically after them.
 *
 * In case the [AnnotationRule] is configured to allow multiple annotations on the same line, then those annotations on such lines are
 * sorted in analog manner.
 */
@SinceKtlint("2.0", EXPERIMENTAL)
public class AnnotationOrderRule :
    StandardRule(
        id = "annotation-ordering",
        usesEditorConfigProperties = setOf(KTLINT_ANNOTATION_ORDERING_PROPERTY),
    ),
    RuleV2.Experimental {
    private var customAnnotationOrder: List<String> = emptyList()

    override fun beforeFirstNode(editorConfig: EditorConfig) {
        customAnnotationOrder = editorConfig[KTLINT_ANNOTATION_ORDERING_PROPERTY]
    }

    override fun beforeVisitChildNodes(node: ASTNode) {
        if (node.elementType in ANNOTATION_CONTAINER) {
            node.visitAnnotationContainer()
        }
    }

    private fun ASTNode.visitAnnotationContainer() {
        nodesPerLineStartingWithAnnotationEntry()
            .takeIf { lines -> lines.needToBeSorted() }
            ?.let { annotationLines ->
                annotationLines
                    .sortAnnotationLines()
                    .sortAnnotationsWithinLines()
                    .takeUnless { it.hasIdenticalSortingAs(annotationLines) }
                    ?.let { sortedAnnotationLines ->
                        reorderAnnotationLines(annotationLines, sortedAnnotationLines)
                    }
            }
    }

    private fun ASTNode.nodesPerLineStartingWithAnnotationEntry(): List<List<ASTNode>> {
        val lines = mutableListOf<MutableList<ASTNode>>()
        var node = children.firstOrNull()
        while (node != null) {
            val line = mutableListOf<ASTNode>()
            while (node != null && !node.isWhiteSpaceWithNewline) {
                line.add(node)
                node = node.treeNext
            }
            if (node == null) {
                // Grab all nodes on the same line as the last node of the annotation container
                var current = treeNext
                while (current != null && !current.isCode) {
                    line.add(current)
                    if (current.isWhiteSpaceWithNewline) break
                    current = current.treeNext
                }
            } else {
                node.let { line.add(it) }
            }
            lines.add(line)
            node = node?.treeNext
        }
        return lines
    }

    private fun List<List<ASTNode>>.needToBeSorted(): Boolean = size > 1 || any { line -> line.hasMultipleAnnotations() }

    private fun List<ASTNode>.hasMultipleAnnotations(): Boolean = count { it.elementType == ANNOTATION_ENTRY } > 1

    private fun List<List<ASTNode>>.sortAnnotationLines(): List<List<ASTNode>> =
        sortedWith(
            compareBy(
                // Annotations go first, lines not starting with annotation are kept in their original order
                { if (it.first().elementType == ANNOTATION_ENTRY) 0 else indexOf(it) },
                // When annotations are pinned, they go before the non-pinned annotations, and will be sorted by name
                { pinnedIndex(it.first().annotationName()) },
                { it.first().annotationName() ?: it.first().text },
                { it.first().text },
            ),
        )

    private fun List<List<ASTNode>>.sortAnnotationsWithinLines(): List<List<ASTNode>> =
        map { line ->
            val annotationIndices = line.indices.filter { line[it].elementType == ANNOTATION_ENTRY }
            if (annotationIndices.size <= 1) {
                line
            } else {
                val sortedAnnotations =
                    annotationIndices
                        .map { line[it] }
                        .sortedWith(
                            compareBy(
                                { pinnedIndex(it.annotationName()) },
                                { it.annotationName() ?: it.text },
                                { it.text },
                            ),
                        )
                line.toMutableList().also { result ->
                    annotationIndices.forEachIndexed { i, pos -> result[pos] = sortedAnnotations[i] }
                }
            }
        }

    private fun List<List<ASTNode>>.hasIdenticalSortingAs(annotationLines: List<List<ASTNode>>): Boolean =
        annotationLines.map { line -> line.map { it.text } } == map { line -> line.map { it.text } }

    private fun ASTNode.reorderAnnotationLines(
        annotationLines: List<List<ASTNode>>,
        sortedAnnotationLines: List<List<ASTNode>>,
    ) {
        require(elementType in ANNOTATION_CONTAINER)
        if (shouldNotAutocorrectOrdering(annotationLines)) {
            // Do not try to autocorrect situations like below:
            //    @Beta
            //    @Alpha fun foo()  {}
            // or
            //    @Beta @Alpha // Alpha comment
            //    fun foo()  {}
            emit(
                annotationLines.first().first().startOffset,
                "Annotations should be sorted alphabetically after annotation with preset order",
            )
        } else {
            emit(
                annotationLines.first().first().startOffset,
                "Annotations should be sorted alphabetically after annotation with preset order",
            ) {
                if (annotationLines.last().last().isFollowedByCommentOnSameLine()) {
                    // The Kotlin PSI parser places an EOL comment after the last annotation entry in the parent node rather than inside the
                    // annotation container (MODIFIER_LIST etc.). Normalize this by moving such content into the container so it can be treated
                    // uniformly during sorting.
                    moveEolCommentIntoAnnotationContainer()
                }

                for (line in sortedAnnotationLines) {
                    for (entry in line) {
                        if (entry.parent?.elementType in ANNOTATION_CONTAINER ||
                            entry.isWhiteSpace ||
                            entry.isPartOfComment
                        ) {
                            // Only move around elements which were already inside the annotation container, and or the whitespace and
                            // comment after the annotation container which have to be moved together with the last annotation.
                            // Adding a node that already was present in the AST results in moving the node. As the anchor below is null the
                            // node is added at the end.
                            addChild(entry, null)
                        }
                    }
                }

                // The Kotlin PSI parser would place a comment after the last annotation entry in the parent node rather than inside the
                // annotation container (MODIFIER_LIST etc.). Make the AST compatible with Kotlin PSI parser by moving out the trailing
                // whitespaces and comments
                children
                    .toList()
                    .takeLastWhile { it.isWhiteSpace || it.isPartOfComment }
                    .reversed()
                    .forEach { parent!!.addChild(it, nextSibling) }
            }
        }
    }

    private fun ASTNode.shouldNotAutocorrectOrdering(annotationLines: List<List<ASTNode>>): Boolean =
        lastAnnotationFollowedByCodeASTNodeOnSameLine(annotationLines) ||
            hasLineWithMultipleAnnotationsAndAtLeastOneComment(annotationLines)

    private fun ASTNode.lastAnnotationFollowedByCodeASTNodeOnSameLine(annotationLines: List<List<ASTNode>>): Boolean =
        annotationLines.size > 1 &&
            annotationLines.last().any { it.elementType == ANNOTATION_ENTRY } &&
            siblings().takeWhile { !it.isWhiteSpaceWithNewline }.any { it.isCode }

    private fun hasLineWithMultipleAnnotationsAndAtLeastOneComment(annotationLines: List<List<ASTNode>>): Boolean =
        annotationLines.any { line -> line.hasMultipleAnnotations() && line.any { it.isPartOfComment } }

    private fun ASTNode.isFollowedByCommentOnSameLine() =
        lastChildLeafOrSelf
            .nextLeaf { !it.isWhiteSpaceWithoutNewline }
            ?.isPartOfComment
            ?: false

    private fun ASTNode.moveEolCommentIntoAnnotationContainer() {
        val parentTrailing = mutableListOf<ASTNode>()
        var current = treeNext
        while (current != null) {
            if (current.isWhiteSpaceWithNewline) break
            parentTrailing.add(current)
            current = current.treeNext
        }
        parentTrailing.forEach { sibling ->
            treeParent.removeChild(sibling)
            addChild(sibling, null)
        }
    }

    private fun pinnedIndex(name: String?): Int {
        if (customAnnotationOrder.isEmpty() || name == null) return Int.MAX_VALUE
        val index = customAnnotationOrder.indexOf(name)
        return if (index >= 0) index else Int.MAX_VALUE
    }

    private fun ASTNode.annotationName(): String? =
        findChildByType(CONSTRUCTOR_CALLEE)
            ?.findChildByType(TYPE_REFERENCE)
            ?.findChildByType(USER_TYPE)
            ?.findChildByType(REFERENCE_EXPRESSION)
            ?.findChildByType(IDENTIFIER)
            ?.text

    private companion object {
        val ANNOTATION_CONTAINER = listOf(ANNOTATED_EXPRESSION, FILE_ANNOTATION_LIST, MODIFIER_LIST)
    }
}

public val ANNOTATION_ORDER_RULE_ID: RuleId = AnnotationOrderRule().ruleId

private val ANNOTATION_ORDERING_PROPERTY_PARSER: (String, String?) -> PropertyType.PropertyValue<List<String>> =
    { _, value ->
        when {
            value.isNullOrBlank() || value.trim() == "unset" -> {
                PropertyType.PropertyValue.valid(value, listOf("unset"))
            }

            else -> {
                PropertyType.PropertyValue.valid(
                    value,
                    value.split(",").map { it.trim() }.filter { it.isNotEmpty() },
                )
            }
        }
    }

public val KTLINT_ANNOTATION_ORDERING_PROPERTY: EditorConfigProperty<List<String>> =
    EditorConfigProperty(
        type =
            PropertyType(
                "ktlint_annotation_ordering",
                "Comma-separated list of annotation names that defines a fixed ordering. Listed annotations are placed first " +
                    "in the specified order; remaining annotations are sorted alphabetically. List the annotation names without the `@` " +
                    "prefix. Set to `unset` to disable custom ordering.",
                ANNOTATION_ORDERING_PROPERTY_PARSER,
            ),
        defaultValue = listOf("unset"),
        propertyMapper = { property, _ ->
            when {
                property == null || property.isUnset -> emptyList()
                else -> null
            }
        },
        propertyWriter = { it.joinToString(",") },
    )
