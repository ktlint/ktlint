package io.github.ktlint.core.ruleset.standard.rules

import com.intellij.lang.ASTNode
import io.github.ktlint.core.rule.engine.core.api.ElementType.ANNOTATED_EXPRESSION
import io.github.ktlint.core.rule.engine.core.api.ElementType.ANNOTATION
import io.github.ktlint.core.rule.engine.core.api.ElementType.ANNOTATION_ENTRY
import io.github.ktlint.core.rule.engine.core.api.ElementType.ANNOTATION_TARGET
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
import io.github.ktlint.core.rule.engine.core.api.nextSibling
import io.github.ktlint.core.rule.engine.core.api.parent
import io.github.ktlint.core.ruleset.standard.StandardRule
import io.github.ktlint.core.ruleset.standard.rules.AnnotationOrderRule.AnnotationGroup.ANNOTATION_ENTRY_NO_USE_SITE_TARGET
import io.github.ktlint.core.ruleset.standard.rules.AnnotationOrderRule.AnnotationGroup.ANNOTATION_WITH_USE_SITE_TARGET
import io.github.ktlint.core.ruleset.standard.rules.AnnotationOrderRule.AnnotationGroup.GROUPED_ANNOTATION_NO_USE_SITE_TARGET
import io.github.ktlint.core.ruleset.standard.rules.AnnotationOrderRule.AnnotationGroup.NO_ANNOTATION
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
    StandardRule(id = "annotation-ordering", usesEditorConfigProperties = setOf(KTLINT_ANNOTATION_ORDERING_PROPERTY)),
    RuleV2.Experimental {
    private var customAnnotationOrder: List<String> = emptyList()

    private val annotationComparator: Comparator<ASTNode> =
        compareBy(
            { it.annotationGroup().groupIndex },
            // Within the targeted group, sort alphabetically by target (e.g. "get:" before "set:")
            { it.findChildByType(ANNOTATION_TARGET)?.text },
            // Within the non-targeted groups, honour the pinned ordering first, then sort alphabetically by name
            { it.customAnnotationOrderIndex() },
            { it.annotationDescription() },
        )

    override fun beforeFirstNode(editorConfig: EditorConfig) {
        customAnnotationOrder = editorConfig[KTLINT_ANNOTATION_ORDERING_PROPERTY]
    }

    override fun beforeVisitChildNodes(node: ASTNode) {
        if (node.elementType in ANNOTATION_CONTAINER) {
            node.visitAnnotationContainer()
        }
    }

    private fun ASTNode.visitAnnotationContainer() {
        groupNodesByLineIncludingTrailingElements()
            .takeIf { lines -> lines.needToBeSorted() }
            ?.let { annotationLines ->
                annotationLines
                    .sortAnnotationLines()
                    .sortAnnotationsWithinLines()
                    .takeUnless { it.hasIdenticalSortingAs(annotationLines) }
                    ?.let { sortedAnnotationLines -> reorderAnnotationLines(annotationLines, sortedAnnotationLines) }
            }
    }

    private fun ASTNode.groupNodesByLineIncludingTrailingElements(): List<List<ASTNode>> {
        val lines = mutableListOf<MutableList<ASTNode>>()
        var node = children.firstOrNull()
        while (node != null) {
            val line = mutableListOf<ASTNode>()
            while (node != null && !node.isWhiteSpaceWithNewline) {
                line.add(node)
                node = node.treeNext
            }
            if (node == null) {
                // The Kotlin PSI parser places whitespace and comment elements after the last code element in the annotation container
                // outside of that annotation container. If the last element if the annotation container is an annotation that needs to be
                // reordered then the whitespace and comments on the same line as that annotation have to be moved together with that
                // annotation.
                var current = treeNext
                while (current != null && !current.isCode) {
                    line.add(current)
                    if (current.isWhiteSpaceWithNewline) break
                    current = current.treeNext
                }
            } else {
                node.let { line.add(it) }
                node = node.treeNext
            }
            lines.add(line)
        }
        return lines
    }

    private fun List<List<ASTNode>>.needToBeSorted(): Boolean =
        size > 1 ||
            any { line -> line.hasMultipleAnnotations() } ||
            any { line -> line.any { it.isGroupedAnnotationWithUnsortedAnnotationEntries() } }

    private fun List<ASTNode>.hasMultipleAnnotations(): Boolean =
        count { it.elementType == ANNOTATION_ENTRY || it.elementType == ANNOTATION } > 1

    private fun ASTNode.isGroupedAnnotationWithUnsortedAnnotationEntries() =
        takeIf { it.elementType == ANNOTATION }
            ?.let { it.findFirstUnsortedAnnotationEntryInAnnotation()?.first != null }
            ?: false

    private fun ASTNode.findFirstUnsortedAnnotationEntryInAnnotation(): Pair<ASTNode, ASTNode>? =
        takeIf { it.elementType == ANNOTATION }
            ?.children
            ?.filter { it.elementType == ANNOTATION_ENTRY }
            ?.toList()
            ?.takeIf { it.size > 1 }
            ?.let { entries ->
                val sorted = entries.sortedWith(annotationComparator)
                entries.zip(sorted).firstOrNull { (first, second) -> first.text != second.text }
            }

    private fun List<List<ASTNode>>.sortAnnotationLines(): List<List<ASTNode>> = sortedWith(annotationLinesComparator())

    private fun List<List<ASTNode>>.annotationLinesComparator(): Comparator<List<ASTNode>> =
        compareBy<List<ASTNode>> { line ->
            // Group the annotations based on the first annotation found on the line.
            line
                .first()
                .annotationGroup()
                .let { annotationGroup ->
                    if (annotationGroup == NO_ANNOTATION) {
                        // Line not starting with an annotation should be kept in same relative order. Prevent overlap with any existing
                        // groupId
                        AnnotationGroup.entries.maxOf { it.groupIndex } + indexOf(line)
                    } else {
                        annotationGroup.groupIndex
                    }
                }
        }.thenComparator { a, b -> annotationComparator.compare(a.first(), b.first()) }

    private fun ASTNode.annotationGroup(): AnnotationGroup =
        when {
            elementType == ANNOTATION_ENTRY && findChildByType(ANNOTATION_TARGET) == null -> {
                // @Foo -> true
                // @field:Foo -> false
                // @[Foo Bar] -> false
                // @field:[Foo Bar] -> false
                ANNOTATION_ENTRY_NO_USE_SITE_TARGET
            }

            elementType == ANNOTATION && findChildByType(ANNOTATION_TARGET) == null -> {
                // @[Foo Bar] -> true
                // @field:[Foo Bar] -> false
                GROUPED_ANNOTATION_NO_USE_SITE_TARGET
            }

            (elementType == ANNOTATION_ENTRY || elementType == ANNOTATION) && findChildByType(ANNOTATION_TARGET) != null -> {
                // @field:Foo -> true
                // @field[Foo Bar] -> true
                // @Foo -> false
                ANNOTATION_WITH_USE_SITE_TARGET
            }

            else -> {
                NO_ANNOTATION
            }
        }

    private fun ASTNode.customAnnotationOrderIndex(): Int {
        val annotationName = annotationDescription()
        return customAnnotationOrder
            .indexOf(annotationName)
            .takeIf { it >= 0 }
            ?: Int.MAX_VALUE
    }

    private fun ASTNode.annotationDescription(): String =
        if (elementType == ANNOTATION_ENTRY) {
            findChildByType(CONSTRUCTOR_CALLEE)
                ?.findChildByType(TYPE_REFERENCE)
                ?.findChildByType(USER_TYPE)
                ?.findChildByType(REFERENCE_EXPRESSION)
                ?.findChildByType(IDENTIFIER)
                ?.text
                ?: error("Cannot determine name of annotation '$text'")
        } else {
            require(elementType == ANNOTATION)
            text
        }

    private fun List<List<ASTNode>>.sortAnnotationsWithinLines(): List<List<ASTNode>> =
        map { line ->
            val annotationIndices = line.indices.filter { line[it].elementType == ANNOTATION_ENTRY || line[it].elementType == ANNOTATION }
            if (annotationIndices.size <= 1) {
                line
            } else {
                val sortedAnnotations =
                    annotationIndices
                        .map { line[it] }
                        .sortedWith(annotationComparator)
                line
                    .toMutableList()
                    .also { result -> annotationIndices.forEachIndexed { i, pos -> result[pos] = sortedAnnotations[i] } }
            }
        }

    private fun List<List<ASTNode>>.hasIdenticalSortingAs(annotationLines: List<List<ASTNode>>): Boolean =
        isIdenticallySorted(annotationLines, this) { line -> line.map { it.text } } &&
            annotationLines.none { line ->
                line.any { it.isGroupedAnnotationWithUnsortedAnnotationEntries() }
            }

    private fun <T, R> isIdenticallySorted(
        leftHandSide: List<T>,
        rightHandSide: List<T>,
        transform: (T) -> R,
    ): Boolean = leftHandSide.map { transform(it) } == rightHandSide.map { transform(it) }

    private fun ASTNode.reorderAnnotationLines(
        annotationLines: List<List<ASTNode>>,
        sortedAnnotationLines: List<List<ASTNode>>,
    ) {
        require(elementType in ANNOTATION_CONTAINER)
        val (violationOffset, violationMessage, canBeAutocorrected) = violationOffsetAndMessage(annotationLines, sortedAnnotationLines)
        if (!canBeAutocorrected || shouldNotAutocorrectOrdering(annotationLines, this)) {
            // Do not try to autocorrect situations like below:
            //    @Beta
            //    @Alpha fun foo()  {}
            // or
            //    @Beta @Alpha // Alpha comment
            //    fun foo()  {}
            // or
            //    @Alpha
            //    // comment
            //    @Beta
            //    fun foo()  {}
            emit(violationOffset, violationMessage)
        } else {
            emit(violationOffset, violationMessage) {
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
                // Sort annotation entries within any ANNOTATION (bracketed) nodes. The anchors (next siblings of each entry) are saved
                // before removal so entries can be reinserted at the same whitespace-separated positions in sorted order.
                children
                    .filter { it.elementType == ANNOTATION }
                    .forEach { annotation ->
                        val entries = annotation.children.filter { it.elementType == ANNOTATION_ENTRY }.toList()
                        if (entries.size > 1) {
                            val sortedEntries = entries.sortedWith(annotationComparator)
                            if (!isIdenticallySorted(entries, sortedEntries) { it.text }) {
                                val anchors = entries.map { it.treeNext }
                                sortedEntries.zip(anchors).forEach { (entry, anchor) ->
                                    // Note: addChild with an existing AstNode reposition that node to the new anchor
                                    annotation.addChild(entry, anchor)
                                }
                            }
                        }
                    }
                // The Kotlin PSI parser places whitespace and comment elements after the last code element in the annotation container
                // outside of that annotation container. When collecting the groups of ASTNodes per line in the annotation container, those
                // whitespace and comments after the last element in the annotation container are added inside the annotation container. In
                // this way the whitespace and comment could be moved together with the last annotation.
                // If due to reordering the annotations (and accompanying whitespace and comment elements) in the annotation container the
                // annotation container ends up with trailing whitespace and comment elements, then move them out of the annotation
                // container to keep the AST compatible with the Kotlin PSI parser.
                children
                    .toList()
                    .takeLastWhile { it.isWhiteSpace || it.isPartOfComment }
                    .reversed()
                    .forEach {
                        // Note: addChild with an existing AstNode reposition that node to the new anchor
                        parent!!.addChild(it, nextSibling)
                    }
            }
        }
    }

    @Suppress("CyclomaticComplexMethod")
    private fun violationOffsetAndMessage(
        annotationLines: List<List<ASTNode>>,
        sortedAnnotationLines: List<List<ASTNode>>,
    ): ViolationDetails =
        firstUnmatchedAnnotations(annotationLines, sortedAnnotationLines)
            ?.let { unmatchedAnnotations ->
                val (firstAnnotation, secondAnnotation) = unmatchedAnnotations
                val firstAnnotationGroup = firstAnnotation.annotationGroup()
                val secondAnnotationGroup = secondAnnotation.annotationGroup()
                when {
                    firstAnnotationGroup == GROUPED_ANNOTATION_NO_USE_SITE_TARGET &&
                        secondAnnotationGroup == ANNOTATION_ENTRY_NO_USE_SITE_TARGET -> {
                        groupedAnnotationShouldBeSortedAfterAllAnnotationWithoutUseSiteTarget(unmatchedAnnotations)
                    }

                    firstAnnotationGroup == ANNOTATION_WITH_USE_SITE_TARGET &&
                        secondAnnotationGroup == ANNOTATION_ENTRY_NO_USE_SITE_TARGET -> {
                        annotationWithUseSiteTargetShouldBeSortedAfterAllAnnotationWithoutUseSiteTarget(unmatchedAnnotations)
                    }

                    firstAnnotationGroup == ANNOTATION_WITH_USE_SITE_TARGET &&
                        secondAnnotationGroup == GROUPED_ANNOTATION_NO_USE_SITE_TARGET -> {
                        annotationWithUseSiteTargetShouldBeSortedAfterAllGroupedAnnotationsWithoutUseSiteTarget(unmatchedAnnotations)
                    }

                    firstAnnotationGroup == NO_ANNOTATION && secondAnnotationGroup != NO_ANNOTATION -> {
                        unexpectedElementTypeFoundBeforeAnnotation(unmatchedAnnotations)
                    }

                    firstAnnotationGroup == ANNOTATION_WITH_USE_SITE_TARGET &&
                        secondAnnotationGroup == ANNOTATION_WITH_USE_SITE_TARGET &&
                        firstAnnotation.elementType != secondAnnotation.elementType -> {
                        // Both annotations have a use-site target, but only one of them is a grouped annotation
                        groupedAnnotationWithUseSiteTargetShouldBeSortedAfterSingleAnnotationWithUseSiteTarget(unmatchedAnnotations)
                    }

                    firstAnnotation.elementType == ANNOTATION && secondAnnotation.elementType == ANNOTATION -> {
                        if (!firstAnnotation.isGroupedAnnotationWithUnsortedAnnotationEntries() &&
                            !secondAnnotation.isGroupedAnnotationWithUnsortedAnnotationEntries()
                        ) {
                            groupedAnnotationShouldBeSortedAfter(unmatchedAnnotations)
                        } else {
                            annotationLines.violationOffsetAndMessageForGroupedAnnotationWithIncorrectSortOrder()
                        }
                    }

                    firstAnnotation.elementType == ANNOTATION_ENTRY &&
                        secondAnnotation.elementType == ANNOTATION_ENTRY -> {
                        annotationShouldBeSortedAfter(unmatchedAnnotations)
                    }

                    else -> {
                        error(
                            "Unexpected combination of current annotation group $firstAnnotationGroup and sorted annotation group $secondAnnotationGroup",
                        )
                    }
                }
            }
            ?: annotationLines.violationOffsetAndMessageForGroupedAnnotationWithIncorrectSortOrder()

    private fun annotationShouldBeSortedAfter(unmatchedAnnotations: UnmatchedAnnotations) =
        with(unmatchedAnnotations) {
            ViolationDetails(
                first.startOffset,
                "Annotation '${first.text}' should be sorted after '${second.text}'" + customAnnotationOrderAppendix(first, second),
            )
        }

    private fun groupedAnnotationShouldBeSortedAfterAllAnnotationWithoutUseSiteTarget(unmatchedAnnotations: UnmatchedAnnotations) =
        with(unmatchedAnnotations) {
            ViolationDetails(
                first.startOffset,
                "Grouped annotation '${first.shortenedText()}' should be sorted after all annotations without use-site target",
            )
        }

    private fun annotationWithUseSiteTargetShouldBeSortedAfterAllAnnotationWithoutUseSiteTarget(
        unmatchedAnnotations: UnmatchedAnnotations,
    ) = with(unmatchedAnnotations) {
        ViolationDetails(
            first.startOffset,
            "Annotation with use-site target '${first.shortenedText()}' should be sorted after all annotations without use-site target",
        )
    }

    private fun annotationWithUseSiteTargetShouldBeSortedAfterAllGroupedAnnotationsWithoutUseSiteTarget(
        unmatchedAnnotations: UnmatchedAnnotations,
    ) = with(unmatchedAnnotations) {
        ViolationDetails(
            first.startOffset,
            "Annotation with use-site target '${first.shortenedText()}' should be sorted after all grouped annotations without use-site target",
        )
    }

    private fun unexpectedElementTypeFoundBeforeAnnotation(unmatchedAnnotations: UnmatchedAnnotations) =
        with(unmatchedAnnotations) {
            ViolationDetails(
                first.startOffset,
                "Unexpected ${first.elementType} '${first.shortenedText()}' found before annotation '${second.shortenedText()}'",
                canBeAutocorrected = false,
            )
        }

    private fun groupedAnnotationWithUseSiteTargetShouldBeSortedAfterSingleAnnotationWithUseSiteTarget(
        unmatchedAnnotations: UnmatchedAnnotations,
    ) = with(unmatchedAnnotations) {
        ViolationDetails(first.startOffset, "Annotation '${first.shortenedText()}' should be sorted after '${second.shortenedText()}'")
    }

    private fun groupedAnnotationShouldBeSortedAfter(unmatchedAnnotations: UnmatchedAnnotations) =
        with(unmatchedAnnotations) {
            ViolationDetails(
                first.startOffset,
                "Grouped annotation '${first.shortenedText()}' should be sorted after ${second.shortenedText()}",
            )
        }

    private fun firstUnmatchedAnnotations(
        annotationLines: List<List<ASTNode>>,
        sortedAnnotationLines: List<List<ASTNode>>,
    ): UnmatchedAnnotations? {
        val currentAnnotationOrder = annotationLines.flatten()
        val sortedAnnotationOrder = sortedAnnotationLines.flatten()
        return currentAnnotationOrder
            .zip(sortedAnnotationOrder)
            .firstOrNull { (first, second) -> first.text != second.text }
            ?.let { (first, second) -> UnmatchedAnnotations(first, second) }
    }

    private fun ASTNode.shortenedText() =
        text
            .replace(WHITESPACE_REGEX, " ")
            .replace("[ ", "[")
            .replace(" ]", "]")
            .let {
                if (it.length > MAX_LENGTH_SHORTENED_TEXT) {
                    it.substring(0, MAX_LENGTH_SHORTENED_TEXT - CUT_OFF.length) + CUT_OFF
                } else {
                    it
                }
            }

    private fun List<List<ASTNode>>.violationOffsetAndMessageForGroupedAnnotationWithIncorrectSortOrder(): ViolationDetails =
        // When lines are in the correct order but an annotation group with an incorrect sort order is found. Report a violation for the
        // first annotation entry inside the first grouped annotation that is not correctly sorted.
        asSequence()
            .flatten()
            .firstNotNullOf { node ->
                node
                    .findFirstUnsortedAnnotationEntryInAnnotation()
                    ?.let { Triple(node, it.first, it.second) }
            }.let { (firstAnnotationWithUnsortedAnnotationEntry, firstUnsortedAnnotationEntry, firstSortedAnnotationEntry) ->
                ViolationDetails(
                    firstUnsortedAnnotationEntry.startOffset,
                    "Annotation '${firstUnsortedAnnotationEntry.annotationDescription()}' in the annotation group " +
                        "'${firstAnnotationWithUnsortedAnnotationEntry.shortenedText()}' should be sorted alphabetically" +
                        customAnnotationOrderAppendix(firstUnsortedAnnotationEntry, firstSortedAnnotationEntry),
                )
            }

    private fun customAnnotationOrderAppendix(
        currentFirstAnnotation: ASTNode,
        sortedFirstAnnotation: ASTNode,
    ): String =
        customAnnotationOrder
            .takeIf { currentFirstAnnotation.isInCustomAnnotationOrder() || sortedFirstAnnotation.isInCustomAnnotationOrder() }
            ?.let { " according to the configured annotation order '${customAnnotationOrder.joinToString()}, *'" }
            .orEmpty()

    private fun ASTNode.isInCustomAnnotationOrder(): Boolean = customAnnotationOrderIndex() < Int.MAX_VALUE

    private fun shouldNotAutocorrectOrdering(
        annotationLines: List<List<ASTNode>>,
        annotationContainerNode: ASTNode,
    ): Boolean =
        lastAnnotationFollowedByCodeASTNodeOnSameLine(annotationLines, annotationContainerNode.siblingsOnSameLine()) ||
            hasLineWithMultipleAnnotationsAndAtLeastOneComment(annotationLines)

    private fun lastAnnotationFollowedByCodeASTNodeOnSameLine(
        annotationLines: List<List<ASTNode>>,
        siblingsOnSameLine: Sequence<ASTNode>,
    ): Boolean =
        annotationLines.size > 1 &&
            annotationLines.last().any { it.elementType == ANNOTATION_ENTRY } &&
            siblingsOnSameLine.any { it.isCode }

    private fun ASTNode.siblingsOnSameLine() = siblings().takeWhile { !it.isWhiteSpaceWithNewline }

    private fun hasLineWithMultipleAnnotationsAndAtLeastOneComment(annotationLines: List<List<ASTNode>>): Boolean =
        annotationLines.any { line -> line.hasMultipleAnnotations() && line.any { it.isPartOfComment } }

    @Suppress("MagicNumber")
    private enum class AnnotationGroup(
        val groupIndex: Int,
    ) {
        ANNOTATION_ENTRY_NO_USE_SITE_TARGET(1),
        GROUPED_ANNOTATION_NO_USE_SITE_TARGET(2),
        ANNOTATION_WITH_USE_SITE_TARGET(3),
        NO_ANNOTATION(4),
    }

    private data class UnmatchedAnnotations(
        val first: ASTNode,
        val second: ASTNode,
    )

    private data class ViolationDetails(
        val startOffset: Int,
        val message: String,
        val canBeAutocorrected: Boolean = true,
    )

    private companion object {
        val ANNOTATION_CONTAINER = listOf(ANNOTATED_EXPRESSION, FILE_ANNOTATION_LIST, MODIFIER_LIST)
        private val WHITESPACE_REGEX = Regex("\\s+")
        private const val CUT_OFF = "...]"
        private const val MAX_LENGTH_SHORTENED_TEXT = 15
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
                PropertyType.PropertyValue.valid(value, value.split(",").map { it.trim() }.filter { it.isNotEmpty() })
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
                else -> property.getValueAs()
            }
        },
        propertyWriter = { it.joinToString(",") },
    )
