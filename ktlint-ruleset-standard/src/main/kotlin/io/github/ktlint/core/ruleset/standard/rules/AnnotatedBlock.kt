package io.github.ktlint.core.ruleset.standard.rules

import com.intellij.lang.ASTNode
import io.github.ktlint.core.rule.engine.core.api.ElementType.ANNOTATED_EXPRESSION
import io.github.ktlint.core.rule.engine.core.api.ElementType.BLOCK

/**
 * Checks whether the node is an annotated block, e.g. the body of `if (foo) @Suppress("DEPRECATION") { bar() }`. Such a block may never be
 * wrapped in another block, as that turns the inner annotated block into a lambda expression which is never invoked.
 */
internal fun ASTNode.isAnnotatedBlock(): Boolean = elementType == ANNOTATED_EXPRESSION && lastChildNode?.elementType == BLOCK
