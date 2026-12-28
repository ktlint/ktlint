package io.github.ktlint.core.ruleset.standard.rules

import io.github.ktlint.core.test.KtLintAssertThat.Companion.assertThatRule
import io.github.ktlint.core.test.KtlintDocumentationTest
import io.github.ktlint.core.test.LintViolation
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource

class AnnotationOrderRuleTest {
    private val annotationOrderRuleAssertThat = assertThatRule { AnnotationOrderRule() }

    @Test
    fun `Given annotations already sorted alphabetically then do not report a violation`() {
        val code =
            """
            @Alpha
            @Beta
            fun foo() {}
            """.trimIndent()
        annotationOrderRuleAssertThat(code).hasNoLintViolations()
    }

    @Test
    fun `Given annotations not sorted alphabetically then report a violation and sort them`() {
        val code =
            """
            @Beta
            @Alpha
            fun foo() {}
            """.trimIndent()
        val formattedCode =
            """
            @Alpha
            @Beta
            fun foo() {}
            """.trimIndent()
        annotationOrderRuleAssertThat(code)
            .hasLintViolation(1, 1, "Annotation '@Beta' should be sorted after '@Alpha'")
            .isFormattedAs(formattedCode)
    }

    @Test
    fun `Given three annotations not sorted alphabetically then sort them`() {
        val code =
            """
            @Gamma
            @Alpha
            @Beta
            fun foo() {}
            """.trimIndent()
        val formattedCode =
            """
            @Alpha
            @Beta
            @Gamma
            fun foo() {}
            """.trimIndent()
        annotationOrderRuleAssertThat(code)
            .hasLintViolation(1, 1, "Annotation '@Gamma' should be sorted after '@Alpha'")
            .isFormattedAs(formattedCode)
    }

    @Test
    fun `Given annotations with arguments not sorted alphabetically then sort them`() {
        val code =
            """
            @Suppress("FOO")
            @Deprecated("Use bar instead")
            fun foo() {}
            """.trimIndent()
        val formattedCode =
            """
            @Deprecated("Use bar instead")
            @Suppress("FOO")
            fun foo() {}
            """.trimIndent()
        annotationOrderRuleAssertThat(code)
            .hasLintViolation(1, 1, """Annotation '@Suppress("FOO")' should be sorted after '@Deprecated("Use bar instead")'""")
            .isFormattedAs(formattedCode)
    }

    @Test
    fun `Given a single annotation then do not report a violation`() {
        val code =
            """
            @Alpha
            fun foo() {}
            """.trimIndent()
        annotationOrderRuleAssertThat(code).hasNoLintViolations()
    }

    @Test
    fun `Given annotations on a class not sorted alphabetically then sort them`() {
        val code =
            """
            @Beta
            @Alpha
            class Foo
            """.trimIndent()
        val formattedCode =
            """
            @Alpha
            @Beta
            class Foo
            """.trimIndent()
        annotationOrderRuleAssertThat(code)
            .hasLintViolation(1, 1, "Annotation '@Beta' should be sorted after '@Alpha'")
            .isFormattedAs(formattedCode)
    }

    @Test
    fun `Given annotations on a property not sorted alphabetically then sort them`() {
        val code =
            """
            @Beta
            @Alpha
            val foo = "bar"
            """.trimIndent()
        val formattedCode =
            """
            @Alpha
            @Beta
            val foo = "bar"
            """.trimIndent()
        annotationOrderRuleAssertThat(code)
            .hasLintViolation(1, 1, "Annotation '@Beta' should be sorted after '@Alpha'")
            .isFormattedAs(formattedCode)
    }

    @Test
    fun `Given annotations on a property not sorted alphabetically including a duplicate annotation then sort them`() {
        val code =
            """
            @Alpha
            @Beta
            @Alpha
            val foo1 = "bar"

            @Alpha @Beta @Alpha val foo2 = "bar"
            """.trimIndent()
        val formattedCode =
            """
            @Alpha
            @Alpha
            @Beta
            val foo1 = "bar"

            @Alpha @Alpha @Beta val foo2 = "bar"
            """.trimIndent()
        annotationOrderRuleAssertThat(code)
            .hasLintViolations(
                LintViolation(2, 1, "Annotation '@Beta' should be sorted after '@Alpha'"),
                LintViolation(6, 8, "Annotation '@Beta' should be sorted after '@Alpha'"),
            ).isFormattedAs(formattedCode)
    }

    @Test
    fun `Given file-level annotations not sorted alphabetically then sort them`() {
        val code =
            """
            @file:Beta
            @file:Alpha
            package foo
            """.trimIndent()
        val formattedCode =
            """
            @file:Alpha
            @file:Beta
            package foo
            """.trimIndent()
        annotationOrderRuleAssertThat(code)
            .hasLintViolation(1, 1, "Annotation '@file:Beta' should be sorted after '@file:Alpha'")
            .isFormattedAs(formattedCode)
    }

    @Nested
    inner class `Given a custom annotation ordering via editorconfig` {
        @Test
        fun `Given pinned annotations already in correct order then do not report a violation`() {
            val code =
                """
                @Suppress("FOO")
                @Deprecated("Use bar instead")
                @Alpha
                fun foo() {}
                """.trimIndent()
            annotationOrderRuleAssertThat(code)
                .withEditorConfigOverride(KTLINT_ANNOTATION_ORDERING_PROPERTY to "Suppress,Deprecated")
                .hasNoLintViolations()
        }

        @ParameterizedTest(name = "ktlint_annotation_ordering: {0}")
        @ValueSource(
            strings = [
                "Suppress, Deprecated",
                " Suppress,Deprecated ",
                "Suppress,,Deprecated,",
                "Suppress, ,Deprecated",
            ],
        )
        fun `Given an annotation ordering with redundant whitespace or empty entries then the ordering is still applied`(
            commaSeparatedList: String,
        ) {
            val code =
                """
                @Suppress("FOO")
                @Deprecated("Use bar instead")
                @Alpha
                fun foo() {}
                """.trimIndent()
            annotationOrderRuleAssertThat(code)
                .withEditorConfigOverride(KTLINT_ANNOTATION_ORDERING_PROPERTY to commaSeparatedList)
                .hasNoLintViolations()
        }

        @Test
        fun `Given pinned annotations in wrong order then sort them before alphabetical ones`() {
            val code =
                """
                @Deprecated("Use bar instead")
                @Suppress("FOO")
                @Alpha
                fun foo() {}
                """.trimIndent()
            val formattedCode =
                """
                @Suppress("FOO")
                @Deprecated("Use bar instead")
                @Alpha
                fun foo() {}
                """.trimIndent()
            @Suppress("ktlint:standard:max-line-length", "ktlint:standard:argument-list-wrapping")
            annotationOrderRuleAssertThat(code)
                .withEditorConfigOverride(KTLINT_ANNOTATION_ORDERING_PROPERTY to "Suppress,Deprecated")
                .hasLintViolation(1, 1, """Annotation '@Deprecated("Use bar instead")' should be sorted after '@Suppress("FOO")' according to the configured annotation order 'Suppress, Deprecated, *'""")
                .isFormattedAs(formattedCode)
        }

        @Test
        fun `Given unpinned annotations placed before pinned annotations then reorder correctly`() {
            val code =
                """
                @Alpha
                @Beta
                @Suppress("FOO")
                fun foo() {}
                """.trimIndent()
            val formattedCode =
                """
                @Suppress("FOO")
                @Alpha
                @Beta
                fun foo() {}
                """.trimIndent()
            @Suppress("ktlint:standard:max-line-length", "ktlint:standard:argument-list-wrapping")
            annotationOrderRuleAssertThat(code)
                .withEditorConfigOverride(KTLINT_ANNOTATION_ORDERING_PROPERTY to "Suppress")
                .hasLintViolation(1, 1, "Annotation '@Alpha' should be sorted after '@Suppress(\"FOO\")' according to the configured annotation order 'Suppress, *'")
                .isFormattedAs(formattedCode)
        }

        @Test
        fun `Given only unpinned annotations then sort them alphabetically`() {
            val code =
                """
                @Beta
                @Alpha
                fun foo() {}
                """.trimIndent()
            val formattedCode =
                """
                @Alpha
                @Beta
                fun foo() {}
                """.trimIndent()
            annotationOrderRuleAssertThat(code)
                .withEditorConfigOverride(KTLINT_ANNOTATION_ORDERING_PROPERTY to "Suppress")
                .hasLintViolation(1, 1, "Annotation '@Beta' should be sorted after '@Alpha'")
                .isFormattedAs(formattedCode)
        }

        @Test
        fun `Given explicit unset value then fall back to pure alphabetical ordering`() {
            val code =
                """
                @Beta
                @Alpha
                fun foo() {}
                """.trimIndent()
            val formattedCode =
                """
                @Alpha
                @Beta
                fun foo() {}
                """.trimIndent()
            annotationOrderRuleAssertThat(code)
                .withEditorConfigOverride(KTLINT_ANNOTATION_ORDERING_PROPERTY to "unset")
                .hasLintViolation(1, 1, "Annotation '@Beta' should be sorted after '@Alpha'")
                .isFormattedAs(formattedCode)
        }
    }

    @Test
    fun `Given unsorted annotations followed by EOL comments then sort them including the EOL comments`() {
        val code =
            """
            @Beta // Beta comment
            @Alpha // Alpha comment
            val foo = "bar"
            """.trimIndent()
        val formattedCode =
            """
            @Alpha // Alpha comment
            @Beta // Beta comment
            val foo = "bar"
            """.trimIndent()
        annotationOrderRuleAssertThat(code)
            .hasLintViolation(1, 1, "Annotation '@Beta' should be sorted after '@Alpha'")
            .isFormattedAs(formattedCode)
    }

    @Test
    fun `Given unsorted annotations followed by block comments then sort them including the block comments`() {
        val code =
            """
            @Beta /* Beta comment */
            @Alpha /* Alpha comment */
            val foo = "bar"
            """.trimIndent()
        val formattedCode =
            """
            @Alpha /* Alpha comment */
            @Beta /* Beta comment */
            val foo = "bar"
            """.trimIndent()
        annotationOrderRuleAssertThat(code)
            .hasLintViolation(1, 1, "Annotation '@Beta' should be sorted after '@Alpha'")
            .isFormattedAs(formattedCode)
    }

    @Nested
    inner class `Given some annotations on the same line` {
        @Test
        fun `Given unsorted annotations with some annotations on same line then sort the annotations lines but do not wrap annotations`() {
            val code =
                """
                @Alpha
                @Delta @Gamma
                @Beta
                private fun foo() {}
                """.trimIndent()
            val formattedCode =
                """
                @Alpha
                @Beta
                @Delta @Gamma
                private fun foo() {}
                """.trimIndent()
            annotationOrderRuleAssertThat(code)
                .hasLintViolation(2, 1, "Annotation '@Delta' should be sorted after '@Beta'")
                .isFormattedAs(formattedCode)
        }

        @Test
        fun `Given unsorted annotations followed by a non-annotation modifier then sort the annotations but keep the other modifiers unchanged`() {
            val code =
                """
                @Beta @Gamma
                @Alpha
                private fun foo() {}
                """.trimIndent()
            val formattedCode =
                """
                @Alpha
                @Beta
                @Gamma
                private fun foo() {}
                """.trimIndent()
            @Suppress("ktlint:standard:max-line-length", "ktlint:standard:argument-list-wrapping")
            annotationOrderRuleAssertThat(code)
                .addAdditionalRuleProvider { AnnotationRule() }
                .hasLintViolationForAdditionalRule(1, 7, "All annotations should either be on a single line or all annotations should be on a separate line")
                .hasLintViolation(1, 1, "Annotation '@Beta' should be sorted after '@Alpha'")
                .isFormattedAs(formattedCode)
        }
    }

    @Test
    fun `Given some unsorted annotations and non-annotation modifiers then move all annotations to the beginning in sorted order`() {
        val code =
            """
            @Gamma
            @Beta
            suspend
            private open
            @Alpha
            fun foo() {}
            """.trimIndent()
        val formattedCode =
            """
            @Alpha
            @Beta
            @Gamma
            suspend
            private open
            fun foo() {}
            """.trimIndent()
        annotationOrderRuleAssertThat(code)
            .hasLintViolation(1, 1, "Annotation '@Gamma' should be sorted after '@Alpha'")
            .isFormattedAs(formattedCode)
    }

    @Test
    fun `Given some unsorted annotations followed by a non-annotation modifier followed by an annotation then all annotations`() {
        val code =
            """
            @Gamma // Gamma comment
            @Beta // Beta comment
            private
            @Alpha // Alpha comment
            fun foo() {}
            """.trimIndent()
        val formattedCode =
            """
            @Alpha // Alpha comment
            @Beta // Beta comment
            @Gamma // Gamma comment
            private
            fun foo() {}
            """.trimIndent()
        annotationOrderRuleAssertThat(code)
            .hasLintViolation(1, 1, "Annotation '@Gamma' should be sorted after '@Alpha'")
            .isFormattedAs(formattedCode)
    }

    @Test
    fun `Given some unsorted annotations and the last annotation which is to be reordered is on same line as a non-annotation entry then report violation but do not autocorrect`() {
        val code =
            """
            @Beta
            @Alpha fun foo() {}
            """.trimIndent()
        annotationOrderRuleAssertThat(code)
            .hasLintViolationWithoutAutoCorrect(1, 1, "Annotation '@Beta' should be sorted after '@Alpha'")
            .doesNotChangeOriginalCode()
    }

    @Test
    fun `Given some unsorted annotations on the same line`() {
        val code =
            """
            @Beta @Alpha
            fun foo1() {}

            @Beta @Alpha fun foo2() {}
            """.trimIndent()
        val formattedCode =
            """
            @Alpha @Beta
            fun foo1() {}

            @Alpha @Beta fun foo2() {}
            """.trimIndent()
        annotationOrderRuleAssertThat(code)
            .hasLintViolations(
                LintViolation(1, 1, "Annotation '@Beta' should be sorted after '@Alpha'"),
                LintViolation(4, 1, "Annotation '@Beta' should be sorted after '@Alpha'"),
            ).isFormattedAs(formattedCode)
    }

    @Test
    fun `Given an annotation followed by EOL comment on same line, and some unsorted annotations on the next line`() {
        val code =
            """
            @Gamma // Gamma comment
            @Beta @Alpha
            fun foo1() {}

            @Gamma // Gamma comment
            @Beta @Alpha fun foo2() {}
            """.trimIndent()
        val formattedCode =
            """
            @Alpha @Beta
            @Gamma // Gamma comment
            fun foo1() {}

            @Gamma // Gamma comment
            @Beta @Alpha fun foo2() {}
            """.trimIndent()
        annotationOrderRuleAssertThat(code)
            .hasLintViolations(
                LintViolation(1, 1, "Annotation '@Gamma' should be sorted after '@Alpha'", true),
                LintViolation(5, 1, "Annotation '@Gamma' should be sorted after '@Alpha'", false),
            ).isFormattedAs(formattedCode)
    }

    @Test
    fun `Given some unsorted annotations on the same line followed by an EOL comment then do not autocorrect the violation`() {
        val code =
            """
            @Beta @Alpha // Alpha comment
            fun foo1() {}
            """.trimIndent()
        annotationOrderRuleAssertThat(code)
            .hasLintViolationsWithoutAutoCorrect(LintViolation(1, 1, "Annotation '@Beta' should be sorted after '@Alpha'"))
            .doesNotChangeOriginalCode()
    }

    @Test
    fun `Given unsorted annotations mixed with bracketed annotation then sort the line with bracket annotation at the end`() {
        val code =
            """
            @Alpha
            @[Beta Gamma]
            @Delta
            fun foo1() {}

            @Beta
            @[Alpha Gamma]
            fun foo2() {}
            """.trimIndent()
        val formattedCode =
            """
            @Alpha
            @Delta
            @[Beta Gamma]
            fun foo1() {}

            @Beta
            @[Alpha Gamma]
            fun foo2() {}
            """.trimIndent()
        @Suppress("ktlint:standard:max-line-length", "ktlint:standard:argument-list-wrapping")
        annotationOrderRuleAssertThat(code)
            .hasLintViolation(2, 1, "Grouped annotation '@[Beta Gamma]' should be sorted after all annotations without use-site target")
            .isFormattedAs(formattedCode)
    }

    @Test
    fun `Given a single line unsorted bracketed annotation followed by a line containing single annotation then move bracketed annotations after the normal annotations and sort inside the bracketed annotation`() {
        val code =
            """
            @[Gamma Alpha Beta]
            @Delta
            fun foo() {}
            """.trimIndent()
        val formattedCode =
            """
            @Delta
            @[Alpha Beta Gamma]
            fun foo() {}
            """.trimIndent()
        @Suppress("ktlint:standard:max-line-length", "ktlint:standard:argument-list-wrapping")
        annotationOrderRuleAssertThat(code)
            .hasLintViolation(1, 1, "Grouped annotation '@[Gamma Alp...]' should be sorted after all annotations without use-site target")
            .isFormattedAs(formattedCode)
    }

    @Test
    fun `Given a multiline unsorted bracketed annotation followed by a line containing single annotation then move bracketed annotations after the normal annotations and sort inside the bracketed annotation`() {
        val code =
            """
            @[
                Gamma
                Alpha
                Beta
            ]
            @Delta
            fun foo() {}
            """.trimIndent()
        val formattedCode =
            """
            @Delta
            @[
                Alpha
                Beta
                Gamma
            ]
            fun foo() {}
            """.trimIndent()
        @Suppress("ktlint:standard:max-line-length", "ktlint:standard:argument-list-wrapping")
        annotationOrderRuleAssertThat(code)
            .hasLintViolation(1, 1, "Grouped annotation '@[Gamma Alp...]' should be sorted after all annotations without use-site target")
            .isFormattedAs(formattedCode)
    }

    @Test
    fun `Given an annotation with use-site target before an annotation without use-site target`() {
        val code =
            """
            @Alpha
            @set:Beta
            @Delta
            var foo1: String

            @Alpha @set:Beta @Delta var foo1: String
            """.trimIndent()
        val formattedCode =
            """
            @Alpha
            @Delta
            @set:Beta
            var foo1: String

            @Alpha @Delta @set:Beta var foo1: String
            """.trimIndent()
        @Suppress("ktlint:standard:max-line-length", "ktlint:standard:argument-list-wrapping")
        annotationOrderRuleAssertThat(code)
            .hasLintViolations(
                LintViolation(2, 1, "Annotation with use-site target '@set:Beta' should be sorted after all annotations without use-site target"),
                LintViolation(6, 8, "Annotation with use-site target '@set:Beta' should be sorted after all annotations without use-site target"),
            ).isFormattedAs(formattedCode)
    }

    @Test
    fun `Given an annotation with use-site target before a grouped annotation`() {
        val code =
            """
            @Alpha
            @set:Beta
            @[Delta Gamma]
            var foo1: String

            @Alpha @set:Beta @[Delta Gamma] var foo1: String
            """.trimIndent()
        val formattedCode =
            """
            @Alpha
            @[Delta Gamma]
            @set:Beta
            var foo1: String

            @Alpha @[Delta Gamma] @set:Beta var foo1: String
            """.trimIndent()
        @Suppress("ktlint:standard:max-line-length", "ktlint:standard:argument-list-wrapping")
        annotationOrderRuleAssertThat(code)
            .hasLintViolations(
                LintViolation(2, 1, "Annotation with use-site target '@set:Beta' should be sorted after all grouped annotations without use-site target"),
                LintViolation(6, 8, "Annotation with use-site target '@set:Beta' should be sorted after all grouped annotations without use-site target"),
            ).isFormattedAs(formattedCode)
    }

    @Test
    fun `Given a grouped annotation without use-site target and annotations incorrectly sorted`() {
        val code =
            """
            @[Beta Alpha]
            var foo1: String

            @[Beta Alpha] var foo2: String
            """.trimIndent()
        val formattedCode =
            """
            @[Alpha Beta]
            var foo1: String

            @[Alpha Beta] var foo2: String
            """.trimIndent()
        @Suppress("ktlint:standard:max-line-length", "ktlint:standard:argument-list-wrapping")
        annotationOrderRuleAssertThat(code)
            .hasLintViolations(
                LintViolation(1, 3, "Annotation 'Beta' in the annotation group '@[Beta Alpha]' should be sorted alphabetically"),
                LintViolation(4, 3, "Annotation 'Beta' in the annotation group '@[Beta Alpha]' should be sorted alphabetically"),
            ).isFormattedAs(formattedCode)
    }

    @Test
    fun `Given a grouped annotation with use-site target and annotations incorrectly sorted`() {
        val code =
            """
            @set:[Beta Alpha]
            var foo1: String

            @set:[Beta Alpha] var foo2: String
            """.trimIndent()
        val formattedCode =
            """
            @set:[Alpha Beta]
            var foo1: String

            @set:[Alpha Beta] var foo2: String
            """.trimIndent()
        @Suppress("ktlint:standard:max-line-length", "ktlint:standard:argument-list-wrapping")
        annotationOrderRuleAssertThat(code)
            .hasLintViolations(
                LintViolation(1, 7, "Annotation 'Beta' in the annotation group '@set:[Beta ...]' should be sorted alphabetically"),
                LintViolation(4, 7, "Annotation 'Beta' in the annotation group '@set:[Beta ...]' should be sorted alphabetically"),
            ).isFormattedAs(formattedCode)
    }

    @Test
    fun `Given unsorted annotation with use-site targets and annotations without use-site target`() {
        val code =
            """
            @Epsilon
            @[Gamma Alpha Beta]
            @set:Delta
            @Fox
            @get:[Psi Omega]
            var foo1: String

            @Epsilon @[Gamma Alpha Beta] @set:Delta @Fox @get:[Psi Omega] var foo2: String
            """.trimIndent()
        val formattedCode =
            """
            @Epsilon
            @Fox
            @[Alpha Beta Gamma]
            @get:[Omega Psi]
            @set:Delta
            var foo1: String

            @Epsilon @Fox @[Alpha Beta Gamma] @get:[Omega Psi] @set:Delta var foo2: String
            """.trimIndent()
        @Suppress("ktlint:standard:max-line-length", "ktlint:standard:argument-list-wrapping")
        annotationOrderRuleAssertThat(code)
            .hasLintViolations(
                LintViolation(2, 1, "Grouped annotation '@[Gamma Alp...]' should be sorted after all annotations without use-site target"),
                LintViolation(8, 10, "Grouped annotation '@[Gamma Alp...]' should be sorted after all annotations without use-site target"),
            ).isFormattedAs(formattedCode)
    }

    @Nested
    inner class `Given multiple annotation groups without use-site target` {
        @Test
        fun `Given multiple annotation groups without use-site target and the annotations in the first annotation group are not sorted`() {
            val code =
                """
                @[Gamma Alpha Beta]
                @[Delta Epsilon]
                fun foo1() {}

                @[Gamma Alpha Beta] @[Delta Epsilon] fun foo2() {}
                """.trimIndent()
            val formattedCode =
                """
                @[Delta Epsilon]
                @[Alpha Beta Gamma]
                fun foo1() {}

                @[Delta Epsilon] @[Alpha Beta Gamma] fun foo2() {}
                """.trimIndent()
            @Suppress("ktlint:standard:max-line-length", "ktlint:standard:argument-list-wrapping")
            annotationOrderRuleAssertThat(code)
                .hasLintViolations(
                    LintViolation(1, 3, "Annotation 'Gamma' in the annotation group '@[Gamma Alp...]' should be sorted alphabetically"),
                    LintViolation(5, 3, "Annotation 'Gamma' in the annotation group '@[Gamma Alp...]' should be sorted alphabetically"),
                ).isFormattedAs(formattedCode)
        }

        @Test
        fun `Given multiple annotation groups without use-site target and the annotations in the second annotation group are not sorted`() {
            val code =
                """
                @[Alpha Beta]
                @[Epsilon Delta]
                fun foo1() {}

                @[Alpha Beta] @[Epsilon Delta] fun foo2() {}
                """.trimIndent()
            val formattedCode =
                """
                @[Alpha Beta]
                @[Delta Epsilon]
                fun foo1() {}

                @[Alpha Beta] @[Delta Epsilon] fun foo2() {}
                """.trimIndent()
            @Suppress("ktlint:standard:max-line-length", "ktlint:standard:argument-list-wrapping")
            annotationOrderRuleAssertThat(code)
                .hasLintViolations(
                    LintViolation(2, 3, "Annotation 'Epsilon' in the annotation group '@[Epsilon D...]' should be sorted alphabetically"),
                    LintViolation(5, 17, "Annotation 'Epsilon' in the annotation group '@[Epsilon D...]' should be sorted alphabetically"),
                ).isFormattedAs(formattedCode)
        }

        @Test
        fun `Given multiple annotation groups without use-site target and the annotations in all groups are sorted correctly then emit no violation`() {
            val code =
                """
                @[Delta Epsilon]
                @[Alpha Beta]
                fun foo1() {}

                @[Delta Epsilon] @[Alpha Beta] fun foo2() {}
                """.trimIndent()
            val formattedCode =
                """
                @[Alpha Beta]
                @[Delta Epsilon]
                fun foo1() {}

                @[Alpha Beta] @[Delta Epsilon] fun foo2() {}
                """.trimIndent()
            @Suppress("ktlint:standard:max-line-length", "ktlint:standard:argument-list-wrapping")
            annotationOrderRuleAssertThat(code)
                .hasLintViolations(
                    LintViolation(1, 1, "Grouped annotation '@[Delta Eps...]' should be sorted after @[Alpha Beta]"),
                    LintViolation(5, 1, "Grouped annotation '@[Delta Eps...]' should be sorted after @[Alpha Beta]"),
                ).isFormattedAs(formattedCode)
        }
    }

    @Nested
    inner class `Given multiple annotation groups with same use-site target` {
        @Test
        fun `Given multiple annotation groups without use-site target and the annotations in the first annotation group are not sorted`() {
            val code =
                """
                @field:[Gamma Alpha Beta]
                @field:[Delta Epsilon]
                val foo1: String

                @field:[Gamma Alpha Beta] @field:[Delta Epsilon] val foo2: String
                """.trimIndent()
            val formattedCode =
                """
                @field:[Delta Epsilon]
                @field:[Alpha Beta Gamma]
                val foo1: String

                @field:[Delta Epsilon] @field:[Alpha Beta Gamma] val foo2: String
                """.trimIndent()
            @Suppress("ktlint:standard:max-line-length", "ktlint:standard:argument-list-wrapping")
            annotationOrderRuleAssertThat(code)
                .hasLintViolations(
                    LintViolation(1, 9, "Annotation 'Gamma' in the annotation group '@field:[Gam...]' should be sorted alphabetically"),
                    LintViolation(5, 9, "Annotation 'Gamma' in the annotation group '@field:[Gam...]' should be sorted alphabetically"),
                ).isFormattedAs(formattedCode)
        }

        @Test
        fun `Given a custom annotation order and multiple annotation groups without use-site target and the annotations in the first annotation group are not sorted`() {
            val code =
                """
                @field:[Delta Epsilon]
                @field:[Alpha Beta Gamma]
                val foo1: String

                @field:[Delta Epsilon] @field:[Alpha Beta Gamma] val foo2: String
                """.trimIndent()
            val formattedCode =
                """
                @field:[Gamma Alpha Beta]
                @field:[Delta Epsilon]
                val foo1: String

                @field:[Gamma Alpha Beta] @field:[Delta Epsilon] val foo2: String
                """.trimIndent()
            @Suppress("ktlint:standard:max-line-length", "ktlint:standard:argument-list-wrapping")
            annotationOrderRuleAssertThat(code)
                .withEditorConfigOverride(KTLINT_ANNOTATION_ORDERING_PROPERTY to "Gamma")
                .hasLintViolations(
                    LintViolation(2, 9, "Annotation 'Alpha' in the annotation group '@field:[Alp...]' should be sorted alphabetically according to the configured annotation order 'Gamma, *'"),
                    LintViolation(5, 32, "Annotation 'Alpha' in the annotation group '@field:[Alp...]' should be sorted alphabetically according to the configured annotation order 'Gamma, *'"),
                ).isFormattedAs(formattedCode)
        }

        @Test
        fun `Given multiple annotation groups without use-site target and the annotations in the second annotation group are not sorted`() {
            val code =
                """
                @field:[Alpha Beta]
                @field:[Epsilon Delta]
                val foo1: String

                @field:[Alpha Beta] @field:[Epsilon Delta] val foo2: String
                """.trimIndent()
            val formattedCode =
                """
                @field:[Alpha Beta]
                @field:[Delta Epsilon]
                val foo1: String

                @field:[Alpha Beta] @field:[Delta Epsilon] val foo2: String
                """.trimIndent()
            @Suppress("ktlint:standard:max-line-length", "ktlint:standard:argument-list-wrapping")
            annotationOrderRuleAssertThat(code)
                .hasLintViolations(
                    LintViolation(2, 9, "Annotation 'Epsilon' in the annotation group '@field:[Eps...]' should be sorted alphabetically"),
                    LintViolation(5, 29, "Annotation 'Epsilon' in the annotation group '@field:[Eps...]' should be sorted alphabetically"),
                ).isFormattedAs(formattedCode)
        }

        @Test
        fun `Given multiple annotation groups without use-site target and the annotations in all groups are sorted correctly then emit no violation`() {
            val code =
                """
                @field:[Delta Epsilon]
                @field:[Alpha Beta]
                val foo1: String

                @field:[Delta Epsilon] @field:[Alpha Beta] val foo2: String
                """.trimIndent()
            val formattedCode =
                """
                @field:[Alpha Beta]
                @field:[Delta Epsilon]
                val foo1: String

                @field:[Alpha Beta] @field:[Delta Epsilon] val foo2: String
                """.trimIndent()
            @Suppress("ktlint:standard:max-line-length", "ktlint:standard:argument-list-wrapping")
            annotationOrderRuleAssertThat(code)
                .hasLintViolations(
                    LintViolation(1, 1, "Grouped annotation '@field:[Del...]' should be sorted after @field:[Alp...]"),
                    LintViolation(5, 1, "Grouped annotation '@field:[Del...]' should be sorted after @field:[Alp...]"),
                ).isFormattedAs(formattedCode)
        }
    }

    @Test
    fun `Given a class with multiple unsorted annotations on a constructor parameter`() {
        val code =
            """
            class Foo(@Beta @Alpha val x: Int)
            """.trimIndent()
        val formattedCode =
            """
            class Foo(@Alpha @Beta val x: Int)
            """.trimIndent()
        annotationOrderRuleAssertThat(code)
            .hasLintViolation(1, 11, "Annotation '@Beta' should be sorted after '@Alpha'")
            .isFormattedAs(formattedCode)
    }

    @Test
    fun `Given some annotations with an EOL comment on a separate line in between then do not throw exception`() {
        val code =
            """
            @Alpha
            // Comment
            @Beta
            fun foo() {}
            """.trimIndent()
        annotationOrderRuleAssertThat(code)
            .hasLintViolationWithoutAutoCorrect(2, 1, "Unexpected EOL_COMMENT '// Comment' found before annotation '@Beta'")
            .doesNotChangeOriginalCode()
    }

    @KtlintDocumentationTest
    fun `Given multiple annotation groups without use-site target and the annotations in all groups are sorted correctly then emit no violation`() {
        val code =
            """
            @set:Lambda
            @get:[Kappa Gamma]
            @Delta
            @[Epsilon Beta]
            @Alpha
            val foo: String

            // With ktlint_annotation_ordering=Suppress,Deprecated
            @Deprecated("Use bar instead")
            @Suppress("FOO")
            @Alpha
            fun foo() {}

            // With `annotation` rule configured to allow multiple annotations on the same line
            @Beta @Alpha fun foo()
            @set:Lambda @get:[Kappa Gamma] @Delta @[Epsilon Beta] @Alpha val foo: String
            """.trimIndent()
        val formattedCode =
            """
            @Alpha
            @Delta
            @[Beta Epsilon]
            @get:[Gamma Kappa]
            @set:Lambda
            val foo: String

            // With ktlint_annotation_ordering=Suppress,Deprecated
            @Suppress("FOO")
            @Deprecated("Use bar instead")
            @Alpha
            fun foo() {}

            // With `annotation` rule configured to allow multiple annotations on the same line
            @Alpha @Beta fun foo()
            @Alpha @Delta @[Beta Epsilon] @get:[Gamma Kappa] @set:Lambda val foo: String
            """.trimIndent()
        @Suppress("ktlint:standard:max-line-length", "ktlint:standard:argument-list-wrapping")
        annotationOrderRuleAssertThat(code)
            .withEditorConfigOverride(KTLINT_ANNOTATION_ORDERING_PROPERTY to "Suppress,Deprecated")
            .isFormattedAs(formattedCode)
    }

    @Test
    fun `Given an annotation with use-site target before a grouped annotation with use-site target then sort them without throwing an exception`() {
        val code =
            """
            @set:Foo
            @get:[Alpha Beta]
            var foo = "foo"
            """.trimIndent()
        val formattedCode =
            """
            @get:[Alpha Beta]
            @set:Foo
            var foo = "foo"
            """.trimIndent()
        annotationOrderRuleAssertThat(code)
            .hasLintViolation(1, 1, "Annotation '@set:Foo' should be sorted after '@get:[Alpha...]'")
            .isFormattedAs(formattedCode)
    }
}
