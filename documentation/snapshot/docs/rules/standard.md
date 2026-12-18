## Annotation formatting

Multiple annotations should be on a separate line than the annotated declaration. Annotations with parameters should be on separate lines. Annotations should be followed by a space.

=== "[:material-heart:](#) Ktlint"

    ```kotlin
    // A single annotation (without parameters) is allowed on same line as annotated construct
    @FunctionalInterface class FooBar {
        @JvmField var foo: String
    
        @Test fun bar() {}
    }
    
    // A class or function parameter may have a single annotation with parameter(s) on the same line
    class Foo(
        @Path("fooId") val fooId: String,
        @NotNull("bar") bar: String,
    )
    
    // Multiple annotations (without parameters) are allowed on the same line
    @Foo @Bar
    class FooBar {
        @Foo @Bar
        var foo: String
    
        @Foo @Bar
        fun bar() {}
    }
    
    // An array of annotations (without parameters) is allowed on same line as annotated construct
    @[Foo Bar] class FooBar2 {
        @[Foo Bar] var foo: String
    
        @[Foo Bar] fun bar() {}
    }
    ```

=== "[:material-heart-off-outline:](#) Disallowed"

    ```kotlin
    // An annotation with parameter(s) is not allowed on same line as annotated construct
    @Suppress("Unused") class FooBar {
        @Suppress("Unused") var foo: String
        @Suppress("Unused") fun bar() {}
    }
    // Reports violations below:
    //    line 2, col 20: Expected newline after last annotation [standard:annotation]
    //    line 3, col 24: Expected newline after last annotation [standard:annotation]
    //    line 4, col 24: Expected newline after last annotation [standard:annotation]

    // Multiple annotation on same line as annotated construct are not allowed
    @Foo @Bar class FooBar {
        @Foo @Bar var foo: String
        @Foo @Bar fun bar() {}
    }
    // Reports violations below:
    //    line 2, col 10: Expected newline after last annotation [standard:annotation]
    //    line 3, col 14: Expected newline after last annotation [standard:annotation]
    //    line 4, col 14: Expected newline after last annotation [standard:annotation]
    ```

| Configuration setting                                                                                                                                                                                                                                                                         | ktlint_official | intellij_idea | android_studio |
|:----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|:---------------:|:-------------:|:--------------:|
| `ktlint_annotation_handle_annotations_with_parameters_same_as_annotations_without_parameters`<br/><i>Handle listed annotations identical to annotations without parameters. Value is a comma separated list of names without the `@` prefix. Use `*` for all annotations with parameters.</i> |     `unset`     |    `unset`    |    `unset`     |

Rule id: `standard:annotation`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:annotation")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_annotation = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_annotation = disabled
    ```

## Blank line between when-conditions

Consistently add or remove a blank line between when-conditions in a when-statement. A blank line is only added between when-conditions if the when-statement contains at least one multiline when-condition. If a when-statement only contains single line when-conditions, then the blank lines between the when-conditions are removed.

!!! note
    Ktlint uses `.editorconfig` property `ij_kotlin_line_break_after_multiline_when_entry` but applies it also on single line entries to increase consistency.

=== "[:material-heart:](#) Ktlint"

    ```kotlin
    // When condition with only single line where clauses
    // Additional '.editorconfig' settings:
    //     ij_kotlin_line_break_after_multiline_when_entry = true
    val foo1 =
        when (bar) {
            BAR1 -> "bar1"
            BAR2 -> "bar2"
            else -> null
        }

    // When condition with at least one where clauses between braces
    // Additional '.editorconfig' settings:
    //     ij_kotlin_line_break_after_multiline_when_entry = true
    val foo2 =
        when (bar) {
            BAR1 -> "bar1"

            BAR2 -> {
                "bar2"
            }

            else -> null
        }

    // When condition with a where clause preceded by a comment
    // Additional '.editorconfig' settings:
    //     ij_kotlin_line_break_after_multiline_when_entry = true
    val foo3 =
        when (bar) {
            BAR1 -> "bar1"

            // BAR2 comment
            BAR2 -> "bar2"

            else -> null
        }

    // When condition with at least one where clauses between braces
    // Additional '.editorconfig' settings:
    //     ij_kotlin_line_break_after_multiline_when_entry = false
    val foo4 =
        when (bar) {
            BAR1 -> "bar1"
            BAR2 -> {
                "bar2"
            }
            else -> null
        }
    ```

=== "[:material-heart-off-outline:](#) Disallowed"

    ```kotlin
    // When condition with only single line where clauses
    // Additional '.editorconfig' settings:
    //     ij_kotlin_line_break_after_multiline_when_entry = true
    val foo1 =
        when (bar) {
            BAR1 -> "bar1"

            BAR2 -> "bar2"

            else -> null
        }
    // Reports violations below:
    //    line 7, col 1: Unexpected blank lines between when-condition if all when-conditions are single lines [standard:blank-line-between-when-conditions]
    //    line 9, col 1: Unexpected blank lines between when-condition if all when-conditions are single lines [standard:blank-line-between-when-conditions]

    // When condition with at least one where clauses between braces
    // Additional '.editorconfig' settings:
    //     ij_kotlin_line_break_after_multiline_when_entry = true
    val foo2 =
        when (bar) {
            BAR1 -> "bar1"
            BAR2 -> {
                "bar2"
            }

            else -> null
        }
    // Reports violations below:
    //    line 7, col 1: Add a blank line between all when-conditions in case at least one multiline when-condition is found in the statement [standard:blank-line-between-when-conditions]

    // When condition with a where clause preceded by a comment
    // Additional '.editorconfig' settings:
    //     ij_kotlin_line_break_after_multiline_when_entry = true
    val foo3 =
        when (bar) {
            BAR1 -> "bar1"
            // BAR2 comment
            BAR2 -> "bar2"
            else -> null
        }
    // Reports violations below:
    //    line 7, col 1: Add a blank line between all when-conditions in case at least one multiline when-condition is found in the statement [standard:blank-line-between-when-conditions]
    //    line 9, col 1: Add a blank line between all when-conditions in case at least one multiline when-condition is found in the statement [standard:blank-line-between-when-conditions]

    // When condition with at least one where clauses between braces
    // Additional '.editorconfig' settings:
    //     ij_kotlin_line_break_after_multiline_when_entry = false
    val foo4 =
        when (bar) {
            BAR1 -> "bar1"
            BAR2 -> {
                "bar2"
            }

            else -> null
        }
    // Reports violations below:
    //    line 10, col 1: Unexpected blank lines between when-condition if all when-conditions are single lines [standard:blank-line-between-when-conditions]
    ```

| Configuration setting                                                                                                                                                                                                    | ktlint_official | intellij_idea | android_studio |
|:-------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|:---------------:|:-------------:|:--------------:|
| `ij_kotlin_line_break_after_multiline_when_entry`<br/><i>Despite its name, forces a blank line between single line and multiline when-entries when at least one multiline when-entry is found in the when-statement.</i> |     `true`      |    `true`     |     `true`     |

Rule id: `standard:blank-line-between-when-conditions`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:blank-line-between-when-conditions")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_blank-line-between-when-conditions = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_blank-line-between-when-conditions = disabled
    ```

## Binary expression wrapping

Wraps binary expression at the operator reference whenever the binary expression does not fit on the line. In case the binary expression is nested, the expression is evaluated from outside to inside. If the left and right hand sides of the binary expression, after wrapping, fit on a single line then the inner binary expressions will not be wrapped. If one or both inner binary expression still do not fit on a single after wrapping of the outer binary expression, then each of those inner binary expressions will be wrapped.

=== "[:material-heart:](#) Ktlint"

    ```kotlin
    // A function with a complex if statement that does not fit on a single line
    // Assume that the last allowed character is
    // at the X character on the right                           X
    fun foo() {
        if ((leftHandSideExpression && rightHandSideExpression) ||
            (
                leftHandSideLongExpression &&
                    rightHandSideExpression
            )
        ) {
            // do something
        }
    }
    ```

=== "[:material-heart-off-outline:](#) Disallowed"

    ```kotlin
    // A function with a complex if statement that does not fit on a single line
    // Assume that the last allowed character is
    // at the X character on the right                           X
    fun foo() {
        if ((leftHandSideExpression && rightHandSideExpression) || (leftHandSideLongExpression && rightHandSideExpression)) {
            // do something
        }
    }
    // Reports violations below:
    //    line 5, col 63: Line is exceeding max line length. Break line after '||' in binary expression [standard:binary-expression-wrapping]
    //    line 5, col 63: Exceeded max line length (62) [standard:max-line-length]
    //    line 5, col 94: Line is exceeding max line length. Break line after '&&' in binary expression [standard:binary-expression-wrapping]
    ```

| Configuration setting                                                                                                                                                                                                         | ktlint_official | intellij_idea | android_studio |
|:------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|:---------------:|:-------------:|:--------------:|
| `max_line_length`<br/><i>Maximum length of a (regular) line. This property is ignored in case the `max-line-length` rule is disabled, or when using Ktlint via a third party integration that does not provide this rule.</i> |       140       |     `off`     |     `100`      |

Rule id: `standard:binary-expression-wrapping`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:binary-expression-wrapping")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_binary-expression-wrapping = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_binary-expression-wrapping = disabled
    ```

## Blank line before declarations

Requires a blank line before any class or function declaration. No blank line is required between the class signature and the first declaration in the class. In a similar way, a blank line is required before any list of top level or class properties. No blank line is required before local properties or between consecutive properties.

!!! note
    This rule is not applicable for code style `intellij_idea`.

=== "[:material-heart:](#) Ktlint (ktlint_official, android_studio)"

    ```kotlin
    // Top level property declarations do not need to be separated with blank line
    const val FOO_1 = "foo1"
    const val FOO_2 = "foo2"

    // Class with mixed declarations
    class FooBar {
        val foo2 = "foo2"
        val foo3 = "foo3"

        fun bar1() {
            val foo4 = "foo4"
            val foo5 = "foo5"
        }

        fun bar2() = "bar"

        val foo6 = "foo3"
        val foo7 = "foo4"

        enum class Foo
    }
    ```

=== "[:material-heart-off-outline:](#) Disallowed (ktlint_official, android_studio)"

    ```kotlin
    // Class with mixed declarations
    class FooBar {
        val foo2 = "foo2"
        val foo3 = "foo3"
        fun bar1() {
            val foo4 = "foo4"
            val foo5 = "foo5"
        }
        fun bar2() = "bar"
        val foo6 = "foo3"
        val foo7 = "foo4"
        enum class Foo
    }
    // Reports violations below:
    //    line 5, col 5: Expected a blank line for this declaration [standard:blank-line-before-declaration]
    //    line 9, col 5: Expected a blank line for this declaration [standard:blank-line-before-declaration]
    //    line 10, col 5: Expected a blank line for this declaration [standard:blank-line-before-declaration]
    //    line 12, col 5: Expected a blank line for this declaration [standard:blank-line-before-declaration]
    ```

Rule id: `standard:blank-line-before-declaration`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:blank-line-before-declaration")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_blank-line-before-declaration = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_blank-line-before-declaration = disabled
    ```

!!! Note
    This rule is only run when `ktlint_code_style` is set to `ktlint_official` or `android_studio` or when the rule is enabled explicitly.

## Block comment initial star alignment

Lines in a block comment which (excluding the indentation) start with a `*` should have this `*` aligned with the `*` in the opening of the block comment.
This rule only applies when the opening `/*` is the first non-whitespace element on its line.

=== "[:material-heart:](#) Ktlint"

    ```kotlin
    /*
     * This comment is formatted well.
     */
    ```

=== "[:material-heart-off-outline:](#) Disallowed"

    ```kotlin
    /*
          * This comment is not formatted well.
        */
    // Reports violations below:
    //    line 2, col 8: Initial star should align with start of block comment [standard:block-comment-initial-star-alignment]
    //    line 3, col 6: Initial star should align with start of block comment [standard:block-comment-initial-star-alignment]
    ```

Rule id: `standard:block-comment-initial-star-alignment`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:block-comment-initial-star-alignment")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_block-comment-initial-star-alignment = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_block-comment-initial-star-alignment = disabled
    ```

## Chain method continuation

In a multiline method chain, the chain operators (`.` or `?.`) have to be aligned with each other.

Multiple chained methods on a single line are allowed as long as the maximum line length, and the maximum number of chain operators are not exceeded. Under certain conditions, it is allowed that the expression before the first and/or the expression after the last chain operator is a multiline expression.

The `.` in `java.class` is ignored when wrapping on chain operators.

!!! warning
    A binary expression for which the left and/or right operand consist of a method chain are currently being ignored by this rule. Please reach out, if you can help to determine what the best strategy is to deal with such kind of expressions.

=== "[:material-heart:](#) Ktlint"

    ```kotlin
    // Method chain with chain operators at start of line and continuing on same line as closing brace of previous element in chain
    val foo1 =
        listOf(1, 2, 3)
            .filter { it > 2 }!!
            .takeIf { it > 2 }
            .map {
                it * it
            }?.map {
                it * it
            }

    // Method chain with all chains on the same line
    val foo3 =
        foo().bar().map {
            it.foobar()
        }

    // Method chain with "trimIndent()" and remaining chains on same line as closing """
    val foo4 =
        """
        Some text
        """.trimIndent().foo().bar()

    // Method chain with "trimIndent()" on same line as closing """. Remaining chains on separate lines
    val foo4 =
        """
        Some text
        """.trimIndent()
          .foo()
          .bar()
    ```

=== "[:material-heart-off-outline:](#) Disallowed"

    ```kotlin
    // Method chain with chain operators at the end of the line
    val foo1 =
        listOf(1, 2, 3).
            filter { it > 2 }!!.
            takeIf { it > 2 }.
            map {
                it * it
            }?.
            map {
                it * it
            }
    // Reports violations below:
    //    line 3, col 20: Expected newline before '.' [standard:chain-method-continuation]
    //    line 3, col 20: Unexpected newline after '.' [standard:chain-method-continuation]
    //    line 4, col 28: Expected newline before '.' [standard:chain-method-continuation]
    //    line 4, col 28: Unexpected newline after '.' [standard:chain-method-continuation]
    //    line 5, col 26: Expected newline before '.' [standard:chain-method-continuation]
    //    line 5, col 26: Unexpected newline after '.' [standard:chain-method-continuation]
    //    line 8, col 11: Unexpected newline after '?.' [standard:chain-method-continuation]

    // Method chain with chain operator not after closing brace of previous element in chain
    val foo2 =
        listOf(1, 2, 3)
            .filter {
                it > 2
            }
            .map {
                2 * it
            }
            ?.map {
                2 * it
            }
    // Reports violations below:
    //    line 7, col 9: Unexpected newline before '.' [standard:chain-method-continuation]
    //    line 10, col 9: Unexpected newline before '?.' [standard:chain-method-continuation]

    // Method chain with element not starting on new line
    val foo3 = 
        foo()
        .bar().map {
            it.foobar()
        }
    // Reports violations below:
    //    line 4, col 11: Expected newline before '.' [standard:chain-method-continuation]

    // Method chain with element after "trimIndent()" not starting on new line
    val foo5 =
        """
        Some text
        """.trimIndent().foo()
            .bar()
    // Reports violations below:
    //    line 5, col 21: Expected newline before '.' [standard:chain-method-continuation]
    ```

| Configuration setting                                                                                                                                                                                                                                                                                                                                                                                  | ktlint_official | intellij_idea | android_studio |
|:-------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|:---------------:|:-------------:|:--------------:|
| `ktlint_chain_method_rule_force_multiline_when_chain_operator_count_greater_or_equal_than`<br/><i>Force wrapping of chained methods in case an expression contains at least the specified number of chain operators. If a chained method contains nested expressions, the chain operators of the inner expression are not taken into account. Use value `unset` (default) to disable this setting.</i> |        4        |       4       |       4        |
| `max_line_length`<br/><i>Maximum length of a (regular) line. This property is ignored in case the `max-line-length` rule is disabled, or when using Ktlint via a third party integration that does not provide this rule.</i>                                                                                                                                                                          |       140       |     `off`     |     `100`      |


Rule id: `standard:chain-method-continuation`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:chain-method-continuation")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_chain-method-continuation = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_chain-method-continuation = disabled
    ```

!!! Note
    This rule is only run when `ktlint_code_style` is set to `ktlint_official` or when the rule is enabled explicitly.

## Class signature

Rewrites the class signature to a consistent format respecting the `.editorconfig` property `max_line_length` if set. In the `ktlint_official` code style all class parameters are wrapped by default. Set `.editorconfig` property `ktlint_class_signature_rule_force_multiline_when_parameter_count_greater_or_equal_than` to a value greater than 1 to allow classes with a few parameters to be placed on a single line.
The other code styles allow an infinite amount of parameters on the same line (as long as the `max_line_length` is not exceeded) unless `.editorconfig` property `ktlint_class_signature_rule_force_multiline_when_parameter_count_greater_or_equal_than` is set explicitly.

=== "[:material-heart:](#) Ktlint (ktlint_official)"

    ```kotlin
    // Class without parameters
    class Foo0
    
    // Class with single parameter
    // Assume that the last allowed character is
    // at the X character on the right           X
    class Foo1(
        a: Any,
    )
    
    // Class with multiple parameters
    // Assume that the last allowed character is
    // at the X character on the right           X
    class Foo2(
        a: Any,
        b: Any,
    )
    
    // Class with multiple parameters, including an annotated parameter
    // Assume that the last allowed character is
    // at the X character on the right           X
    class Foo3(
        @Foo a: Any,
        b: Any,
        c: Any,
    )
    
    // Class with multiple parameters and super type with parameters
    // Assume that the last allowed character is
    // at the X character on the right           X
    class Foo4(
        a: Any,
        b: Any,
        c: Any,
    ) : FooBar(a, c)
    
    // Class without parameters and super type with parameters
    // Assume that the last allowed character is
    // at the X character on the right           X
    class Foo5 :
        FooBar(
            "bar1",
            "bar2",
        ) {
        // body
    }
    
    // Class and super type with a multiline parameter list
    // Assume that the last allowed character is
    // at the X character on the right           X
    class Foo6(
        val bar1: Bar,
        val bar2: Bar,
    ) : FooBar(
            bar1,
            bar2,
        ) {
        // body
    }
    
    // Class with multiple super types, including a multiline parameter list
    // Assume that the last allowed character is
    // at the X character on the right           X
    class Foo7(
        val bar1: Bar,
        val bar2: Bar,
    ) : FooBar(
            bar1,
            bar2,
        ),
        BarFoo1,
        BarFoo2 {
        // body
    }
    
    // Class with explicit constructor and multiple super types
    // Assume that the last allowed character is
    // at the X character on the right           X
    class Foo8
        constructor(
            val bar1: Bar,
            val bar2: Bar,
        ) : FooBar(bar1, bar2),
            BarFoo1,
            BarFoo2 {
            // body
        }
    ```

=== "[:material-heart-off-outline:](#) Disallowed (ktlint_official)"

    ```kotlin
    // Class without parameters
    class Foo0()
    // Reports violations below:
    //    line 2, col 11: No parenthesis expected [standard:class-signature]

    // Class with single parameter
    // Assume that the last allowed character is
    // at the X character on the right           X
    class Foo1(a: Any)
    // Reports violations below:
    //    line 4, col 12: Newline expected after opening parenthesis [standard:class-signature]
    //    line 4, col 18: Newline expected before closing parenthesis [standard:class-signature]

    // Class with multiple parameters
    // Assume that the last allowed character is
    // at the X character on the right           X
    class Foo2(a: Any, b: Any)
    // Reports violations below:
    //    line 4, col 12: Newline expected after opening parenthesis [standard:class-signature]
    //    line 4, col 20: Parameter should start on a newline [standard:class-signature]
    //    line 4, col 26: Newline expected before closing parenthesis [standard:class-signature]

    // Class with multiple parameters, including an annotated parameter
    // Assume that the last allowed character is
    // at the X character on the right           X
    class Foo3(@Foo a: Any, b: Any, c: Any)
    // Reports violations below:
    //    line 4, col 12: Newline expected after opening parenthesis [standard:class-signature]
    //    line 4, col 25: Parameter should start on a newline [standard:class-signature]
    //    line 4, col 33: Parameter should start on a newline [standard:class-signature]
    //    line 4, col 39: Newline expected before closing parenthesis [standard:class-signature]

    // Class with multiple parameters and super type with parameters
    // Assume that the last allowed character is
    // at the X character on the right           X
    class Foo4(a: Any, b: Any, c: Any) : FooBar(a, c)
    // Reports violations below:
    //    line 4, col 12: Newline expected after opening parenthesis [standard:class-signature]
    //    line 4, col 20: Parameter should start on a newline [standard:class-signature]
    //    line 4, col 28: Parameter should start on a newline [standard:class-signature]
    //    line 4, col 34: Newline expected before closing parenthesis [standard:class-signature]
    //    line 4, col 47: Exceeded max line length (46) [standard:max-line-length]

    // Class without parameters and super type with parameters
    // Assume that the last allowed character is
    // at the X character on the right           X
    class Foo5 : FooBar(
        "bar1",
        "bar2",
    ) {
        // body
    }
    // Reports violations below:
    //    line 4, col 14: Super type should start on a newline [standard:class-signature]

    // Class and super type with a multiline parameter list
    // Additional '.editorconfig' settings:
    //     ktlint_standard_indent = enabled
    // Assume that the last allowed character is
    // at the X character on the right           X
    class Foo6(val bar1: Bar, val bar2: Bar) :
    FooBar(
        bar1,
        bar2,
    ) {
        // body
    }
    // Reports violations below:
    //    line 6, col 12: Newline expected after opening parenthesis [standard:class-signature]
    //    line 6, col 27: Parameter should start on a newline [standard:class-signature]
    //    line 6, col 40: Newline expected before closing parenthesis [standard:class-signature]
    //    line 7, col 1: Expected single space before the super type [standard:class-signature]
    //    line 7, col 1: Unexpected indentation (0) (should be 4) [standard:indent]
    //    line 8, col 1: Unexpected indentation (4) (should be 8) [standard:indent]
    //    line 9, col 1: Unexpected indentation (4) (should be 8) [standard:indent]
    //    line 10, col 1: Unexpected indentation (0) (should be 4) [standard:indent]

    // Class with multiple super types, including a multiline parameter list
    // Additional '.editorconfig' settings:
    //     ktlint_standard_indent = enabled
    // Assume that the last allowed character is
    // at the X character on the right           X
    class Foo7(val bar1: Bar, val bar2: Bar) : FooBar(
        bar1,
        bar2,
    ), BarFoo1, BarFoo2 {
        // body
    }
    // Reports violations below:
    //    line 6, col 12: Newline expected after opening parenthesis [standard:class-signature]
    //    line 6, col 27: Parameter should start on a newline [standard:class-signature]
    //    line 6, col 40: Newline expected before closing parenthesis [standard:class-signature]
    //    line 6, col 44: Super type should start on a newline [standard:class-signature]
    //    line 9, col 4: Super type should start on a newline [standard:class-signature]
    //    line 9, col 13: Super type should start on a newline [standard:class-signature]
    //    line 6, col 47: Exceeded max line length (46) [standard:max-line-length]

    // Class with explicit constructor and multiple super types
    // Assume that the last allowed character is
    // at the X character on the right           X
    class Foo8
        constructor(val bar1: Bar, val bar2: Bar) :
        FooBar(bar1, bar2),
            BarFoo1,
            BarFoo2 {
            // body
        }
    // Reports violations below:
    //    line 5, col 17: Newline expected after opening parenthesis [standard:class-signature]
    //    line 5, col 32: Parameter should start on a newline [standard:class-signature]
    //    line 5, col 45: Newline expected before closing parenthesis [standard:class-signature]
    //    line 5, col 47: Exceeded max line length (46) [standard:max-line-length]
    ```

=== "[:material-heart:](#) Ktlint (intellij_idea, android_studio)"

    ```kotlin
    // Class without parameters
    class Foo0
    
    // Class with single parameter not fitting on a single line
    // Assume that the last allowed character is
    // at the X character on the right           X
    class Foo1(
        aVeryLonggggggggggggggggggggggg: Any
    )
    
    // Class with single parameter fitting on a single line
    // Assume that the last allowed character is
    // at the X character on the right           X
    class Foo2(a: Any)
    
    // Class with multiple parameters not fitting on a single line
    // Assume that the last allowed character is
    // at the X character on the right           X
    class Foo3(
        aVeryLonggggggggggggggg: Any,
        b: Any
    )
    
    // Class with multiple parameters fitting on a single line
    // Assume that the last allowed character is
    // at the X character on the right           X
    class Foo4(a: Any, b: Any)
    
    // Class with multiple parameters, including an annotated parameter fitting on a single line
    // Assume that the last allowed character is
    // at the X character on the right           X
    class Foo5(@Foo a: Any, b: Any, c: Any)
    
    // Class with multiple parameters and super type on separate line as it does not fit
    // Assume that the last allowed character is
    // at the X character on the right           X
    class Foo6(a: Any, b: Any, c: Any) :
        FooBar(a, c)
    
    // Class with a long super type name and having parameters not fitting on a single line
    // Assume that the last allowed character is
    // at the X character on the right           X
    class Foo7 :
        FooBarrrrrrrrrrrrrrrrrrrrrrrrrrrrrrrrrrrrrrrrrrrr(
            "bar1",
            "bar2"
        ) {
        // body
    }
    
    // Class and super type having parameters not fitting on a single line
    // Assume that the last allowed character is
    // at the X character on the right           X
    class Foo8(val bar1: Bar, val bar2: Bar) :
        FooBar(
            bar1,
            bar2
        ) {
        // body
    }
    
    // Class with a long parameter name, and super type having parameters, not fitting on a single line
    // Assume that the last allowed character is
    // at the X character on the right           X
    class Foo9(
        val aVeryLonggggggggggggggg: Bar,
        val bar2: Bar
    ) : FooBar(
        bar1,
        bar2
    ) {
        // body
    }
    
    // Class with multiple super types, not fitting on a single line
    // Assume that the last allowed character is
    // at the X character on the right           X
    class Foo10(val bar1: Bar, val bar2: Bar) :
        FooBar(
            bar1,
            bar2
        ),
        BarFoo1,
        BarFoo2 {
        // body
    }
    
    // Class with explicit constructor, not fitting on a single line
    // Assume that the last allowed character is
    // at the X character on the right           X
    class Foo11
    constructor(
        val bar1: Bar,
        val bar2: Bar
    ) : FooBar(bar1, bar2),
        BarFoo1,
        BarFoo2 {
        // body
    } 
    ```

=== "[:material-heart-off-outline:](#) Disallowed (intellij_idea, android_studio)"

    ```kotlin
    // Class without parameters has unnecessary parentheses
    class Foo0()
    // Reports violations below:
    //    line 2, col 11: No parenthesis expected [standard:class-signature]

    // Class with single parameter not fitting on a single line
    // Assume that the last allowed character is
    // at the X character on the right           X
    class Foo1(aVeryLonggggggggggggggggggggggg: Any)
    // Reports violations below:
    //    line 4, col 12: Newline expected after opening parenthesis [standard:class-signature]
    //    line 4, col 48: Newline expected before closing parenthesis [standard:class-signature]
    //    line 4, col 47: Exceeded max line length (46) [standard:max-line-length]

    // Class with multiple parameters not fitting on a single line
    // Assume that the last allowed character is
    // at the X character on the right           X
    class Foo3(aVeryLonggggggggggggggg: Any, b: Any)
    // Reports violations below:
    //    line 4, col 12: Newline expected after opening parenthesis [standard:class-signature]
    //    line 4, col 42: Parameter should start on a newline [standard:class-signature]
    //    line 4, col 48: Newline expected before closing parenthesis [standard:class-signature]
    //    line 4, col 47: Exceeded max line length (46) [standard:max-line-length]
    
    // Class with multiple parameters and super type on separate line as it does not fit
    // Assume that the last allowed character is
    // at the X character on the right           X
    class Foo6(a: Any, b: Any, c: Any) : FooBar(a, c)
    // Reports violations below:
    //    line 4, col 38: Super type should start on a newline [standard:class-signature]
    //    line 4, col 47: Exceeded max line length (46) [standard:max-line-length]

    // Class with a long super type name and having parameters not fitting on a single line
    // Assume that the last allowed character is
    // at the X character on the right           X
    class Foo7 : FooBarrrrrrrrrrrrrrrrrrrrrrrrrrrrrrrrrrrrrrrrrrrr("bar1", "bar2") {
        // body
    }
    // Reports violations below:
    //    line 4, col 14: Super type should start on a newline [standard:class-signature]
    //    line 4, col 47: Exceeded max line length (46) [standard:max-line-length]

    // Class and super type having parameters not fitting on a single line
    // Assume that the last allowed character is
    // at the X character on the right           X
    class Foo8(val bar1: Bar, val bar2: Bar) : FooBar(bar1, bar2) {
        // body
    }
    // Reports violations below:
    //    line 4, col 44: Super type should start on a newline [standard:class-signature]
    //    line 4, col 47: Exceeded max line length (46) [standard:max-line-length]

    // Class with a long parameter name, and super type having parameters, not fitting on a single line
    // Assume that the last allowed character is
    // at the X character on the right           X
    class Foo9(val aVeryLonggggggggggggggg: Bar, val bar2: Bar) : FooBar(bar1, bar2) {
        // body
    }
    // Reports violations below:
    //    line 4, col 12: Newline expected after opening parenthesis [standard:class-signature]
    //    line 4, col 46: Parameter should start on a newline [standard:class-signature]
    //    line 4, col 59: Newline expected before closing parenthesis [standard:class-signature]
    //    line 4, col 47: Exceeded max line length (46) [standard:max-line-length]
 
    // Class with multiple super types, not fitting on a single line
    // Assume that the last allowed character is
    // at the X character on the right           X
    class Foo10(val bar1: Bar, val bar2: Bar) : FooBar(bar1, bar2), BarFoo1, BarFoo2 {
        // body
    }
    // Reports violations below:
    //    line 4, col 45: Super type should start on a newline [standard:class-signature]
    //    line 4, col 65: Super type should start on a newline [standard:class-signature]
    //    line 4, col 74: Super type should start on a newline [standard:class-signature]
    //    line 4, col 47: Exceeded max line length (46) [standard:max-line-length]

    // Class with explicit constructor, not fitting on a single line
    // Assume that the last allowed character is
    // at the X character on the right           X
    class Foo11 constructor(val bar1: Bar, val bar2: Bar) : FooBar(bar1, bar2), BarFoo1, BarFoo2 {
        // body
    } 
    // Reports violations below:
    //    line 4, col 25: Newline expected after opening parenthesis [standard:class-signature]
    //    line 4, col 40: Parameter should start on a newline [standard:class-signature]
    //    line 4, col 53: Newline expected before closing parenthesis [standard:class-signature]
    //    line 4, col 57: Super type should start on a newline [standard:class-signature]
    //    line 4, col 77: Super type should start on a newline [standard:class-signature]
    //    line 4, col 86: Super type should start on a newline [standard:class-signature]
    //    line 4, col 47: Exceeded max line length (46) [standard:max-line-length]
    ```

| Configuration setting                                                                                                                                                                                                                                                                                                                       | ktlint_official | intellij_idea | android_studio |
|:--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|:---------------:|:-------------:|:--------------:|
| `ktlint_class_signature_rule_force_multiline_when_parameter_count_greater_or_equal_than`<br/><i>Force wrapping of the parameters of the class signature in case it contains at least the specified number of parameters, even in case the entire class signature would fit on a single line. Use value `unset` to disable this setting.</i> |        1        |    `unset`    |    `unset`     |
| `max_line_length`<br/><i>Maximum length of a (regular) line. This property is ignored in case the `max-line-length` rule is disabled, or when using Ktlint via a third party integration that does not provide this rule.</i>                                                                                                               |       140       |     `off`     |     `100`      |

Rule id: `standard:class-signature`

!!! warn
    For code styles `android_studio` and `intellij_idea` this rule rewrites multiline class signature to a single line class signature in case the entire class signature fits on a single line by default. In case you want to leave it to the discretion of the developer to decider whether a single or a multiline class signature is used, please suppress or disable this rule.

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:class-signature")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_class-signature = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_class-signature = disabled
    ```

## Enum entry

Enum entry names should be uppercase underscore-separated or upper camel-case separated.

=== "[:material-heart:](#) Ktlint"

    ```kotlin
    // Enum with valid entry values
    enum class Bar {
        FOO,
        Foo,
        FOO_BAR,
        FooBar,
    }

    // Enum with invalid entry values (only CamelCase allowed)
    // Additional '.editorconfig' settings:
    //     ktlint_enum_entry_name_casing = camel_cases
    enum class Bar2 {
        Foo,
        Bar,
        FooBar
    }
    ```

=== "[:material-heart-off-outline:](#) Disallowed"

    ```kotlin
    // Enum with invalid entry values
    enum class Bar1 {
        foo,
        bAr,
        Foo_Bar,
    }
    // Reports violations below:
    //    line 3, col 5: Enum entry name should be uppercase underscore-separated names like "ENUM_ENTRY" or upper camel-case like "EnumEntry" [standard:enum-entry-name-case]
    //    line 4, col 5: Enum entry name should be uppercase underscore-separated names like "ENUM_ENTRY" or upper camel-case like "EnumEntry" [standard:enum-entry-name-case]
    //    line 5, col 5: Enum entry name should be uppercase underscore-separated names like "ENUM_ENTRY" or upper camel-case like "EnumEntry" [standard:enum-entry-name-case]

    // Enum with invalid entry values (only CamelCase allowed)
    // Additional '.editorconfig' settings:
    //     ktlint_enum_entry_name_casing = camel_cases
    enum class Bar2 {
        foo,
        bAr,
        Foo_Bar,
        FooBar
    }
    // Reports violations below:
    //    line 5, col 5: Enum entry name should be upper camel-case like "EnumEntry" [standard:enum-entry-name-case]
    //    line 6, col 5: Enum entry name should be upper camel-case like "EnumEntry" [standard:enum-entry-name-case]
    //    line 7, col 5: Enum entry name should be upper camel-case like "EnumEntry" [standard:enum-entry-name-case]
    ```

| Configuration setting                                                                                                                                                                                                                                                                                                                                                                                                           |    ktlint_official     |     intellij_idea      |     android_studio     |
|:--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|:----------------------:|:----------------------:|:----------------------:|
| `ktlint_enum_entry_name_casing`</br><i>Choose any of `upper_cases` (an enum entry may only contain uppercases, and underscores, and digits, and diacritics on letters and strokes), `camel_cases` (an enum entry may only contain CamelCase values, including digits, and diacritics on letters and strokes), or `upper_or_camel_case` (allows mixing of uppercase and CamelCase entries as per Kotlin Coding Conventions).</i> | `upper_or_camel_cases` | `upper_or_camel_cases` | `upper_or_camel_cases` |

Rule id: `standard:enum-entry-name-case`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:enum-entry-name-case")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_enum-entry-name-case = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_enum-entry-name-case = disabled
    ```

## File name

A file containing only one visible (e.g. non-private) class, and visible declarations related to that class only, should be named according to that element. The same applies if the file does not contain a visible class but exactly one type alias or one object declaration. Otherwise, the PascalCase notation should be used.

Rule id: `standard:filename`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:filename")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_filename = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_filename = disabled
    ```

## Final newline

Ensures consistent usage of a newline at the end of each file.

| Configuration setting  | ktlint_official | intellij_idea | android_studio |
|:-----------------------|:---------------:|:-------------:|:--------------:|
| `insert_final_newline` |     `true`      |    `true`     |     `true`     |

Rule id: `standard:final-newline`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:final-newline")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_final-newline = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_final-newline = disabled
    ```

## Function expression body

Rewrites a function body only containing a `return` or `throw` expression to an expression body.

!!! note
    If the function body contains a comment, it is not rewritten to an expression body.

=== "[:material-heart:](#) Ktlint"

    ```kotlin
    // Function body expession without explicit return type
    fun foo1() = "foo"

    // Function body expession with explicit return type
    fun foo2(): String = "foo"

    // Function body expession with 'Unit' return type throwing an exception
    fun foo3(): Unit = throw IllegalArgumentException("some message")

    // Function body expession with explicit return type throwing an exception
    fun foo4(): Foo = throw IllegalArgumentException("some message")

    // Function body with EOL comment after return statement 
    fun foo5() {
        return "foo" // some comment
    }

    // Function body with block comment before return statement 
    fun foo6(): String {
        /* some comment */
        return "foo"
    }

    // Function body with block comment after throwing exception 
    fun foo7() {
        throw IllegalArgumentException("some message")
        /* some comment */
    }

    // Function body with EOL comment after throwing exception 
    fun foo8(): Foo {
        throw IllegalArgumentException("some message")
        // some comment
    }
    ```

=== "[:material-heart-off-outline:](#) Disallowed"

    ```kotlin
    // Function body with return statement only should be replaced with expression
    fun foo1(): String {
        return "foo"
    }
    // Reports violations below:
    //    line 2, col 20: Function body should be replaced with body expression [standard:function-expression-body]

    // Function without return type, and body containing a single throw statement only should be replaced with expression
    fun foo3() {
        throw IllegalArgumentException("some message")
    }
    // Reports violations below:
    //    line 2, col 12: Function body should be replaced with body expression [standard:function-expression-body]

    // Function with return type, and body containing a single throw statement only should be replaced with expression
    fun foo4(): Foo {
        throw IllegalArgumentException("some message")
    }
    // Reports violations below:
    //    line 2, col 17: Function body should be replaced with body expression [standard:function-expression-body]
    ```

Rule id: `standard:function-expression-body`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:function-expression-body")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_function-expression-body = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_function-expression-body = disabled
    ```

## Function literal

Enforces the parameters of a function literal and the arrow to be written on the same line as the opening brace if the maximum line length is not exceeded. In case the parameters are wrapped to multiple lines then this is respected.

If the function literal contains multiple parameters and at least one parameter other than the first parameter starts on a new line than all parameters and the arrow are wrapped to separate lines.

=== "[:material-heart:](#) Ktlint (ktlint_official)"

    ```kotlin
    // Single line function literal without parameters
    val foobar1 = { foo + bar }

    // Multiline function literal without parameters
    val foobar2 =
        {
            foo + bar
        }

    // Multiline function literal with single parameter
    val foobar3 =
        { foo: Foo ->
            foo.repeat(2)
        }

    // Multiline function literal with multiple parameters, and code after arrow starts on new line
    val foobar4 =
        { foo: Foo, bar: Bar ->
            foo + bar
        }

    // Single line function literal with multiple parameters
    val foobar5 = { foo: Foo, bar: Bar -> foo + bar }

    // Multiline function literal with multiline parameterlist, and code after arrow starts on new line
    val foobar6 =
        {
            foo: Foo,
            bar: Bar,
            ->
            foo + bar
        }
    
    // Function literal for which first parameter and arrow do not fit on the line
    // Assume that the last allowed character is
    // at the X character on the right           X
    val foobar7 =
        barrrrrrrrrrrrrr {
            fooooooooooooooo: Foo
            ->
            foo.repeat(2)
        }
    ```

=== "[:material-heart:](#) Ktlint (android_studio, intellij_idea)"

    ```kotlin
    // Multiline function literal with multiline parameterlist, and code after arrow starts on new line
    val foobar6 =
        {
                foo: Foo,
                bar: Bar,
            ->
            foo + bar
        }
    
    // Function literal for which first parameter and arrow do not fit on the line
    // Assume that the last allowed character is
    // at the X character on the right           X
    val foobar7 =
        barrrrrrrrrrrrrr { 
                fooooooooooooooo: Foo
            ->
            foo.repeat(2)
        }
    ```

=== "[:material-heart-off-outline:](#) Disallowed"

    ```kotlin
    // Multiline function literal with single parameter starting on new line
    val foobar3 =
        {
            foo: Foo ->
            foo.repeat(2)
        }
    // Reports violations below:
    //    line 4, col 9: No newline expected before parameter [standard:function-literal]

    // Multiline function literal with multiline parameterlist not starting on new line
    val foobar6 =
        { foo: Foo,
          bar: Bar ->
            foo + bar
        }
    // Reports violations below:
    //    line 3, col 7: Newline expected before parameter [standard:function-literal]
    //    line 4, col 16: Newline expected before arrow [standard:function-literal]

    // Function literal for which first parameter and arrow do not fit on the line
    // Assume that the last allowed character is
    // at the X character on the right           X
    val foobar7 =
        barrrrrrrrrrrrrr { fooooooooooooooo: Foo ->
            foo.repeat(2)
        }
    // Reports violations below:
    //    line 5, col 24: Newline expected before parameter [standard:function-literal]
    //    line 5, col 46: Newline expected before arrow [standard:function-literal]
    //    line 5, col 47: Exceeded max line length (46) [standard:max-line-length]
    ```

| Configuration setting                                                                                                                                                                                                         | ktlint_official | intellij_idea | android_studio |
|:------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|:---------------:|:-------------:|:--------------:|
| `max_line_length`<br/><i>Maximum length of a (regular) line. This property is ignored in case the `max-line-length` rule is disabled, or when using Ktlint via a third party integration that does not provide this rule.</i> |       140       |     `off`     |     `100`      |

Rule id: `standard:function-literal`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:function-literal")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_function-literal = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_function-literal = disabled
    ```

## Function signature

Rewrites the function signature to a single line when possible (e.g. when not exceeding the `max_line_length` property) or a multiline signature otherwise.

!!! note
    Wrapping of parameters is also influenced by the `parameter-list-wrapping` rule.

=== "[:material-heart:](#) Ktlint (ktlint_official)"

    ```kotlin
    // Function with 1 parameter not fitting on single line
    // Assume that the last allowed character is
    // at the X character on the right           X
    fun foo1(
        barrrrrrrrrrrrrrrrrrrr: Any
    ): String {
        // body
    }

    // Function with 2 or more parameters must wrap each parameter
    fun foo2(
        a: Any,
        b: Any
    ): String {
        // body
    }
    ```

=== "[:material-heart-off-outline:](#) Disallowed (ktlint_official)"

    ```kotlin
    // Function with 1 parameter not fitting on single line
    // Assume that the last allowed character is
    // at the X character on the right           X
    fun foo1(barrrrrrrrrrrrrrrrrrrr: Any): String {
        // body
    }
    // Reports violations below:
    //    line 4, col 10: Newline expected after opening parenthesis [standard:function-signature]
    //    line 4, col 37: Newline expected before closing parenthesis [standard:function-signature]
    //    line 4, col 47: Exceeded max line length (46) [standard:max-line-length]

    // Function with 2 or more parameters must wrap each parameter
    fun foo2(a: Any, b: Any): String {
        // body
    }
    // Reports violations below:
    //    line 2, col 10: Newline expected after opening parenthesis [standard:function-signature]
    //    line 2, col 18: Parameter should start on a newline [standard:function-signature]
    //    line 2, col 24: Newline expected before closing parenthesis [standard:function-signature]
    ```

=== "[:material-heart:](#) Ktlint (android_studio, intellij_idea)"

    ```kotlin
    // Function with 1 parameter not fitting on single line
    // Assume that the last allowed character is
    // at the X character on the right           X
    fun foo1(
        barrrrrrrrrrrrrrrrrrrr: Any
    ): String {
        // body
    }

    // Function with 2 or more parameters may be written as single line or as multiline (as long as max line length is not exceeded)
    fun foo2(a: Any, b: Any): String {
        // body
    }
    fun foo3(
        a: Any,
        b: Any
    ): String {
        // body
    }
    ```
    
=== "[:material-heart-off-outline:](#) Disallowed (android_studio, intellij_idea)"

    ```kotlin
    // Function with 1 parameter not fitting on single line
    // Assume that the last allowed character is
    // at the X character on the right           X
    fun foo1(barrrrrrrrrrrrrrrrrrrr: Any): String {
        // body
    }
    // Reports violations below:
    //    line 4, col 10: Newline expected after opening parenthesis [standard:function-signature]
    //    line 4, col 37: Newline expected before closing parenthesis [standard:function-signature]
    //    line 4, col 47: Exceeded max line length (46) [standard:max-line-length]
    ```
    
| Configuration setting                                                                                                                                                                                                                                                                                                                                                                                                                   | ktlint_official | intellij_idea | android_studio |
|:----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|:---------------:|:-------------:|:--------------:|
| `ktlint_function_signature_body_expression_wrapping`<br/><i>Determines how to wrap the body of function in case it is an expression. Use `default` to wrap the body expression only when the first line of the expression does not fit on the same line as the function signature. Use `multiline` to force wrapping of body expressions that consists of multiple lines. Use `always` to force wrapping of body expression always.</i> |   `multiline`   |   `default`   |   `default`    |
| `ktlint_function_signature_rule_force_multiline_when_parameter_count_greater_or_equal_than`<br/><i>Forces a multiline function signature in case the function contains the specified minimum number of parameters even in case the function signature would fit on a single line. Use value `unset` (default) to disable this setting.</i>                                                                                              |        2        |    `unset`    |    `unset`     |
| `max_line_length`<br/><i>Maximum length of a (regular) line. This property is ignored in case the `max-line-length` rule is disabled, or when using Ktlint via a third party integration that does not provide this rule.</i> |       140       |     `off`     |     `100`      |

**ktlint_function_signature_body_expression_wrapping**

Determines how to wrap the body of function in case it is an expression.

*default*

When `ktlint_function_signature_body_expression_wrapping` is set to `default`, the first line of a body expression is appended to the function signature as long as the max line length is not exceeded.

=== "[:material-heart:](#) Ktlint (ktlint_official)"

    ```kotlin title="Wrap body expression unless first line of expression fits on same line as function signature"
    // Additional '.editorconfig' settings:
    //    ktlint_function_signature_body_expression_wrapping = default 
    // Assume that the last allowed character is
    // at the X character on the right    X
    fun foo(a: Any): String = "some-result"
        .uppercase()
    ```

=== "[:material-heart-off-outline:](#) Disallowed (ktlint_official)"

    ```kotlin title="Wrap body expression unless first line of expression fits on same line as function signature"
    // Additional '.editorconfig' settings:
    //    ktlint_function_signature_body_expression_wrapping = default 
    // Assume that the last allowed character is
    // at the X character on the right    X
    fun foo(a: Any): String =
        "some-result"
            .uppercase()
    // Reports violations below:
    //    line 5, col 26: First line of body expression fits on same line as function signature [standard:function-signature]
    ```

=== "[:material-heart:](#) Ktlint (android_studio, intellij_idea)"

    ```kotlin title="Wrap body expression unless first line of expression fits on same line as function signature"
    // Assume that the last allowed character is
    // at the X character on the right    X
    fun foo(a: Any): String = "some-result"
        .uppercase()
    ```

=== "[:material-heart-off-outline:](#) Disallowed (android_studio, intellij_idea)"

    ```kotlin title="Wrap body expression unless first line of expression fits on same line as function signature"
    // Assume that the last allowed character is
    // at the X character on the right    X
    fun foo(a: Any): String =
        "some-result"
            .uppercase()
    // Reports violations below:
    //    line 3, col 26: First line of body expression fits on same line as function signature [standard:function-signature]
    ```
    
*multiline*

When `ktlint_function_signature_body_expression_wrapping` is set to `multiline`, the body expression starts on a separate line in case it is a multiline expression. A single line body expression is wrapped only when it does not fit on the same line as the function signature.

=== "[:material-heart:](#) Ktlint (ktlint_official)"

    ```kotlin title="Wrap body expression when multiline expression only"
    // Assume that the last allowed character is
    // at the X character on the right    X
    fun foo(a: Any): String =
        "some-result"
            .uppercase()
    ```

=== "[:material-heart-off-outline:](#) Disallowed (ktlint_official)"

    ```kotlin title="Wrap body expression when multiline expression only"
    // Assume that the last allowed character is
    // at the X character on the right    X
    fun foo(a: Any): String = "some-result"
        .uppercase()
    // Reports violations below:
    //    line 3, col 27: Newline expected before expression body [standard:function-signature]
    ```

=== "[:material-heart:](#) Ktlint (android_studio, intellij_idea)"

    ```kotlin title="Wrap body expression when multiline expression only"
    // Additional '.editorconfig' settings:
    //    ktlint_function_signature_body_expression_wrapping = multiline 
    // Assume that the last allowed character is
    // at the X character on the right    X
    fun foo(a: Any): String =
        "some-result"
            .uppercase()
    ```

=== "[:material-heart-off-outline:](#) Disallowed (android_studio, intellij_idea)"

    ```kotlin title="Wrap body expression when multiline expression only"
    // Additional '.editorconfig' settings:
    //    ktlint_function_signature_body_expression_wrapping = multiline 
    // Assume that the last allowed character is
    // at the X character on the right    X
    fun foo(a: Any): String = "some-result"
        .uppercase()
    // Reports violations below:
    //    line 5, col 27: Newline expected before expression body [standard:function-signature]
    ```

*always*

When `ktlint_function_signature_body_expression_wrapping` is  set to `always` the body expression is always wrapped to a separate line.

=== "[:material-heart:](#) Ktlint"

    ```kotlin title="Wrap body expression always"
    // Additional '.editorconfig' settings:
    //    ktlint_function_signature_body_expression_wrapping = always 
    // Assume that the last allowed character is
    // at the X character on the right    X
    fun foo(a: Any): String =
        "some-result"
    ```

=== "[:material-heart-off-outline:](#) Disallowed"

    ```kotlin title="Wrap body expression always"
    // Additional '.editorconfig' settings:
    //    ktlint_function_signature_body_expression_wrapping = always 
    // Assume that the last allowed character is
    // at the X character on the right    X
    fun foo(a: Any): String = "some-result" 
    // Reports violations below:
    //    line 5, col 27: Newline expected before expression body [standard:function-signature]
    ```

**ktlint_function_signature_rule_force_multiline_when_parameter_count_greater_or_equal_than**

Forces a multiline function signature in case the function contains the specified minimum number of parameters even in case the function signature would fit on a single line. Use value `unset` (default) to disable this setting.

=== "[:material-heart:](#) Ktlint (ktlint_official)"

    ```kotlin title="Function with multiple parameters"
    // Function having two or more parameters must wrap each parameter
    fun foo1(
        a: Any,
        b: Any
    ): String {
        // body
    }

    // Function having three or more parameters must wrap each parameter
    // Additional '.editorconfig' settings:
    //     ktlint_function_signature_rule_force_multiline_when_parameter_count_greater_or_equal_than = 3
    fun foo2(a: Any, b: Any): String {
        // body
    }
    fun foo3(
        a: Any,
        b: Any,
        c: Any
    ): String {
        // body
    }
    ```

=== "[:material-heart-off-outline:](#) Disallowed (ktlint_official)"

    ```kotlin title="Function with multiple parameters"
    // Function having two or more parameters must wrap each parameter
    fun foo1(a: Any, b: Any): String {
        // body
    }
    // Reports violations below:
    //    line 2, col 10: Newline expected after opening parenthesis [standard:function-signature]
    //    line 2, col 18: Parameter should start on a newline [standard:function-signature]
    //    line 2, col 24: Newline expected before closing parenthesis [standard:function-signature]

    // Function having three or more parameters must wrap each parameter
    // Additional '.editorconfig' settings:
    //     ktlint_function_signature_rule_force_multiline_when_parameter_count_greater_or_equal_than = 3
    fun foo2(a: Any, b: Any): String {
        // body
    }
    fun foo3(a: Any, b: Any, c: Any): String {
        // body
    }
    // Reports violations below:
    //    line 7, col 10: Newline expected after opening parenthesis [standard:function-signature]
    //    line 7, col 18: Parameter should start on a newline [standard:function-signature]
    //    line 7, col 26: Parameter should start on a newline [standard:function-signature]
    //    line 7, col 32: Newline expected before closing parenthesis [standard:function-signature]
    ```

=== "[:material-heart:](#) Ktlint (android_studio, intellij_idea)"

    ```kotlin title="Function with multiple parameters"
    // Function with any number of parameters may be written as single line (as long as max line length is not exceeded)
    fun foo1(a: Any, b: Any): String {
      // body
    }
    fun foo2(a: Any, b: Any, c: Any): String {
      // body
    }
    fun foo3(a: Any, b: Any, c: Any, D: Any): String {
      // body
    }

    // Function having three or more parameters must wrap each parameter
    // Additional '.editorconfig' settings:
    //     ktlint_function_signature_rule_force_multiline_when_parameter_count_greater_or_equal_than = 3
    fun foo4(
        a: Any,
        b: Any,
        c: Any
    ): String {
        // body
    }
    ```

=== "[:material-heart-off-outline:](#) Disallowed (android_studio, intellij_idea)"

    ```kotlin title="Function with multiple parameters"
    // Function having three or more parameters must wrap each parameter
    // Additional '.editorconfig' settings:
    //     ktlint_function_signature_rule_force_multiline_when_parameter_count_greater_or_equal_than = 3
    fun foo4(a: Any, b: Any, c: Any): String {
        // body
    }
    // Reports violations below:
    //    line 4, col 10: Newline expected after opening parenthesis [standard:function-signature]
    //    line 4, col 18: Parameter should start on a newline [standard:function-signature]
    //    line 4, col 26: Parameter should start on a newline [standard:function-signature]
    //    line 4, col 32: Newline expected before closing parenthesis [standard:function-signature]
    ```

Rule id: `standard:function-signature`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:function-signature")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_function-signature = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_function-signature = disabled
    ```

## Function type modifier spacing

Enforce a single whitespace between the modifier list and the function type.

=== "[:material-heart:](#) Ktlint"

    ```kotlin
    val foo: suspend () -> Unit = {}

    suspend fun bar(baz: suspend () -> Unit) = baz()
    ```

=== "[:material-heart-off-outline:](#) Disallowed"

    ```kotlin
    val foo: suspend() -> Unit = {}
    // Reports violations below:
    //    line 1, col 17: Expected a single space between the modifier list and the function type [standard:function-type-modifier-spacing]

    suspend fun bar(baz: suspend   () -> Unit) = baz()
    // Reports violations below:
    //    line 1, col 32: Expected a single space between the modifier list and the function type [standard:function-type-modifier-spacing]
    ```

Rule id: `standard:function-type-modifier-spacing`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:function-type-modifier-spacing")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_function-type-modifier-spacing = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_function-type-modifier-spacing = disabled
    ```

## If else bracing

If at least one branch of an if-else statement or an if-else-if statement is wrapped between curly braces, then all branches should be wrapped between braces.

=== "[:material-heart:](#) Ktlint"

    ```kotlin
    fun foo(value: Int) {
        if (value > 0) {
            doSomething()
        } else if (value < 0) {
            doSomethingElse()
        } else {
            doSomethingElse2()
        }
    }
    ```

=== "[:material-heart-off-outline:](#) Disallowed"

    ```kotlin
    fun foo(value: Int) {
        if (value > 0)
            doSomething()
        else if (value < 0) {
            doSomethingElse()
        } else
            doSomethingElse2()
    }
    // Reports violations below:
    //    line 3, col 9: All branches of the if statement should be wrapped between braces if at least one branch is wrapped between braces [standard:if-else-bracing]
    //    line 7, col 9: All branches of the if statement should be wrapped between braces if at least one branch is wrapped between braces [standard:if-else-bracing]
    ```

Rule id: `standard:if-else-bracing`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:if-else-bracing")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_if-else-bracing = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_if-else-bracing = disabled
    ```

!!! Note
    This rule is only run when `ktlint_code_style` is set to `ktlint_official` or when the rule is enabled explicitly.

## Import ordering

Ensures that imports are ordered consistently.

=== "[:material-heart:](#) Ktlint (ktlint_official, intellij_idea)"

    ```kotlin
    import com.bar.Bar
    import com.foo.Foo
    import org.foo.bar.FooBar
    import java.util.concurrent.ConcurrentHashMap
    ```

=== "[:material-heart-off-outline:](#) Disallowed (ktlint_official, intellij_idea)"

    ```kotlin
    import com.bar.Bar
    import java.util.concurrent.ConcurrentHashMap
    import org.foo.bar.FooBar
    import com.foo.Foo
    // Reports violations below:
    //    line 1, col 1: Imports must be ordered in lexicographic order without any empty lines in-between with "java", "javax", "kotlin" and aliases in the end [standard:import-ordering]
    ```

=== "[:material-heart:](#) Ktlint (android_studio)"

    ```kotlin
    import com.bar.Bar
    import com.foo.Foo
    import java.util.concurrent.ConcurrentHashMap
    import org.foo.bar.FooBar
    ```

=== "[:material-heart-off-outline:](#) Disallowed (android_studio)"

    ```kotlin
    import com.bar.Bar
    import java.util.concurrent.ConcurrentHashMap
    import org.foo.bar.FooBar
    import com.foo.Foo
    // Reports violations below:
    //    line 1, col 1: Imports must be ordered in lexicographic order without any empty lines in-between [standard:import-ordering]
    ```

| Configuration setting                                                                                                  |          ktlint_official           |           intellij_idea            | android_studio |
|:-----------------------------------------------------------------------------------------------------------------------|:----------------------------------:|:----------------------------------:|:--------------:|
| `ij_kotlin_imports_layout`</br><i>Defines imports order layout for Kotlin files</i>. For more details see below table. | *,java.**,javax.**,kotlin.**,^ <1> | *,java.**,javax.**,kotlin.**,^ <1> |     * <2>      |

**ij_kotlin_packages_to_use_import_on_demand**

This property holds 0 or more import paths. The import path can be a full path, e.g. "java.util.List.*" as well as wildcard path, e.g. "kotlin.**".

Imports can be grouped by composing the layout with symbols below:

*  `*` - wildcard. There must be at least one entry of a single wildcard to match all other imports. Matches anything after a specified symbol/import as well.
* `|` - blank line. Supports only single blank lines between imports. No blank line is allowed in the beginning or end of the layout.
* `^` - alias import, e.g. "^android.*" will match all android alias imports, "^" will match all other alias imports.

Imports in the same group are sorted alphabetical with capital letters before lower case letters (e.g. Z before a).

Examples:
```kotlin
ij_kotlin_imports_layout=* # alphabetical with capital letters before lower case letters (e.g. Z before a), no blank lines
ij_kotlin_imports_layout=*,java.**,javax.**,kotlin.**,^ # default IntelliJ IDEA style, same as alphabetical, but with "java", "javax", "kotlin" and alias imports in the end of the imports list
ij_kotlin_imports_layout=android.**,|,^org.junit.**,kotlin.io.Closeable.*,|,*,^ # custom imports layout
```

Wildcard imports can be allowed for specific import paths (Comma-separated list, use "**" as wildcard for package and all subpackages). This setting overrides the no-wildcard-imports rule. This setting is best be used for allowing wildcard imports from libraries like Ktor where extension functions are used in a way that creates a lot of imports.

Rule id: `standard:import-ordering`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:import-ordering")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_import-ordering = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_import-ordering = disabled
    ```

## Indentation

Indentation formatting - respects `.editorconfig` `indent_size` with no continuation indent (see [EditorConfig](configuration-ktlint.md) section for more).

=== "[:material-heart:](#) Ktlint"

    ```kotlin
    fun main() {
        foobar(
            a,
            b,
            c,
        )
    }
    ```

=== "[:material-heart-off-outline:](#) Disallowed"

    ```kotlin
    fun main() {
        foobar(
              a,
              b,
              c,
              )
    }
    // Reports violations below:
    //    line 3, col 1: Unexpected indentation (10) (should be 8) [standard:indent]
    //    line 4, col 1: Unexpected indentation (10) (should be 8) [standard:indent]
    //    line 5, col 1: Unexpected indentation (10) (should be 8) [standard:indent]
    //    line 6, col 1: Unexpected indentation (10) (should be 4) [standard:indent]
    ```

!!! note
    This rule handles indentation for many different language constructs which can not be summarized with a few examples. See the [unit tests](https://github.com/ktlint/ktlint/blob/master/ktlint-ruleset-standard/src/test/kotlin/io/github/ktlint/core/ruleset/standard/rules/IndentationRuleTest.kt) for more details.

| Configuration setting                                                                                                                                                                                                                                                                             | ktlint_official | intellij_idea | android_studio |
|:--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|:---------------:|:-------------:|:--------------:|
| `indent_size`</br><i>The size of an indentation level when `indent_style` is set to `space`. Use value `unset` to ignore indentation.</i>                                                                                                                                                         |        4        |       4       |       4        |
| `indent_style`</br><i>Style of indentation. Set this value to `space` or `tab`.</i>                                                                                                                                                                                                               |     `space`     |    `space`    |    `space`     |
| `ij_kotlin_indent_before_arrow_on_new_line`</br><i>Indent the arrow in a when-entry if the arrow starts on a new line. Set this value to `true` or `false`. Starting from IDEA version `2024.2` or above this value needs to be set to `true` to maintain compatibility with IDEA formatting.</i> |     `false`     |    `false`    |    `false`     |
| `ktlint_indent_explicit_constructor`</br><i>Indent an explicit constructor of a class. As side effect the entire class body will also be indented.</i>                                                                                                                                            |     `true`      |    `false`    |    `false`     |

Rule id: `standard:indent`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:indent")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_indent = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_indent = disabled
    ```

## KDoc

KDoc's should only be used on elements for which KDoc is to be transformed to documentation. Normal block comments should be used in other cases.

!!! note
    Access modifiers are ignored. Strictly speaking, one could argue that private declarations should not have a KDoc as no documentation will be generated for it. However, for internal use of developers, the KDoc still serves documentation purposes.

=== "[:material-heart:](#) Ktlint"

    ```kotlin
    /** some KDoc */
    class Foo1(
        /** some KDoc */
        val bar: Bar
    ) {
        /**
         * Some KDoc
         */
        constructor() : this()

        /** some KDoc */
        val baz: Baz
    }

    enum class Foo2 {
        /** some KDoc */
        BAR
    }

    /** some KDoc */
    interface Foo3
    /** some KDoc */
    fun foo4()
    /** some KDoc */
    val foo5 = "foo5"
    /** some KDoc */
    object foo6: Foo6
    /** some KDoc */
    typealias Foo7 = (Foo8) -> Bar
    ```

=== "[:material-heart-off-outline:](#) Disallowed"

    ```kotlin
    /**
     * Some dangling Kdoc (e.g. not followed by a declaration)
     */
    // Reports violations below:
    //    line 1, col 1: A dangling toplevel KDoc is not allowed [standard:kdoc]

    class Foo1(
        /** some KDoc */
    ) {
        /**
         * Some KDoc
         */
    }
    // Reports violations below:
    //    line 2, col 5: A KDoc is not allowed inside 'value_parameter_list' [standard:kdoc]
    //    line 4, col 5: A KDoc is not allowed inside 'class_body' [standard:kdoc]

    val foo5 /** Some KDoc */ = "foo5"
    // Reports violations below:
    //    line 1, col 10: A KDoc is allowed only at start of 'property' [standard:kdoc]
    ```

Rule id: `standard:kdoc`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:kdoc")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_kdoc = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_kdoc = disabled
    ```

## Mixed condition operators

Conditions cannot use both `&&` and `||` operators between operators at the same level. By using parenthesis the expression is to be clarified.

=== "[:material-heart:](#) Ktlint"

    ```kotlin
    val foo1 = bar1 && (bar2 || bar3) && bar4
    val foo2 = bar1 && (bar2 || (bar3 && bar4)) && bar5
    ```

=== "[:material-heart-off-outline:](#) Disallowed"

    ```kotlin
    val foo1 = bar1 &&
        bar2 ||
        bar3
    val foo2 = bar1 && (bar2 || bar3 && bar4) && bar5
    // Reports violations below:
    //    line 1, col 12: A condition with mixed usage of '&&' and '||' is hard to read. Use parenthesis to clarify the (sub)condition. [standard:mixed-condition-operators]
    //    line 4, col 21: A condition with mixed usage of '&&' and '||' is hard to read. Use parenthesis to clarify the (sub)condition. [standard:mixed-condition-operators]
    ```

Rule id: `standard:mixed-condition-operators`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:mixed-condition-operators")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_mixed-condition-operators = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_mixed-condition-operators = disabled
    ```

## Naming

### Backing property naming

Allows property names to start with `_` in case the property is a backing property. `ktlint_official` and `intellij_idea` code styles require the correlated property/function to be non-private (`public`, `internal`, or `protected`).

=== "[:material-heart:](#) Ktlint"

    ```kotlin
    class Bar {
        // Backing property as normal class member
        private val _elementList = mutableListOf<Element>()
        val elementList: List<Element>
            get() = _elementList

        // Backing property defined in companion object
        val elementList2: List<Element>
            get() = _elementList2

        companion object {
            private val _elementList2 = mutableListOf<Element>()
        }
    }
    ```

=== "[:material-heart-off-outline:](#) Disallowed"

    ```kotlin
    class Bar {
        // Incomplete backing property as public property 'elementList1' is missing
        private val _elementList1 = mutableListOf<Element>()

        // Invalid backing property as '_elementList2' is not a private property
        val _elementList2 = mutableListOf<Element>()
        val elementList2: List<Element>
            get() = _elementList2
    }
    // Reports violations below:
    //    line 3, col 17: Backing property is only allowed when a matching property or function exists [standard:backing-property-naming]
    //    line 6, col 9: Backing property not allowed when 'private' modifier is missing [standard:backing-property-naming]
    ```

Rule id: `standard:backing-property-naming`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:backing-property-naming")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_backing-property-naming = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_backing-property-naming = disabled
    ```

### Class naming

Enforce naming of class and objects.

=== "[:material-heart:](#) Ktlint"

    ```kotlin
    // Class name starting with uppercase, only alphabetics, digits, and diacritics
    class Foö1

    // Class name is a keyword between backticks
    class `class`

    // Class name name (not a keyword) between backtick in file that imports from "org.junit.jupiter.api"
    import org.junit.jupiter.api.Nested
    import org.junit.jupiter.api.Test
    @Nested
    inner class `Some descriptive class name` {
        @Test
        fun `Some descriptive test name`() {
            // do something
        }
    } 
    ```

=== "[:material-heart-off-outline:](#) Disallowed"

    ```kotlin
    // Class name not starting with uppercase
    class foo
    // Reports violations below:
    //    line 2, col 7: Class or object name should start with an uppercase letter and use camel case [standard:class-naming]

    // Class name containing an invalid character
    class Foo_Bar
    // Reports violations below:
    //    line 2, col 7: Class or object name should start with an uppercase letter and use camel case [standard:class-naming]

    // Class name between backticks but not a keyword
    class `Some class in the production code`
    // Reports violations below:
    //    line 2, col 7: Class or object name should start with an uppercase letter and use camel case [standard:class-naming]
    ```

!!! note
    Functions in files which import a class from package `org.junit.jupiter.api` are considered to be test functions and are allowed to have a name specified between backticks and do not need to adhere to the normal naming convention. Although, the [Kotlin coding conventions](https://kotlinlang.org/docs/coding-conventions.html) does not allow this explicitly for class identifiers, `ktlint` does allow it.

This rule can also be suppressed with the IntelliJ IDEA inspection suppression `ClassName`.

Rule id: `standard:class-naming`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:class-naming")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_class-naming = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_class-naming = disabled
    ```

### Function naming

Enforce naming of function.

=== "[:material-heart:](#) Ktlint"

    ```kotlin
    // Function name starting with lowercase, only alphabetics, digits, and diacritics
    fun foö1() {}
    fun fooBar() {}

    // Function name is a keyword between backticks
    fun `fun`() {}

    // Function name (not a keyword) between backtick in file that imports from "org.junit.jupiter.api"
    import org.junit.jupiter.api.Nested
    import org.junit.jupiter.api.Test
    @Test
    fun `Some name`() {}

    // Function name contains any character in file that imports from "org.junit.jupiter.api"
    import org.junit.jupiter.api.Nested
    import org.junit.jupiter.api.Test
    @Test
    fun do_something() {}
    
    // Valid function name when between backticks
    // Additional '.editorconfig' settings:
    //     ktlint_function_naming_ignore_when_annotated_with = Compose
    @Compose
    fun `foo`() {}
    ```

=== "[:material-heart-off-outline:](#) Disallowed"

    ```kotlin
    // Function name starting with uppercase
    fun Foo() {}
    // Reports violations below:
    //    line 2, col 5: Function name should start with a lowercase letter (except factory methods) and use camel case [standard:function-naming]

    // Function name between backticks, but not a keyword
    fun `Some name`() {}
    // Reports violations below:
    //    line 2, col 5: Function name should start with a lowercase letter (except factory methods) and use camel case [standard:function-naming]

    // Function name contains invalid character
    fun do_something() {}
    // Reports violations below:
    //    line 2, col 5: Function name should start with a lowercase letter (except factory methods) and use camel case [standard:function-naming]
    ```

| Configuration setting                                                                                                                                                                                 | ktlint_official | intellij_idea | android_studio |
|:------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|:---------------:|:-------------:|:--------------:|
| `ktlint_function_naming_ignore_when_annotated_with`</br><i>Ignore functions that are annotated with values in this setting. This value is a comma separated list of names without the '@' prefix.</i> |     `unset`     |    `unset`    |    `unset`     |

!!! note
    When using Compose, you might want to configure the `function-naming` rule with `.editorconfig` property `ktlint_function_naming_ignore_when_annotated_with=Composable`. Furthermore, you can use a dedicated ktlint ruleset like [Compose Rules](https://mrmans0n.github.io/compose-rules/ktlint/) for checking naming conventions for Composable functions. 

!!! note
    Functions in files which import a class from package `io.kotest`, `junit.framework`, `kotlin.test`, `org.junit`, or `org.testng` are considered to be test-functions. Functions in such classes are allowed to have underscores in the name. Also, function names enclosed between backticks do not need to adhere to the normal naming convention.

This rule can also be suppressed with the IntelliJ IDEA inspection suppression `FunctionName`.

Rule id: `standard:function-naming`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:function-naming")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_function-naming = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_function-naming = disabled
    ```

### Package name

Validates that the package name matches the regular expression `[a-z][a-zA-Z\d]*(\.[a-z][a-zA-Z\d]*)*`.

=== "[:material-heart:](#) Ktlint"

    ```kotlin
    // Package name valid
    package foo

    // Package name with valid subpackage name
    package foo.bar
    ```

=== "[:material-heart-off-outline:](#) Disallowed"

    ```kotlin
    // Package name not starting with lowercase
    package Foo
    // Reports violations below:
    //    line 2, col 9: Package name contains a disallowed character [standard:package-name]

    // Package name with invalid subpackage name
    package foo.Foo
    // Reports violations below:
    //    line 2, col 9: Package name contains a disallowed character [standard:package-name]

    // Package name between backticks is invalid 
    package `foo bar`
    // Reports violations below:
    //    line 2, col 9: Package name contains a disallowed character [standard:package-name]

    // Package name with subpackage name between backticks is invalid 
    package foo.`foo bar`
    // Reports violations below:
    //    line 2, col 9: Package name contains a disallowed character [standard:package-name]
    ```

Rule id: `standard:package-name`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:package-name")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_package-name = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_package-name = disabled
    ```

### Property naming

Enforce naming of property.

!!! note
    This rule can not reliably detect all situations in which incorrect property naming is used. So it only detects in which it is certain that naming is incorrect.

=== "[:material-heart:](#) Ktlint"

    ```kotlin
    // A 'val' property which is not guarranteed to be deeply immutable  (developer judgement!)
    val foo1 = Foo() // In case developers want to tell that Foo is mutable

    // A 'val' property which is deeply immutable (developer judgement!)
    val FOO1 = Foo() // In case developers want to tell that Foo is deeply immutable

    // A 'const val' property (by definition deeply immutable)
    const val FOO_BAR = "FOO-BAR" // By definition deeply immutable

    // A 'var' property (by definition not immutable)
    var foo2: Foo = Foo()

    class Bar {
        // Class 'val' property should start with lowercase, const is not allowed
        val foo1 = "foo1"

        // Class 'var' property (by definition not immutable)
        var foo2: Foo = Foo()

        companion object {
            val foo1 = Foo() // In case developer want to communicate that Foo is mutable
            val FOO1 = Foo() // In case developer want to communicate that Foo is deeply immutable

            const val FOO_BAR = "FOO-BAR" // By definition deeply immutable
        }
    }

    var `package` = "foo" // Any keyword is allowed when wrapped between backticks
    ```

=== "[:material-heart-off-outline:](#) Disallowed"

    ```kotlin
    // A 'const val' property (by definition deeply immutable)
    const val fooBar = "FOO-BAR"
    // Reports violations below:
    //    line 2, col 11: Property name should use the screaming snake case notation when the value can not be changed [standard:property-naming]

    // A 'var' property (by definition not immutable)
    var FOO2: Foo = Foo()
    // Reports violations below:
    //    line 2, col 5: Property name should start with a lowercase letter and use camel case [standard:property-naming]

    class Bar {
        // Class property should start with lowercase, const is not allowed
        val FOO_BAR = "FOO-BAR"
    }
    // Reports violations below:
    //    line 3, col 9: Property name should start with a lowercase letter and use camel case [standard:property-naming]
    ```

This rule is suppressed whenever the IntelliJ IDEA inspection suppression `PropertyName`, `ConstPropertyName`, `ObjectPropertyName` or `PrivatePropertyName` is used.

| Configuration setting                                                                                                                                 |    ktlint_official     |     intellij_idea      |     android_studio     |
|:------------------------------------------------------------------------------------------------------------------------------------------------------|:----------------------:|:----------------------:|:----------------------:|
| `ktlint_property_naming_constant_naming`<br/><i>The naming style ('screaming_snake_case', or 'pascal_case') to be applied on constant properties.</i> | `screaming_snake_case` | `screaming_snake_case` | `screaming_snake_case` |

!!! note
    When using Compose, you might want to configure the `property-naming` rule with `.editorconfig` property `ktlint_property_naming_constant_naming = pascal_case`.

Rule id: `standard:property-naming`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:property-naming")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_property-naming = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_property-naming = disabled
    ```

## No blank lines in list

Disallow blank lines to be used in lists before the first element, between elements, and after the last element.

*Super type*

=== "[:material-heart:](#) Ktlint"

    ```kotlin
    class FooBar :
        Foo,
        Bar {
        // body
    }
    ```

=== "[:material-heart-off-outline:](#) Disallowed"
    <!-- ktlint-doc: do-not-split-in-sub-examples-on-blank-line -->

    ```kotlin
    class FooBar :

        Foo,

        Bar {
        // body
    }
    // Reports violations below:
    //    line 2, col 1: Unexpected blank line(s) in super type list [standard:no-blank-line-in-list]
    //    line 4, col 1: Unexpected blank line(s) in super type list [standard:no-blank-line-in-list]
    ```

*Type argument list*

=== "[:material-heart:](#) Ktlint"

    ```kotlin
    val foobar: FooBar<
        Foo,
        Bar,
        > = FooBar(Foo(), Bar())
    ```

=== "[:material-heart-off-outline:](#) Disallowed"

    ```kotlin
    class `Keep blank lines in example` {
        val foobar: FooBar<
      
          Foo,
      
          Bar,
      
          > = FooBar(Foo(), Bar())
      }
    // Reports violations below:
    //    line 3, col 1: Unexpected blank line(s) in type argument list [standard:no-blank-line-in-list]
    //    line 5, col 1: Unexpected blank line(s) in type argument list [standard:no-blank-line-in-list]
    //    line 7, col 1: Unexpected blank line(s) in type argument list [standard:no-blank-line-in-list]
    ```

*Type constraint list*

=== "[:material-heart:](#) Ktlint"

    ```kotlin
    class BiAdapter<C : RecyclerView.ViewHolder, V1 : C, V2 : C, out A1, out A2>(
        val adapter1: A1,
        val adapter2: A2,
    ) : RecyclerView.Adapter<C>()
        where A1 : RecyclerView.Adapter<V1>, A1 : ComposableAdapter.ViewTypeProvider,
              A2 : RecyclerView.Adapter<V2>, A2 : ComposableAdapter.ViewTypeProvider {
        // body
    }
    ```

=== "[:material-heart-off-outline:](#) Disallowed"
    <!-- ktlint-doc: do-not-split-in-sub-examples-on-blank-line -->

    ```kotlin
    class BiAdapter<C : RecyclerView.ViewHolder, V1 : C, V2 : C, out A1, out A2>(
      val adapter1: A1,
      val adapter2: A2
    ) : RecyclerView.Adapter<C>()
      where

        A1 : RecyclerView.Adapter<V1>, A1 : ComposableAdapter.ViewTypeProvider,
  
        A2 : RecyclerView.Adapter<V2>, A2 : ComposableAdapter.ViewTypeProvider

      {
          // body
      }
    // Reports violations below:
    //    line 6, col 1: Unexpected blank line(s) in type constraint list [standard:no-blank-line-in-list]
    //    line 8, col 1: Unexpected blank line(s) in type constraint list [standard:no-blank-line-in-list]
    //    line 10, col 1: Unexpected blank line(s) in type constraint list [standard:no-blank-line-in-list]
    ```

*Type parameter list*

=== "[:material-heart:](#) Ktlint"

    ```kotlin
    fun <
        Foo,
        Bar,
        > foobar()
    ```

=== "[:material-heart-off-outline:](#) Disallowed"

    ```kotlin
    class `Keep blank lines in example` {
        fun <
       
            Foo,
            
            Bar,
            
            > foobar()
    }
    // Reports violations below:
    //    line 3, col 1: Unexpected blank line(s) in type parameter list [standard:no-blank-line-in-list]
    //    line 5, col 1: Unexpected blank line(s) in type parameter list [standard:no-blank-line-in-list]
    //    line 7, col 1: Unexpected blank line(s) in type parameter list [standard:no-blank-line-in-list]
    ```

*Value argument list*

=== "[:material-heart:](#) Ktlint"

    ```kotlin
    val foobar =
        foobar(
            "foo",
            "bar",
        )
    ```

=== "[:material-heart-off-outline:](#) Disallowed"
    <!-- ktlint-doc: do-not-split-in-sub-examples-on-blank-line -->

    ```kotlin
    val foobar =
        foobar(
        
          "foo",
        
          "bar",
        
        )
    // Reports violations below:
    //    line 3, col 1: Unexpected blank line(s) in value argument list [standard:no-blank-line-in-list]
    //    line 5, col 1: Unexpected blank line(s) in value argument list [standard:no-blank-line-in-list]
    //    line 7, col 1: Unexpected blank line(s) in value argument list [standard:no-blank-line-in-list]
    ```

*Value parameter list*

=== "[:material-heart:](#) Ktlint"

    ```kotlin
    fun foobar(
        foo: String,
        bar: String,
    )
    ```

=== "[:material-heart-off-outline:](#) Disallowed"

    ```kotlin
    class `Keep blank lines in example` {
        fun foobar(
        
        foo: String,
        
        bar: String,
        
        )
    }
    // Reports violations below:
    //    line 3, col 1: Unexpected blank line(s) in value parameter list [standard:no-blank-line-in-list]
    //    line 5, col 1: Unexpected blank line(s) in value parameter list [standard:no-blank-line-in-list]
    //    line 7, col 1: Unexpected blank line(s) in value parameter list [standard:no-blank-line-in-list]
    ```

Rule id: `standard:no-blank-line-in-list`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:no-blank-line-in-list")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_no-blank-line-in-list = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_no-blank-line-in-list = disabled
    ```

!!! Note
    This rule is only run when `ktlint_code_style` is set to `ktlint_official` or when the rule is enabled explicitly.

## No consecutive comments

Consecutive comments are disallowed in following cases:

- Any mix of a consecutive KDoc, a block comment or an EOL comment unless separated by a blank line in between

- Consecutive KDocs (even when separated by a blank line)

- Consecutive block comments (even when separated by a blank line)

Consecutive EOL comments are always allowed as they are often used instead of a block comment.

=== "[:material-heart:](#) Ktlint"

    ```kotlin
    class `Consecutive EOL comments` {
        // An EOL comment
        // may be followed by another EOL comment
        val foo = "foo"
    }  

    class `Different comment types (including KDoc) may be consecutive` {
        // Different comment types (including KDoc) may be consecutive ..
        
        /*
         * ... but do need to be separated by a blank line ...
         */
        
        /**
          * ... but a KDoc can not be followed by an EOL or a block comment or another KDoc
          */
        fun bar() = "bar"
    }
    ```

=== "[:material-heart-off-outline:](#) Disallowed"

    ```kotlin
    class `Consecutive block comments` {
        /*
        * Block comments can not be consecutive ...
        */

        /*
        * ... even not when separated by a new line.
        */
        val bar = "bar"
   }
   // Reports violations below:
   //    line 6, col 5: a block comment may not be preceded by a block comment [standard:no-consecutive-comments]

   class `KDoc followed by other comment` {
        /**
         * A KDoc can not be followed by a block comment or an EOL comment or another KDOC
         */
        
        // ... even not when separated by a new line.
    }
    // Reports violations below:
    //    line 6, col 5: an EOL comment may not be preceded by a KDoc. Reversed order is allowed though when separated by a newline. [standard:no-consecutive-comments]
    ```

Rule id: `standard:no-consecutive-comments`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:no-consecutive-comments")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_no-consecutive-comments = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_no-consecutive-comments = disabled
    ```

!!! Note
    This rule is only run when `ktlint_code_style` is set to `ktlint_official` or when the rule is enabled explicitly.

## No empty file

A kotlin (script) file should not be empty. It needs to contain at least one declaration. Files only contain a package and/or import statements are as of that disallowed.

Rule id: `standard:no-empty-file`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:no-empty-file")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_no-empty-file = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_no-empty-file = disabled
    ```

## No empty first line at start in class body

Detect blank lines at the start of a class body.

=== "[:material-heart:](#) Ktlint"

    ```kotlin
    class Foo {
        val foo = "foo"
    }
    ```

=== "[:material-heart-off-outline:](#) Disallowed"

    ```kotlin
    class Foo {

        val foo = "foo"
    }
    // Reports violations below:
    //    line 2, col 1: Class body should not start with blank line [standard:no-empty-first-line-in-class-body]
    ```

Rule id: `standard:no-empty-first-line-in-class-body`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:no-empty-first-line-in-class-body")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_no-empty-first-line-in-class-body = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_no-empty-first-line-in-class-body = disabled
    ```

!!! Note
    This rule is only run when `ktlint_code_style` is set to `ktlint_official` or when the rule is enabled explicitly.


## No single line block comment

A single line block comment should be replaced with an EOL comment when possible.

=== "[:material-heart:](#) Ktlint"

    ```kotlin
    // A single line comment not preceded or followed by a code element 
    // Some comment

    // A single line comment at the end of a line  
    val foo1 = "foo1" // Some comment

    // A single line block comment in between code elements
    val foo2 = { /* no-op */ }
    ```

=== "[:material-heart-off-outline:](#) Disallowed"

    ```kotlin
    // A single line comment not preceded or followed by a code element 
    /* Some comment */
    // Reports violations below:
    //    line 2, col 1: Replace the block comment with an EOL comment [standard:no-single-line-block-comment]

    // A single line comment at the end of a line  
    val foo1 = "foo1" /* Some comment */
    // Reports violations below:
    //    line 2, col 19: Replace the block comment with an EOL comment [standard:no-single-line-block-comment]
    ```

Rule id: `standard:no-single-line-block-comment`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:no-single-line-block-comment")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_no-single-line-block-comment = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_no-single-line-block-comment = disabled
    ```

## Ktlint-suppression rule

The `ktlint-disable` and `ktlint-enable` directives are no longer supported as of ktlint version `0.50.0`. This rule migrates the directives to Suppress or SuppressWarnings annotations.

Identifiers in the @Suppress and @SuppressWarnings annotations to suppress ktlint rules are checked for validity and autocorrected when possible.

=== "[:material-heart:](#) Ktlint"

    ```kotlin
    @file:Suppress("ktlint:standard:no-wildcard-imports")

    class FooBar {
        @Suppress("ktlint:standard:max-line-length")
        val foo = "some longggggggggggggggggggg text"

        fun bar() =
            @Suppress("ktlint:standard:no-multi-spaces")
            listOf(
                "1   One", 
                "10  Ten", 
                "100 Hundred", 
            )
    }
    ```

=== "[:material-heart-off-outline:](#) Disallowed"

    ```kotlin
    /* ktlint-disable standard:no-wildcard-imports */

    class FooBar {
        val foo = "some longggggggggggggggggggg text" // ktlint-disable standard:max-line-length

        fun bar() =
            listOf(
                /* ktlint-disable standard:no-multi-spaces */
                "1   One", 
                "10  Ten", 
                "100 Hundred", 
                /* ktlint-enable standard:no-multi-spaces */
            )
    }
    ```

Rule id: `standard:ktlint-suppression`

!!! note
    This rule cannot be suppressed via `@Suppress` or be disabled in the `.editorconfig`.

## Max line length

Ensures that lines do not exceed the maximum length of a line as specified in `.editorconfig` property `max_line_length`.

This rule does not apply in a number of situations. The `.editorconfig` property `ktlint_ignore_back_ticked_identifier` can be set to ignore identifiers which are enclosed in backticks, which for example is very useful when you want to allow longer names for unit tests.

=== "[:material-heart:](#) Ktlint"

    ```kotlin
    // Package and import statement exceeding max line length
    // Assume that the last allowed character is
    // at the X character on the right           X
    package com.toooooooooooooooooooooooooooo.long
    import com.tooooooooooooooooooooooooooooo.long

    // Raw string literal exceeding max line length
    // Assume that the last allowed character is
    // at the X character on the right           X
    val foo1 =
        """
        foooooooooooooooooooooooooooooooooooooooooo
        """

    // String exceeding max line length
    // Assume that the last allowed character is
    // at the X character on the right           X
    val foo2 =
        "foooooooooooooooooooooooooooooooooooooooo"

    // Function name of test exceeding max line length
    // Additional '.editorconfig' settings:
    //     ktlint_ignore_back_ticked_identifier = true
    // Assume that the last allowed character is
    // at the X character on the right           X
    @Test
    fun `Test description which is tooooooooo long`() {
    }
    ```

=== "[:material-heart-off-outline:](#) Disallowed"

    ```kotlin
    // Assume that the last allowed character is
    // at the X character on the right           X
    val fooooooooooooooo = "fooooooooooooooooooooo"
    val foo = "foo" + "ooooooooooooooooooooooooooo"
    val foooooooooooooo = "foooooooooooooooooooo" // some comment
    // Reports violations below:
    //    line 3, col 47: Exceeded max line length (46) [standard:max-line-length]
    //    line 4, col 47: Exceeded max line length (46) [standard:max-line-length]
    //    line 5, col 47: Exceeded max line length (46) [standard:max-line-length]

    // Function name of test exceeding max line length
    // Assume that the last allowed character is
    // at the X character on the right           X
    @Test
    fun `Test description which is tooooooooo long`() {
    }
    // Reports violations below:
    //    line 5, col 47: Exceeded max line length (46) [standard:max-line-length]
    ```

| Configuration setting                                                                                                                                                                                                         | ktlint_official | intellij_idea | android_studio |
|:------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|:---------------:|:-------------:|:--------------:|
| `ktlint_ignore_back_ticked_identifier`<br/><i>Defines whether the backticked identifier (``) should be ignored.</i>                                                                                                           |     `false`     |    `false`    |    `false`     |
| `max_line_length`<br/><i>Maximum length of a (regular) line. This property is ignored in case the `max-line-length` rule is disabled, or when using Ktlint via a third party integration that does not provide this rule.</i> |       140       |     `off`     |     `100`      |

Rule id: `standard:max-line-length`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:max-line-length")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_max-line-length = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_max-line-length = disabled
    ```

## Modifier order

Requires consistent order of modifiers.

=== "[:material-heart:](#) Ktlint"

    ```kotlin
    abstract class A {
        protected open val v = ""

        internal open suspend fun f(v: Any): Any = ""

        protected lateinit var lv: String
    }
    ```

=== "[:material-heart-off-outline:](#) Disallowed"

    ```kotlin
    abstract class A {
        open protected val v = ""

        open suspend internal fun f(v: Any): Any = ""

        lateinit protected var lv: String
    }
    // Reports violations below:
    //    line 2, col 5: Incorrect modifier order (should be "protected open") [standard:modifier-order]
    //    line 4, col 5: Incorrect modifier order (should be "internal open suspend") [standard:modifier-order]
    //    line 6, col 5: Incorrect modifier order (should be "protected lateinit") [standard:modifier-order]
    ```

Rule id: `standard:modifier-order`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:modifier-order")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_modifier-order = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_modifier-order = disabled
    ```

## Multiline if-else

Braces required for multiline if/else statements.

=== "[:material-heart:](#) Ktlint"

    ```kotlin
    val foo =
        if (true) {
            return 0
        } else {
            return 1
        }
    ```

=== "[:material-heart-off-outline:](#) Disallowed"

    ```kotlin
    val foo =
        if (true)
            return 0
        else
            return 1
    // Reports violations below:
    //    line 3, col 9: Missing { ... } [standard:multiline-if-else]
    //    line 5, col 9: Missing { ... } [standard:multiline-if-else]
    ```

Rule id: `standard:multiline-if-else`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:multiline-if-else")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_multiline-if-else = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_multiline-if-else = disabled
    ```

## Multiline loop

Braces required for multiline for, while, and do statements.

=== "[:material-heart:](#) Ktlint"

    ```kotlin
    fun foo() {
        for (i in 1..10) {
            println(i)
        }
    }
    ```

=== "[:material-heart-off-outline:](#) Disallowed"

    ```kotlin
    fun foo() {
        for (i in 1..10)
            println(i)
    }
    // Reports violations below:
    //    line 3, col 9: Missing { ... } [standard:multiline-loop]
    ```

Rule id: `standard:multiline-loop`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:multiline-loop")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_multiline-loop = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_multiline-loop = disabled
    ```

## No blank lines before `}`

No blank lines before `}`.

=== "[:material-heart:](#) Ktlint"

    ```kotlin
    // Empty function with multiline body
    fun foo1() {
    }

    // Function without body or body expression
    fun foo2()

    // Function with non-empty body
    fun foo3() {
      foo1()
    }

    // Class with function
    class Foo {
        fun foo3() = "foo3"
    }
    ```

=== "[:material-heart-off-outline:](#) Disallowed"

    ```kotlin
    // Empty function with multiline body
    fun foo1() {

    }
    // Reports violations below:
    //    line 3, col 1: Unexpected blank line(s) before "}" [standard:no-blank-line-before-rbrace]

    // Function with non-empty body
    fun foo3() {
      foo1()
  

    }
    // Reports violations below:
    //    line 4, col 3: Unexpected blank line(s) before "}" [standard:no-blank-line-before-rbrace]
    
    // Class with function
    class Foo {
        fun foo3() = "foo3"
  
    }
    // Reports violations below:
    //    line 4, col 3: Unexpected blank line(s) before "}" [standard:no-blank-line-before-rbrace]
    ```

Rule id: `standard:no-blank-line-before-rbrace`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:no-blank-line-before-rbrace")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_no-blank-line-before-rbrace = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_no-blank-line-before-rbrace = disabled
    ```

## No blank lines in chained method calls

=== "[:material-heart:](#) Ktlint"

    ```kotlin
    fun foo(inputText: String) {
        inputText
            .lowercase(Locale.getDefault())
    }
    ```

=== "[:material-heart-off-outline:](#) Disallowed"

    ```kotlin
    fun foo(inputText: String) {
        inputText

            .lowercase(Locale.getDefault())
    }
    // Reports violations below:
    //    line 3, col 1: Needless blank line(s) [standard:no-blank-lines-in-chained-method-calls]
    ```

Rule id: `standard:no-blank-lines-in-chained-method-calls`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:no-blank-lines-in-chained-method-calls")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_no-blank-lines-in-chained-method-calls = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_no-blank-lines-in-chained-method-calls = disabled
    ```

## No consecutive blank lines

=== "[:material-heart:](#) Ktlint"

    ```kotlin
    fun foo1() {
        println("bar1")
  
        println("bar2")  
    }

    class Foo {
      val foo1 = "foo1"

      val foo2 = "foo1"
    }
    ```

=== "[:material-heart-off-outline:](#) Disallowed"

    ```kotlin
    fun foo1() {
        println("bar1")
  
  
        println("bar2")  
    }
    // Reports violations below:
    //    line 4, col 1: Needless blank line(s) [standard:no-consecutive-blank-lines]

    class Foo {
      val foo1 = "foo1"

    
      val foo2 = "foo1"
    }
    // Reports violations below:
    //    line 4, col 1: Needless blank line(s) [standard:no-consecutive-blank-lines]
    ```

Rule id: `standard:no-consecutive-blank-lines`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:no-consecutive-blank-lines")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_no-consecutive-blank-lines = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_no-consecutive-blank-lines = disabled
    ```

## No empty (`{}`) class bodies

=== "[:material-heart:](#) Ktlint"

    ```kotlin
    // Class without body
    class Foo1

    // Data class without body
    data class Foo2(val v: Any)

    // Interface without body
    interface Foo3

    // Object without body
    object Foo4
    ```

=== "[:material-heart-off-outline:](#) Disallowed"

    ```kotlin
    // Class with empty body
    class Foo1 {}
    // Reports violations below:
    //    line 2, col 12: Unnecessary block ("{}") [standard:no-empty-class-body]

    // Data class with empty body
    data class Foo2(val v: Any) { }
    // Reports violations below:
    //    line 2, col 29: Unnecessary block ("{}") [standard:no-empty-class-body]

    // Interface with empty body
    interface I {
    }
    // Reports violations below:
    //    line 2, col 13: Unnecessary block ("{}") [standard:no-empty-class-body]

    // Object with empty body
    object O{}
    // Reports violations below:
    //    line 2, col 9: Unnecessary block ("{}") [standard:no-empty-class-body]
    ```

Rule id: `standard:no-empty-class-body`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:no-empty-class-body")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_no-empty-class-body = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_no-empty-class-body = disabled
    ```

## No leading empty lines in method blocks

=== "[:material-heart:](#) Ktlint"

    ```kotlin
    fun bar() {
       val a = 2
    }
    ```

=== "[:material-heart-off-outline:](#) Disallowed"

    ```kotlin
    fun bar() {

       val a = 2
    }
    // Reports violations below:
    //    line 2, col 1: First line in a method block should not be empty [standard:no-empty-first-line-in-method-block]
    ```

Rule id: `standard:no-empty-first-line-in-method-block`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:no-empty-first-line-in-method-block")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_no-empty-first-line-in-method-block = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_no-empty-first-line-in-method-block = disabled
    ```

## No line break after else

Disallows line breaks after the else keyword if that could lead to confusion, for example:

=== "[:material-heart:](#) Ktlint"

    ```kotlin
    fun funA() {
        if (conditionA()) {
            doSomething()
        } else if (conditionB()) {
            doAnotherThing()
        }
    }
    ```

=== "[:material-heart-off-outline:](#) Disallowed"

    ```kotlin
    fun funA() {
        if (conditionA()) {
            doSomething()
        } else
        if (conditionB()) {
            doAnotherThing()
        }
    }
    // Reports violations below:
    //    line 5, col 1: Unexpected line break after "else" [standard:no-line-break-after-else]
    ```

Rule id: `standard:no-line-break-after-else`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:no-line-break-after-else")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_no-line-break-after-else = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_no-line-break-after-else = disabled
    ```

## No line break before assignment

When a line is broken at an assignment (`=`) operator the break comes after the symbol.

=== "[:material-heart:](#) Ktlint"

    ```kotlin
    val foo =
        ""
    ```

=== "[:material-heart-off-outline:](#) Disallowed"

    ```kotlin
    val foo
        = ""
    // Reports violations below:
    //    line 1, col 8: Line break before assignment is not allowed [standard:no-line-break-before-assignment]
    ```

Rule id: `standard:no-line-break-before-assignment`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:no-line-break-before-assignment")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_no-line-break-before-assignment = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_no-line-break-before-assignment = disabled
    ```

## No multi spaces

Except in strings, indentation and in KDoc's it is not allowed to have multiple consecutive spaces.

=== "[:material-heart:](#) Ktlint"

    ```kotlin
    fun foo() {
        "foo   " + "  bar"
    }
    ```

=== "[:material-heart-off-outline:](#) Disallowed"

    ```kotlin
    fun    foo(  )    {
        "foo   "      +      "  bar"
    }
    // Reports violations below:
    //    line 1, col 5: Unnecessary long whitespace [standard:no-multi-spaces]
    //    line 1, col 13: Unnecessary long whitespace [standard:no-multi-spaces]
    //    line 1, col 16: Unnecessary long whitespace [standard:no-multi-spaces]
    //    line 2, col 14: Unnecessary long whitespace [standard:no-multi-spaces]
    //    line 2, col 21: Unnecessary long whitespace [standard:no-multi-spaces]
    ```

Rule id: `standard:no-multi-spaces`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:no-multi-spaces")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_no-multi-spaces = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_no-multi-spaces = disabled
    ```

## No trailing whitespaces

Rule id: `standard:no-trailing-spaces`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:no-trailing-spaces")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_no-trailing-spaces = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_no-trailing-spaces = disabled
    ```

## No `Unit` as return type

The `Unit` type is not allowed as return-type of a function.

=== "[:material-heart:](#) Ktlint"

    ```kotlin
    fun foo() {}
    ```

=== "[:material-heart-off-outline:](#) Disallowed"

    ```kotlin
    fun foo(): Unit {}
    // Reports violations below:
    //    line 1, col 12: Unnecessary "Unit" return type [standard:no-unit-return]
    ```

Rule id: `standard:no-unit-return`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:no-unit-return")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_no-unit-return = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_no-unit-return = disabled
    ```

## No unused imports

!!! important
    Starting from KtLint `1.7.0` this rule no longer runs by default. In some cases the rule marks imports as unused, while after removal of the import the code no longer compiles.
    If you insist on running the rule despite its [shortcomings](https://github.com/ktlint/ktlint/issues/3038), you need to enable the rule in the `.editorconfig` by adding:
    ```
    ktlint_standard_no-unused-imports = enabled
    ```
    Newly reported shortcomings to this rule are not guaranteed to be fixed by maintainers of KtLint.

Rule id: `standard:no-unused-imports`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:no-unused-imports")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_no-unused-imports = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_no-unused-imports = disabled
    ```

## No wildcard imports

No wildcard imports except whitelisted imports.

=== "[:material-heart:](#) Ktlint"

    ```kotlin
    import foobar.Bar
    import foobar.Foo
    ```

=== "[:material-heart-off-outline:](#) Disallowed"

    ```kotlin
    import foobar.*
    // Reports violations below:
    //    line 1, col 1: Wildcard import [standard:no-wildcard-imports]
    ```

| Configuration setting                                                                                               | ktlint_official |                   intellij_idea                   |                  android_studio                   |
|:--------------------------------------------------------------------------------------------------------------------|:---------------:|:-------------------------------------------------:|:-------------------------------------------------:|
| `ij_kotlin_packages_to_use_import_on_demand`<br/><i>Defines allowed wildcard imports as a comma separated list.</i> |        -        | `java.util.*,`<br/>`kotlinx.android.synthetic.**` | `java.util.*,`<br/>`kotlinx.android.synthetic.**` |

!!! warning
    In case property `ij_kotlin_packages_to_use_import_on_demand` is not explicitly set, IntelliJ IDEA allows wildcards imports like `java.util.*` which lead to conflicts with the `no-wildcard-imports` rule. See [IntelliJ IDEA configuration](configuration-intellij-idea.md) to prevent such conflicts.

Rule id: `standard:no-wildcard-imports`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:no-wildcard-imports")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_no-wildcard-imports = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_no-wildcard-imports = disabled
    ```

## Semicolon

!!! Note
    This rule was known a the `no-semi` rule in Ktlint `1.x` and before. As of Ktlint `2.x` this rule has been rebranded to `semicolon`. It now also takes care of wrapping statements on the same line which are separated by a semicolon which previously was a responsibility of the `statement-wrapping` rule.

Avoid using unnecessary semicolons. Wrap statements on same line separated by semicolon.

=== "[:material-heart:](#) Ktlint"

    ```kotlin
    fun foo() {
        bar()

        bar()
    }
    ```

=== "[:material-heart-off-outline:](#) Disallowed"

    ```kotlin
    fun foo() {
        ;
        bar()
        ;

        bar()

        ;
    }
    // Reports violations below:
    //    line 2, col 5: Unnecessary semicolon [standard:semicolon]
    //    line 4, col 5: Unnecessary semicolon [standard:semicolon]
    //    line 8, col 5: Unnecessary semicolon [standard:semicolon]
    ```

Rule id: `standard:semicolon`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:semicolon")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_semicolon = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_no-semicolon = disabled
    ```

## Spacing

### Angle bracket spacing

No spaces around angle brackets when used for typing.

=== "[:material-heart:](#) Ktlint"

    ```kotlin
    val foo1: Map<Int, String> = mapOf()
    val foo2: Map<Int, String> = mapOf()
    val foo3: Map<Int, String> = mapOf()
    ```

=== "[:material-heart-off-outline:](#) Disallowed"

    ```kotlin
    val foo1: Map< Int, String> = mapOf()
    val foo2: Map<Int, String > = mapOf()
    val foo3: Map <Int, String> = mapOf()
    // Reports violations below:
    //    line 1, col 15: Unexpected spacing after "<" [standard:spacing-around-angle-brackets]
    //    line 2, col 26: Unexpected spacing before ">" [standard:spacing-around-angle-brackets]
    //    line 3, col 14: Unexpected spacing before "<" [standard:spacing-around-angle-brackets]
    ```

Rule id: `standard:spacing-around-angle-brackets`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:spacing-around-angle-brackets")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_spacing-around-angle-brackets = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_spacing-around-angle-brackets = disabled
    ```

### Annotation spacing

Annotations should be separated by a single line break.

=== "[:material-heart:](#) Ktlint"

    ```kotlin
    class Foo1 {
        @JvmField
        fun foo() {}
    }

    /**
     * block comment
     */
    @Foo @Bar
    class Foo2 {
    }
    ```

=== "[:material-heart-off-outline:](#) Disallowed"

    ```kotlin
    class Foo1 {
      @JvmField
    
      fun foo() {}
    }
    // Reports violations below:
    //    line 3, col 1: No blank line(s) expected between annotation and annotated construct [standard:annotation-spacing]

    @Foo @Bar
    /**
     * block comment
     */
    class FooBar {
    }
    // Reports violations below:
    //    line 2, col 1: No comment(s) expected between annotation and the annotated construct [standard:annotation-spacing]
    ```

Rule id: `standard:annotation-spacing`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:annotation-spacing")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_annotation-spacing = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_annotation-spacing = disabled
    ```

### Blank line between declarations with annotations

Declarations with annotations should be separated by a blank line.

=== "[:material-heart:](#) Ktlint"

    ```kotlin
    class `Foo` {
        fun foo1()
    
        @Bar
        fun foo2()
    }
    ```

=== "[:material-heart-off-outline:](#) Disallowed"

    ```kotlin
    class `Foo` {
        fun foo1()
        @Bar
        fun foo2()
    }
    // Reports violations below:
    //    line 3, col 1: Declarations and declarations with annotations should have an empty space between. [standard:spacing-between-declarations-with-annotations]
    ```

Rule id: `standard:spacing-between-declarations-with-annotations`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:spacing-between-declarations-with-annotations")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_spacing-between-declarations-with-annotations = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_spacing-between-declarations-with-annotations = disabled
    ```

### Blank line between declaration with comments

Declarations with comments should be separated by a blank line.

=== "[:material-heart:](#) Ktlint"

    ```kotlin
    class Foo {
        // some comment 1
        val bar = "bar"
    
        /*
         * some comment 2
         */
        val baz = "baz"
    }
    ```

=== "[:material-heart-off-outline:](#) Disallowed"

    ```kotlin
    class Foo {
        // some comment 1
        val bar = "bar"
        /*
         * some comment 2
         */
        val baz = "baz"
    }
    // Reports violations below:
    //    line 4, col 5: Declarations and declarations with comments should have an empty space between. [standard:spacing-between-declarations-with-comments]
    ```

Rule id: `standard:spacing-between-declarations-with-comments`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:spacing-between-declarations-with-comments")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_spacing-between-declarations-with-comments = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_spacing-between-declarations-with-comments = disabled
    ```

### Colon spacing

Consistent spacing around colon.

=== "[:material-heart:](#) Ktlint"

    ```kotlin
    class Foo1 : Bar

    val foo2: String = "foo2" 
    ```

=== "[:material-heart-off-outline:](#) Disallowed"

    ```kotlin
    class Foo2: Bar
    // Reports violations below:
    //    line 1, col 11: Missing spacing before ":" [standard:colon-spacing]

    class Foo3 :Bar
    // Reports violations below:
    //    line 1, col 13: Missing spacing after ":" [standard:colon-spacing]
    
    class Foo4:Bar
    // Reports violations below:
    //    line 1, col 11: Missing spacing around ":" [standard:colon-spacing]

    val foo1 : String = "foo1" 
    // Reports violations below:
    //    line 1, col 10: Unexpected spacing before ":" [standard:colon-spacing]

    val foo3 :String = "foo3" 
    // Reports violations below:
    //    line 1, col 10: Unexpected spacing before ":" [standard:colon-spacing]
    //    line 1, col 11: Missing spacing after ":" [standard:colon-spacing]
    
    val foo4:String = "foo4" 
    // Reports violations below:
    //    line 1, col 10: Missing spacing after ":" [standard:colon-spacing]
    ```

Rule id: `standard:colon-spacing`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:colon-spacing")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_colon-spacing = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_colon-spacing = disabled
    ```

### Comma spacing

Consistent spacing around comma.

=== "[:material-heart:](#) Ktlint"

    ```kotlin
    val foo1 = Foo(1, 3)
    ```

=== "[:material-heart-off-outline:](#) Disallowed"

    ```kotlin
    val foo2 = Foo(1 ,3)
    // Reports violations below:
    //    line 1, col 17: Unexpected spacing before "," [standard:comma-spacing]
    //    line 1, col 19: Missing spacing after "," [standard:comma-spacing]

    val foo3 = Foo(1,3)
    // Reports violations below:
    //    line 1, col 18: Missing spacing after "," [standard:comma-spacing]

    val foo4 = Foo(1 , 3)
    // Reports violations below:
    //    line 1, col 17: Unexpected spacing before "," [standard:comma-spacing]
    ```

Rule id: `standard:comma-spacing`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:comma-spacing")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_comma-spacing = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_comma-spacing = disabled
    ```

### Comment spacing

The end of line comment sign `//` should be preceded and followed by exactly a space.

=== "[:material-heart:](#) Ktlint"

    ```kotlin
    // comment
   
     val foo1 = "foo1" // comment
    
    fun foo1() {
        System.out.println(
            // comment
            "test",
        )
    }

     fun foo2() {
        // comment  
     } // comment
    ```

=== "[:material-heart-off-outline:](#) Disallowed"

    ```kotlin
    //comment
    // Reports violations below:
    //    line 1, col 1: Missing space after // [standard:comment-spacing]

    val foo2 = "foo2"// comment
    // Reports violations below:
    //    line 1, col 18: Missing space before // [standard:comment-spacing]

    val foo3 = "foo3" //comment
    // Reports violations below:
    //    line 1, col 19: Missing space after // [standard:comment-spacing]

    val foo4 = "foo4"//comment
    // Reports violations below:
    //    line 1, col 18: Missing space after // [standard:comment-spacing]
    //    line 1, col 18: Missing space before // [standard:comment-spacing]

    fun foo1() {
        System.out.println(
             //123
            "test"
        )
    }
    // Reports violations below:
    //    line 3, col 10: Missing space after // [standard:comment-spacing]

    fun foo2() {
      //comment
    }//comment
    // Reports violations below:
    //    line 2, col 3: Missing space after // [standard:comment-spacing]
    //    line 3, col 2: Missing space after // [standard:comment-spacing]
    //    line 3, col 2: Missing space before // [standard:comment-spacing]
    ```

Rule id: `standard:comment-spacing`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:comment-spacing")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_comment-spacing = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_comment-spacing = disabled
    ```

### Curly spacing

Consistent spacing around curly braces.

=== "[:material-heart:](#) Ktlint"

    ```kotlin
    val foo = bar { foo() }
    ```

=== "[:material-heart-off-outline:](#) Disallowed"

    ```kotlin
    val foo = bar{foo()}
    // Reports violations below:
    //    line 1, col 14: Missing spacing around "{" [standard:curly-spacing]
    //    line 1, col 20: Missing spacing before "}" [standard:curly-spacing]
    ```

Rule id: `standard:curly-spacing`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:curly-spacing")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_curly-spacing = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_curly-spacing = disabled
    ```

### Dot spacing

Consistent spacing around dots.

=== "[:material-heart:](#) Ktlint"

    ```kotlin
    fun String.foo() = "foo"
    ```

=== "[:material-heart-off-outline:](#) Disallowed"

    ```kotlin
    fun String . foo() = "foo"
    // Reports violations below:
    //    line 1, col 11: Unexpected spacing before "." [standard:dot-spacing]
    //    line 1, col 13: Unexpected spacing after "." [standard:dot-spacing]
    ```

Rule id: `standard:dot-spacing`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:dot-spacing")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_dot-spacing = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_dot-spacing = disabled
    ```

### Double colon spacing

No spaces around `::`.

=== "[:material-heart:](#) Ktlint"

    ```kotlin
    val foo1 = Foo::class
    ```

=== "[:material-heart-off-outline:](#) Disallowed"

    ```kotlin
    val foo2 = Foo ::class
    // Reports violations below:
    //    line 1, col 15: Unexpected spacing before "::" [standard:double-colon-spacing]

    val foo3 = Foo:: class
    // Reports violations below:
    //    line 1, col 17: Unexpected spacing after "::" [standard:double-colon-spacing]

    val foo4 = Foo :: class
    // Reports violations below:
    //    line 1, col 16: Unexpected spacing around "::" [standard:double-colon-spacing]

    val foo5 = Foo::
        class
    // Reports violations below:
    //    line 1, col 17: Unexpected spacing after "::" [standard:double-colon-spacing]
    ```

Rule id: `standard:double-colon-spacing`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:double-colon-spacing")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_double-colon-spacing = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_double-colon-spacing = disabled
    ```

### Function return type spacing

Consistent spacing around the function return type.

=== "[:material-heart:](#) Ktlint"

    ```kotlin
    fun foo1(): String = "some-result"
    ```

=== "[:material-heart-off-outline:](#) Disallowed"

    ```kotlin
    fun foo2() : String = "some-result"
    // Reports violations below:
    //    line 1, col 11: Unexpected whitespace [standard:function-return-type-spacing]

    fun foo3():  String = "some-result"
    // Reports violations below:
    //    line 1, col 11: Single space expected between colon and return type [standard:function-return-type-spacing]

    fun foo4():String = "some-result"
    // Reports violations below:
    //    line 1, col 11: Single space expected between colon and return type [standard:function-return-type-spacing]

    fun foo5():
        String = "some-result"
    // Reports violations below:
    //    line 1, col 11: Single space expected between colon and return type [standard:function-return-type-spacing]
    ```

| Configuration setting                                                                                                                                                                                                         | ktlint_official | intellij_idea | android_studio |
|:------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|:---------------:|:-------------:|:--------------:|
| `max_line_length`<br/><i>Maximum length of a (regular) line. This property is ignored in case the `max-line-length` rule is disabled, or when using Ktlint via a third party integration that does not provide this rule.</i> |       140       |     `off`     |     `100`      |

Rule id: `standard:function-return-type-spacing`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:function-return-type-spacing")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_function-return-type-spacing = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_function-return-type-spacing = disabled
    ```

### Function start of body spacing

Consistent spacing before start of function body.

=== "[:material-heart:](#) Ktlint"

    ```kotlin
    fun foo1() {
        // do something
    }

    fun foo2(): String {
        doSomething()
        return "some-result"
    }


    fun foo3() = "some-result"

    fun foo4(): String =
        "some-result"

    fun foo5() =
        "some-result"
     
    fun foo6(): String = "some-result"
    ```

=== "[:material-heart-off-outline:](#) Disallowed"

    ```kotlin
    fun foo1()
    {
        // do something
    }
    // Reports violations below:
    //    line 2, col 1: Expected a single white space before start of function body [standard:function-start-of-body-spacing]
    
    fun foo2(): String
    {
        return "some-result"
    }
    // Reports violations below:
    //    line 2, col 1: Expected a single white space before start of function body [standard:function-start-of-body-spacing]

    fun foo3a()= "some-result"
    fun foo3b() ="some-result"
    // Reports violations below:
    //    line 1, col 12: Expected a single white space before assignment of expression body [standard:function-start-of-body-spacing]
    //    line 2, col 13: Expected a single white space between assignment and expression body on same line [standard:function-start-of-body-spacing]
    
    fun foo4a(): String= "some-result"
    fun foo4b(): String ="some-result"
    // Reports violations below:
    //    line 1, col 20: Expected a single white space before assignment of expression body [standard:function-start-of-body-spacing]
    //    line 2, col 21: Expected a single white space between assignment and expression body on same line [standard:function-start-of-body-spacing]

    fun foo5a()=
      "some-result"
    fun foo5b()
        = "some-result"
    // Reports violations below:
    //    line 1, col 12: Expected a single white space before assignment of expression body [standard:function-start-of-body-spacing]
    //    line 3, col 12: Unexpected whitespace [standard:function-start-of-body-spacing]

    fun foo6a(): String=
        "some-result" 
    fun foo6b(): String
        = "some-result" 
    // Reports violations below:
    //    line 1, col 20: Expected a single white space before assignment of expression body [standard:function-start-of-body-spacing]
    //    line 3, col 20: Unexpected whitespace [standard:function-start-of-body-spacing]
    ```

Rule id: `standard:function-start-of-body-spacing`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:function-start-of-body-spacing")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_function-start-of-body-spacing = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_function-start-of-body-spacing = disabled
    ```

### Function type reference spacing

Consistent spacing in the type reference before a function.

=== "[:material-heart:](#) Ktlint"

    ```kotlin
    fun String.foo1() = "some-result"
    ```

=== "[:material-heart-off-outline:](#) Disallowed"

    ```kotlin
    fun String .foo2() = "some-result"
    // Reports violations below:
    //    line 1, col 11: Unexpected whitespace [standard:function-type-reference-spacing]

    fun String
        .foo3() = "some-result"
    // Reports violations below:
    //    line 1, col 11: Unexpected whitespace [standard:function-type-reference-spacing]

    fun String? .foo4() = "some-result"
    // Reports violations below:
    //    line 1, col 12: Unexpected whitespace [standard:function-type-reference-spacing]

    fun String?
        .foo5() = "some-result"
    // Reports violations below:
    //    line 1, col 12: Unexpected whitespace [standard:function-type-reference-spacing]
    ```

Rule id: `standard:function-type-reference-spacing`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:function-type-reference-spacing")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_function-type-reference-spacing = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_function-type-reference-spacing = disabled
    ```

### Fun keyword spacing

Consistent spacing after the fun keyword.

=== "[:material-heart:](#) Ktlint"

    ```kotlin
    fun foo1() = "some-result"
    ```

=== "[:material-heart-off-outline:](#) Disallowed"

    ```kotlin
    fun  foo2() = "some-result"
    // Reports violations below:
    //    line 1, col 4: Single space expected after the fun keyword [standard:fun-keyword-spacing]

    fun
    foo3() = "some-result"
    // Reports violations below:
    //    line 1, col 4: Single space expected after the fun keyword [standard:fun-keyword-spacing]
    ```

Rule id: `standard:fun-keyword-spacing`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:fun-keyword-spacing")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_fun-keyword-spacing = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_fun-keyword-spacing = disabled
    ```

### KDoc wrapping

A KDoc comment should start and end on a line that does not contain any other element.

=== "[:material-heart:](#) Ktlint"

    ```kotlin
    /** Some KDoc comment 1 */
    val foo1 = "foo1"
    ```

=== "[:material-heart-off-outline:](#) Disallowed"

    ```kotlin
    /** Some KDoc comment 1 */ val foo1 = "foo1"
    // Reports violations below:
    //    line 1, col 27: A KDoc comment may not be followed by any other element on that same line [standard:kdoc-wrapping]

    val foo2 = "foo2" /** Some KDoc comment
                       * with a newline
                       */
    // Reports violations below:
    //    line 1, col 19: A KDoc comment after any other element on the same line must be separated by a new line [standard:kdoc-wrapping]
    ```

Rule id: `standard:kdoc-wrapping`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:kdoc-wrapping")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_kdoc-wrapping = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_kdoc-wrapping = disabled
    ```

### Keyword spacing

Requires consistent spacing around keywords.

=== "[:material-heart:](#) Ktlint"

    ```kotlin
    fun foo() {
        if (true) {
            doSomething()
        }
    }
    ```

=== "[:material-heart-off-outline:](#) Disallowed"

    ```kotlin
    fun foo() {
        if(true) {
            doSomething()
        }
    }
    // Reports violations below:
    //    line 2, col 7: Missing spacing after "if" [standard:keyword-spacing]
    ```

Rule id: `standard:keyword-spacing`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:keyword-spacing")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_keyword-spacing = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_keyword-spacing = disabled
    ```

### Modifier list spacing

Requires consistent spacing between modifiers in and after the last modifier in a modifier list.

=== "[:material-heart:](#) Ktlint"

    ```kotlin
    abstract class Foo1 {
        protected abstract suspend fun foo()
    }
    ```

=== "[:material-heart-off-outline:](#) Disallowed"

    ```kotlin
    abstract  class Foo1 {
        protected  abstract  suspend  fun foo()
    }
    // Reports violations below:
    //    line 1, col 9: Single whitespace expected after modifier [standard:modifier-list-spacing]
    //    line 2, col 14: Single whitespace expected after modifier [standard:modifier-list-spacing]
    //    line 2, col 24: Single whitespace expected after modifier [standard:modifier-list-spacing]
    //    line 2, col 33: Single whitespace expected after modifier [standard:modifier-list-spacing]

    abstract
    class Foo2 {
        protected
        abstract
        suspend
        fun foo()
    }
    // Reports violations below:
    //    line 1, col 9: Single whitespace expected after modifier [standard:modifier-list-spacing]
    //    line 3, col 14: Single whitespace expected after modifier [standard:modifier-list-spacing]
    //    line 4, col 13: Single whitespace expected after modifier [standard:modifier-list-spacing]
    //    line 5, col 12: Single whitespace expected after modifier [standard:modifier-list-spacing]
    ```

Rule id: `standard:modifier-list-spacing`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:modifier-list-spacing")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_modifier-list-spacing = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_modifier-list-spacing = disabled
    ```

### Nullable type spacing

Disallows spaces in a nullable type.

=== "[:material-heart:](#) Ktlint"

    ```kotlin
    val foo1: String? = null

    val foo2: List<String?> = listOf(null)
    ```

=== "[:material-heart-off-outline:](#) Disallowed"

    ```kotlin
    val foo1: String ? = null
    // Reports violations below:
    //    line 1, col 17: Unexpected whitespace [standard:nullable-type-spacing]

    val foo2: List<String ?> = listOf(null)
    // Reports violations below:
    //    line 1, col 22: Unexpected whitespace [standard:nullable-type-spacing]
    ```

Rule id: `standard:nullable-type-spacing`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:nullable-type-spacing")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_nullable-type-spacing = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_nullable-type-spacing = disabled
    ```

### Operator spacing

Requires consistent spacing around operators.

=== "[:material-heart:](#) Ktlint"

    ```kotlin
    val foo1 = 1 + 2
    ```

=== "[:material-heart-off-outline:](#) Disallowed"

    ```kotlin
    val foo2 = 1+2
    // Reports violations below:
    //    line 1, col 13: Missing spacing around "+" [standard:op-spacing]

    val foo3 = 1- 2
    // Reports violations below:
    //    line 1, col 13: Missing spacing before "-" [standard:op-spacing]

    val foo4 = 1 *2
    // Reports violations below:
    //    line 1, col 15: Missing spacing after "*" [standard:op-spacing]
    ```

Rule id: `standard:op-spacing`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:op-spacing")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_op-spacing = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_op-spacing = disabled
    ```

### Parameter list spacing

Requires consistent spacing inside the parameter list.

=== "[:material-heart:](#) Ktlint"

    ```kotlin
    fun foo1(a: Any) = "some-result"
    
    fun foo2() = "some-result"
    ```

=== "[:material-heart-off-outline:](#) Disallowed"

    ```kotlin
    fun foo2(a : Any) = "some-result"
    // Reports violations below:
    //    line 1, col 11: Unexpected whitespace [standard:parameter-list-spacing]

    fun foo3( a: Any ) = "some-result"
    // Reports violations below:
    //    line 1, col 10: Unexpected whitespace [standard:parameter-list-spacing]
    //    line 1, col 17: Unexpected whitespace [standard:parameter-list-spacing]

    fun foo4(a: Any,b: Any) = "some-result"
    // Reports violations below:
    //    line 1, col 16: Whitespace after ',' is missing [standard:parameter-list-spacing]

    fun foo5(a: Any,  b: Any) = "some-result"
    // Reports violations below:
    //    line 1, col 17: Expected a single space [standard:parameter-list-spacing]

    fun foo6(
    ) = "some-result"
    // Reports violations below:
    //    line 1, col 10: Unexpected whitespace [standard:parameter-list-spacing]
    ```

| Configuration setting                                                                                                                                                                                                         | ktlint_official | intellij_idea | android_studio |
|:------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|:---------------:|:-------------:|:--------------:|
| `max_line_length`<br/><i>Maximum length of a (regular) line. This property is ignored in case the `max-line-length` rule is disabled, or when using Ktlint via a third party integration that does not provide this rule.</i> |       140       |     `off`     |     `100`      |

Rule id: `standard:parameter-list-spacing`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:parameter-list-spacing")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_parameter-list-spacing = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_parameter-list-spacing = disabled
    ```

### Parenthesis spacing

Requires consistent spacing around parenthesis.

=== "[:material-heart:](#) Ktlint"

    ```kotlin 
    val foo = ((1 + 2) / 3)

    class Foo : Bar {
        constructor(string: String) : super()
    }
    ```
    
=== "[:material-heart-off-outline:](#) Disallowed"

    ```kotlin
    val foo = ( ( 1 + 2 ) / 3 )
    // Reports violations below:
    //    line 1, col 12: Unexpected spacing after "(" [standard:paren-spacing]
    //    line 1, col 14: Unexpected spacing after "(" [standard:paren-spacing]
    //    line 1, col 20: Unexpected spacing before ")" [standard:paren-spacing]
    //    line 1, col 26: Unexpected spacing before ")" [standard:paren-spacing]

    class Foo : Bar {
        constructor(string: String) : super ()
    }
    // Reports violations below:
    //    line 2, col 40: Unexpected spacing before "(" [standard:paren-spacing]
    ```

Rule id: `standard:paren-spacing`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:paren-spacing")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_paren-spacing = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_paren-spacing = disabled
    ```

### Range spacing

Requires consistent spacing around range operators.

=== "[:material-heart:](#) Ktlint"

    ```kotlin
    val foo1 = (1..12 step 2).last
    ```

=== "[:material-heart-off-outline:](#) Disallowed"

    ```kotlin
    val foo2 = (1.. 12 step 2).last
    // Reports violations below:
    //    line 1, col 16: Unexpected spacing after ".." [standard:range-spacing]

    val foo3 = (1 .. 12 step 2).last
    // Reports violations below:
    //    line 1, col 15: Unexpected spacing around ".." [standard:range-spacing]

    val foo4 = (1 ..12 step 2).last
    // Reports violations below:
    //    line 1, col 14: Unexpected spacing before ".." [standard:range-spacing]
    ```

Rule id: `standard:range-spacing`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:range-spacing")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_range-spacing = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_range-spacing = disabled
    ```

### Spacing between function name and opening parenthesis

Requires consistent spacing between function name and opening parenthesis.

=== "[:material-heart:](#) Ktlint"

    ```kotlin
    fun foo() = "foo"
    ```

=== "[:material-heart-off-outline:](#) Disallowed"

    ```kotlin
    fun foo () = "foo"
    // Reports violations below:
    //    line 1, col 8: Unexpected whitespace [standard:spacing-between-function-name-and-opening-parenthesis]
    ```

Rule id: `standard:spacing-between-function-name-and-opening-parenthesis`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:spacing-between-function-name-and-opening-parenthesis")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_spacing-between-function-name-and-opening-parenthesis = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_spacing-between-function-name-and-opening-parenthesis = disabled
    ```

### Square brackets spacing

Checks for spacing around square brackets.

=== "[:material-heart:](#) Ktlint"

    ```kotlin
    val foo1 = bar[1]

    val foo2 =
       bar[
           1,
           2,
       ]

    @Foo(
        fooBar1 = ["foo", "bar"],
        fooBar2 = [
            "foo",
            "bar",
        ],
    )
    fun foo() {}
    ```

=== "[:material-heart-off-outline:](#) Disallowed"

    ```kotlin
    val foo1a = bar [ 1]
    // Reports violations below:
    //    line 1, col 17: Unexpected spacing around '[' [standard:square-brackets-spacing]

    val foo1b = bar[1 ]
    // Reports violations below:
    //    line 1, col 18: Unexpected spacing before ']' [standard:square-brackets-spacing]

    val foo1c = bar[ 1 ]
    // Reports violations below:
    //    line 1, col 17: Unexpected spacing after '[' [standard:square-brackets-spacing]
    //    line 1, col 19: Unexpected spacing before ']' [standard:square-brackets-spacing]

    @Foo(
        fooBar1 = [ "foo", "bar"],
        fooBar2 = ["foo", "baz" ],
        fooBar3 = [ "foo", "baz" ],
    )
    fun foo() {}
    // Reports violations below:
    //    line 2, col 16: Unexpected spacing after '[' [standard:square-brackets-spacing]
    //    line 3, col 28: Unexpected spacing before ']' [standard:square-brackets-spacing]
    //    line 4, col 16: Unexpected spacing after '[' [standard:square-brackets-spacing]
    //    line 4, col 29: Unexpected spacing before ']' [standard:square-brackets-spacing]
    ```

Rule id: `standard:square-brackets-spacing`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:square-brackets-spacing")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_square-brackets-spacing = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_square-brackets-spacing = disabled
    ```

### Then spacing

Enforces consistent spacing around the `then` block in an `if`-statement.
=== "[:material-heart:](#) Ktlint"

    ```kotlin
    fun foo() {
        if (true) true
        if (true) (0) else (1)
        if (true) print(0) else (1)
    }
    ```

=== "[:material-heart-off-outline:](#) Disallowed"

    ```kotlin
    fun foo() {
        if (true)true
        if (true)(0)else (1)
        if (true)print(0)else (1)
    }
    // Reports violations below:
    //    line 2, col 14: Expected a whitespace before 'then' block [standard:then-spacing]
    //    line 3, col 14: Expected a whitespace before 'then' block [standard:then-spacing]
    //    line 3, col 17: Expected a whitespace after 'then' block [standard:then-spacing]
    //    line 4, col 14: Expected a whitespace before 'then' block [standard:then-spacing]
    //    line 4, col 22: Expected a whitespace after 'then' block [standard:then-spacing]
    ```

Rule id: `standard:then-spacing`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:then-spacing")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_then-spacing = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_then-spacing = disabled
    ```

### Try catch finally spacing

Enforces consistent spacing in `try { .. } catch { .. } finally { .. }`.

=== "[:material-heart:](#) Ktlint"

    ```kotlin
    fun foo1() =
        try {
            // do something
        } catch (exception: Exception) {
            // handle exception
        } finally {
            // clean up
        }
    ```

=== "[:material-heart-off-outline:](#) Disallowed"

    ```kotlin
    fun foo2() =
        try { /* ... */ } catch (exception: Exception) { /* ... */ } finally { /* ... */ }
    // Reports violations below:
    //    line 2, col 10: Expected a newline after '{' [standard:try-catch-finally-spacing]
    //    line 2, col 21: Expected a newline before '}' [standard:try-catch-finally-spacing]
    //    line 2, col 53: Expected a newline after '{' [standard:try-catch-finally-spacing]
    //    line 2, col 64: Expected a newline before '}' [standard:try-catch-finally-spacing]
    //    line 2, col 75: Expected a newline after '{' [standard:try-catch-finally-spacing]
    //    line 2, col 86: Expected a newline before '}' [standard:try-catch-finally-spacing]

    fun foo3() = 
        try {
            // do something
        }
        catch (exception: Exception) {
            // handle exception
        }
        finally {
            // clean up
        }
    // Reports violations below:
    //    line 5, col 5: A single space is required before 'catch' [standard:try-catch-finally-spacing]
    //    line 8, col 5: A single space is required before 'finally' [standard:try-catch-finally-spacing]
    ```

Rule id: `standard:try-catch-finally-spacing`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:try-catch-finally-spacing")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_try-catch-finally-spacing = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_try-catch-finally-spacing = disabled
    ```

!!! Note
    This rule is only run when `ktlint_code_style` is set to `ktlint_official` or when the rule is enabled explicitly.

### Type argument list spacing

Disallows spacing before and after the angle brackets of a type argument list.

=== "[:material-heart:](#) Ktlint"

    ```kotlin
    val foo = ArrayList<Foo>()

    class Foo<T> : Bar<T>() {
      fun baz() = listOf<T>()
    }
    ```

=== "[:material-heart-off-outline:](#) Disallowed"

    ```kotlin
    val foo = ArrayList < Foo > ()
    // Reports violations below:
    //    line 1, col 20: No whitespace expected at this position [standard:type-argument-list-spacing]
    //    line 1, col 22: No whitespace expected at this position [standard:type-argument-list-spacing]
    //    line 1, col 26: No whitespace expected at this position [standard:type-argument-list-spacing]
    //    line 1, col 28: No whitespace expected at this position [standard:type-argument-list-spacing]

    class Foo<T> : Bar < T >() {}
    // Reports violations below:
    //    line 1, col 19: No whitespace expected at this position [standard:type-argument-list-spacing]
    //    line 1, col 21: No whitespace expected at this position [standard:type-argument-list-spacing]
    //    line 1, col 23: No whitespace expected at this position [standard:type-argument-list-spacing]
    ```

Rule id: `standard:type-argument-list-spacing`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:type-argument-list-spacing")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_type-argument-list-spacing = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_type-argument-list-spacing = disabled
    ```

### Type parameter list spacing

Disallows spacing after a type parameter list in function and class declarations.

=== "[:material-heart:](#) Ktlint"

    ```kotlin
    fun <T> foo1(t: T) = "some-result"
    ```

=== "[:material-heart-off-outline:](#) Disallowed"

    ```kotlin
    fun<T> foo2(t: T) = "some-result"
    // Reports violations below:
    //    line 1, col 4: Expected a single space [standard:type-parameter-list-spacing]

    fun <T>foo3(t: T) = "some-result"
    // Reports violations below:
    //    line 1, col 8: Expected a single space [standard:type-parameter-list-spacing]

    fun<T>foo4(t: T) = "some-result"
    // Reports violations below:
    //    line 1, col 4: Expected a single space [standard:type-parameter-list-spacing]
    //    line 1, col 7: Expected a single space [standard:type-parameter-list-spacing]
    ```

Rule id: `standard:type-parameter-list-spacing`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:type-parameter-list-spacing")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_type-parameter-list-spacing = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_type-parameter-list-spacing = disabled
    ```

### Unary operator spacing

Disallows spaces around unary operators.

=== "[:material-heart:](#) Ktlint"

    ```kotlin
    fun foo1(i: Int) = i++

    fun foo2(i: Int) = ++i
    ```

=== "[:material-heart-off-outline:](#) Disallowed"

    ```kotlin
    fun foo1(i: Int) = i ++
    // Reports violations below:
    //    line 1, col 21: Unexpected spacing in i ++ [standard:unary-op-spacing]

    fun foo2a(i: Int) = ++ i
    fun foo2b(i: Int) = ++
        i
    // Reports violations below:
    //    line 1, col 23: Unexpected spacing in ++ i [standard:unary-op-spacing]
    //    line 2, col 23: Unexpected spacing in ++\n    i [standard:unary-op-spacing]
    ```

Rule id: `standard:unary-op-spacing`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:unary-op-spacing")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_unary-op-spacing = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_unary-op-spacing = disabled
    ```

## String template

Enforces consistent string templates (`$v` instead of `${v}`, `${p.v}` instead of `${p.v.toString()}`)

=== "[:material-heart:](#) Ktlint"

    ```kotlin
    val foo = "$foo hello"
    ```

=== "[:material-heart-off-outline:](#) Disallowed"

    ```kotlin
    val foo = "${foo} hello"
    // Reports violations below:
    //    line 1, col 13: Redundant curly braces [standard:string-template]
    ```

Rule id: `standard:string-template`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:string-template")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_string-template = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_string-template = disabled
    ```

## String template indent

Enforces consistent string template indentation for multiline string templates which are post-fixed with `.trimIndent()`. The opening and closing `"""` are placed on separate lines and the indentation of the content of the template is aligned with the `"""`.

=== "[:material-heart:](#) Ktlint"

    ```kotlin
    val foo =
        """
        line1
        line2
        """.trimIndent()
    
    fun foo() {
        // The opening """ can not be wrapped to next line as that would result in a compilation error
        return """
            line1
            line2
            """.trimIndent()
    }
    ```

=== "[:material-heart-off-outline:](#) Disallowed"

    ```kotlin
    val foo = """
              line1
              line2
              """.trimIndent()
    // TODO: to be fixed in https://github.com/ktlint/ktlint/issues/3536
    // Reports violations below:
    //    line 1, col 11: Expected newline before multiline string template [standard:string-template-indent]
    //    line 2, col 1: Unexpected indent inside raw string literal. Expected: 4. Found: 10 [standard:string-template-indent]
    //    line 2, col 1: Unexpected indent inside raw string literal. Expected: 4. Found: 10 [standard:string-template-indent]
    //    line 2, col 1: Unexpected indent inside raw string literal. Expected: 4. Found: 10 [standard:string-template-indent]
    //    line 2, col 1: Unexpected indent inside raw string literal. Expected: 4. Found: 10 [standard:string-template-indent]
    //    line 2, col 1: Unexpected indent inside raw string literal. Expected: 4. Found: 10 [standard:string-template-indent]
    //    line 2, col 1: Unexpected indent inside raw string literal. Expected: 4. Found: 10 [standard:string-template-indent]
    //    line 3, col 1: Unexpected indent inside raw string literal. Expected: 4. Found: 10 [standard:string-template-indent]
    //    line 3, col 1: Unexpected indent inside raw string literal. Expected: 4. Found: 10 [standard:string-template-indent]
    //    line 3, col 1: Unexpected indent inside raw string literal. Expected: 4. Found: 10 [standard:string-template-indent]
    //    line 3, col 1: Unexpected indent inside raw string literal. Expected: 4. Found: 10 [standard:string-template-indent]
    //    line 3, col 1: Unexpected indent inside raw string literal. Expected: 4. Found: 10 [standard:string-template-indent]
    //    line 3, col 1: Unexpected indent inside raw string literal. Expected: 4. Found: 10 [standard:string-template-indent]
    //    line 4, col 1: Unexpected indent inside raw string literal. Expected: 4. Found: 10 [standard:string-template-indent]
    //    line 4, col 1: Unexpected indent inside raw string literal. Expected: 4. Found: 10 [standard:string-template-indent]
    //    line 4, col 1: Unexpected indent inside raw string literal. Expected: 4. Found: 10 [standard:string-template-indent]
    //    line 4, col 1: Unexpected indent inside raw string literal. Expected: 4. Found: 10 [standard:string-template-indent]
    //    line 4, col 1: Unexpected indent inside raw string literal. Expected: 4. Found: 10 [standard:string-template-indent]
    //    line 4, col 1: Unexpected indent inside raw string literal. Expected: 4. Found: 10 [standard:string-template-indent]

    fun foo() {
        return """
            line1
            line2
        """.trimIndent()
    }
    // TODO: to be fixed in https://github.com/ktlint/ktlint/issues/3536
    // Reports violations below:
    //    line 5, col 1: Unexpected indent inside raw string literal. Expected: 8. Found: 4 [standard:string-template-indent]
    //    line 5, col 1: Unexpected indent inside raw string literal. Expected: 8. Found: 4 [standard:string-template-indent]
    //    line 5, col 1: Unexpected indent inside raw string literal. Expected: 8. Found: 4 [standard:string-template-indent]
    //    line 5, col 1: Unexpected indent inside raw string literal. Expected: 8. Found: 4 [standard:string-template-indent]
    //    line 5, col 1: Unexpected indent inside raw string literal. Expected: 8. Found: 4 [standard:string-template-indent]
    //    line 5, col 1: Unexpected indent inside raw string literal. Expected: 8. Found: 4 [standard:string-template-indent]
    ```

Rule id: `standard:string-template-indent`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:string-template-indent")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_string-template-indent = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_string-template-indent = disabled
    ```

!!! Note
    This rule is only run when `ktlint_code_style` is set to `ktlint_official` or when the rule is enabled explicitly.

## Trailing comma on call site

Enforces consistent removal (default) or adding of trailing commas on call site.

=== "[:material-heart:](#) Ktlint (ktlint_official, intellij_idea)"

    ```kotlin
    val foo =
        FooWrapper(
            Foo(
                a = 3,
                b = 4,
            ),
        )
    ```

=== "[:material-heart-off-outline:](#) Disallowed (ktlint_official, intellij_idea)"

    ```kotlin
    val foo =
        FooWrapper(Foo(
            a = 3,
            b = 4,
        ),)
    // Reports violations below:
    //    line 5, col 6: Unnecessary trailing comma before ")" [standard:trailing-comma-on-call-site]
    ```

=== "[:material-heart:](#) Ktlint (android_studio)"

    ```kotlin
    val foo =
        FooWrapper(
            Foo(
                a = 3,
                b = 4
            )
        )
    ```

=== "[:material-heart-off-outline:](#) Disallowed (android_studio)"

    ```kotlin
    val foo =
        FooWrapper(Foo(
            a = 3,
            b = 4,
        ),)
    // Reports violations below:
    //    line 4, col 14: Unnecessary trailing comma before ")" [standard:trailing-comma-on-call-site]
    //    line 5, col 6: Unnecessary trailing comma before ")" [standard:trailing-comma-on-call-site]
    ```

| Configuration setting                                                                                                                                                                                                                                                                                                                                                                                                                               | ktlint_official | intellij_idea | android_studio |
|:----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|:---------------:|:-------------:|:--------------:|
| `ij_kotlin_allow_trailing_comma_on_call_site`<br/><i>Defines whether a trailing comma (or no trailing comma) should be enforced on the calling site, e.g. argument-list, when-entries, lambda-arguments, indices, etc. When set, IntelliJ IDEA uses this property to <b>allow</b> usage of a trailing comma by discretion of the developer. KtLint however uses this setting to <b>enforce</b> consistent usage of the trailing comma when set.</i> |     `true`      |    `true`     |    `false`     |

!!! note
    Although the [Kotlin coding conventions](https://kotlinlang.org/docs/reference/coding-conventions.html#trailing-commas) leaves it to the developer's discretion to use trailing commas on the call site, it also states that usage of trailing commas has several benefits:
    
     * It makes version-control diffs cleaner – as all the focus is on the changed value.
     * It makes it easy to add and reorder elements – there is no need to add or delete the comma if you manipulate elements.
     * It simplifies code generation, for example, for object initializers. The last element can also have a comma.

    KtLint values *consistent* formatting more than a per-situation decision, and therefore uses this setting to *enforce/disallow* usage of trailing comma's on the calling site.

Rule id: `standard:trailing-comma-on-call-site`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:trailing-comma-on-call-site")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_trailing-comma-on-call-site = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_trailing-comma-on-call-site = disabled
    ```

## Trailing comma on declaration site

Enforces consistent removal (default) or adding of trailing commas on declaration site.

=== "[:material-heart:](#) Ktlint (ktlint_official, intellij_idea)"

    ```kotlin
    class FooWrapper(
        val foo: Foo = Foo(
            a = 3,
            b = 4,
        ),
    )
    ```

=== "[:material-heart-off-outline:](#) Disallowed (ktlint_official, intellij_idea)"

    ```kotlin
    class FooWrapper(val foo: Foo = Foo(
        a = 3,
        b = 4
    ))
    // Reports violations below:
    //    line 4, col 2: Missing trailing comma before ")" [standard:trailing-comma-on-declaration-site]
    ```

=== "[:material-heart:](#) Ktlint (android_studio)"

    ```kotlin
    class FooWrapper(
        val foo: Foo = Foo(
            a = 3,
            b = 4,
        )
    )
    ```

=== "[:material-heart-off-outline:](#) Disallowed (android_studio)"

    ```kotlin
    class FooWrapper(val foo: Foo = Foo(
        a = 3,
        b = 4,
    ),)
    // Reports violations below:
    //    line 4, col 2: Unnecessary trailing comma before ")" [standard:trailing-comma-on-declaration-site]
    ```

| Configuration setting                                                                                                                                                                                                                                                                                                                                                                                                                                      | ktlint_official | intellij_idea | android_studio |
|:-----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|:---------------:|:-------------:|:--------------:|
| `ij_kotlin_allow_trailing_comma`<br/><i>Defines whether a trailing comma (or no trailing comma) should be enforced on the defining site, e.g. parameter-list, type-argument-list, lambda-value-parameters, enum-entries, etc. When set, IntelliJ IDEA uses this property to <b>allow</b> usage of a trailing comma by discretion of the developer. KtLint however uses this setting to <b>enforce</b> consistent usage of the trailing comma when set.</i> |     `true`      |    `true`     |    `false`     |

!!! note
    The [Kotlin coding conventions](https://kotlinlang.org/docs/reference/coding-conventions.html#trailing-commas) encourages the usage of trailing commas on the declaration site, but leaves it to the developer's discretion to use trailing commas on the call site. But next to this, it also states that usage of trailing commas has several benefits:
    
     * It makes version-control diffs cleaner – as all the focus is on the changed value.
     * It makes it easy to add and reorder elements – there is no need to add or delete the comma if you manipulate elements.
     * It simplifies code generation, for example, for object initializers. The last element can also have a comma.

   KtLint values *consistent* formatting more than a per-situation decision, and therefore uses this setting to *enforce/disallow* usage of trailing comma's in declarations.

Rule id: `standard:trailing-comma-on-declaration-site`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:trailing-comma-on-declaration-site")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_trailing-comma-on-declaration-site = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_trailing-comma-on-declaration-site = disabled
    ```

## Type argument comment

Disallows comments to be placed at certain locations inside a type argument.

=== "[:material-heart:](#) Ktlint"

    ```kotlin
    fun Foo<
        /* some comment */ 
        out Any
        >.foo1() {}

    fun Foo<
        // some comment 
        out Any
        >.foo2() {}
    ```

=== "[:material-heart-off-outline:](#) Disallowed"

    ```kotlin
    fun Foo<out /* some comment */ Any>.foo1() {}
    // Reports violations below:
    //    line 1, col 13: A (block or EOL) comment inside or on same line after a 'type_projection' is not allowed. It may be placed on a separate line above. [standard:type-argument-comment]

    fun Foo<
        out Any, // some comment
        >.foo2() {}
    // Reports violations below:
    //    line 2, col 14: A comment in a 'type_argument_list' is only allowed when placed on a separate line [standard:type-argument-comment]
    ```

!!! note
    In some projects it is an accepted practice to use EOL comments to document the parameter *before* the comma as is shown below:
    ```kotlin
    fun Foo<
        out Bar1, // some comment
        out Bar2, // some other comment
    >.foo() {}
    ```
    Although this code sample might look ok, it is semantically and programmatically unclear to which type `some comment` refers. From the developer perspective it might be clear that it belongs to type `Bar1`. From the parsers perspective, it does belong to type `Bar2`.

Rule id: `standard:type-argument-comment`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:type-argument-comment")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_type-argument-comment = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_type-argument-comment = disabled
    ```

## Type parameter comment

Disallows comments to be placed at certain locations inside a type parameter.

=== "[:material-heart:](#) Ktlint"

    ```kotlin
    class Foo1<
        /* some comment */ 
        out Bar
        >

    class Foo2<
        // some comment 
        out Bar
        >
    ```

=== "[:material-heart-off-outline:](#) Disallowed"

    ```kotlin
    class Foo1<in /* some comment */ Bar>
    // Reports violations below:
    //    line 1, col 15: A (block or EOL) comment inside or on same line after a 'type_parameter' is not allowed. It may be placed on a separate line above. [standard:type-parameter-comment]

    class Foo2<
        in Bar, // some comment
        >
    // Reports violations below:
    //    line 2, col 13: A comment in a 'value_argument_list' is only allowed when placed on a separate line [standard:type-parameter-comment]
    ```

!!! note
    In some projects, it is an accepted practice to use EOL comments to document the parameter *before* the comma as is shown below:
    ```kotlin
    class Foo<
        out Bar1, // some comment
        out Bar2, // some other comment
    >
    ```
   Although this code sample might look ok, it is semantically and programmatically unclear on which parameter `some comment` refers. From the developer perspective, it might be clear that it belongs to type `Bar1`. From the parsers perspective, it does belong to type `Bar2`.

Rule id: `standard:type-parameter-comment`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:type-parameter-comment")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_type-parameter-comment = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_type-parameter-comment = disabled
    ```

## Unnecessary parenthesis before trailing lambda

An empty parentheses block before a lambda is redundant.

=== "[:material-heart:](#) Ktlint"

    ```kotlin
    val foo = "some-string".count { it == '-' }
    ```

=== "[:material-heart-off-outline:](#) Disallowed"

    ```kotlin
    val foo = "some-string".count() { it == '-' }
    // Reports violations below:
    //    line 1, col 30: Empty parentheses in function call followed by lambda are unnecessary [standard:unnecessary-parentheses-before-trailing-lambda]
    ```

Rule id: `standard:unnecessary-parentheses-before-trailing-lambda`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:unnecessary-parentheses-before-trailing-lambda")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_unnecessary-parentheses-before-trailing-lambda = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_unnecessary-parentheses-before-trailing-lambda = disabled
    ```

## Value argument comment

Disallows comments to be placed at certain locations inside a value argument.

=== "[:material-heart:](#) Ktlint"

    ```kotlin
    val foo1 =
        foo(
            /* some comment */
            bar = "bar"
        )

    val foo2 =
        foo(
            // some comment
            bar = "bar"
        )
    ```

=== "[:material-heart-off-outline:](#) Disallowed"

    ```kotlin
    val foo1 = foo(bar /* some comment */ = "bar")
    // Reports violations below:
    //    line 1, col 20: A (block or EOL) comment inside or on same line after a 'value_argument' is not allowed. It may be placed on a separate line above. [standard:value-argument-comment]

    val foo2 = 
        foo(
            bar = // some comment
                "bar"
        )
    // Reports violations below:
    //    line 3, col 15: A (block or EOL) comment inside or on same line after a 'value_argument' is not allowed. It may be placed on a separate line above. [standard:value-argument-comment]
    ```

Rule id: `standard:value-argument-comment`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:value-argument-comment")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_value-argument-comment = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_value-argument-comment = disabled
    ```

## Value parameter comment

Disallows comments to be placed at certain locations inside a value argument.

=== "[:material-heart:](#) Ktlint"

    ```kotlin
    class Foo1(
        /** some kdoc */
        bar: String = "bar"
    )

    class Foo2(
        /* some comment */
        bar: String = "bar"
    )

    class Foo3(
        // some comment
        bar: String = "bar"
    )
    ```

=== "[:material-heart-off-outline:](#) Disallowed"

    ```kotlin
    class Foo1(
       bar: String = /** some kdoc */ "bar"
    )
    // Reports violations below:
    //    line 2, col 18: A comment inside or on same line after a 'value_parameter' is not allowed. It may be placed on a separate line above. [standard:value-parameter-comment]

    class Foo2(
       bar: String = /* some comment */ "bar"
    )
    // Reports violations below:
    //    line 2, col 18: A comment inside or on same line after a 'value_parameter' is not allowed. It may be placed on a separate line above. [standard:value-parameter-comment]

    class Foo3(
        bar: String =
           // some comment
           "bar"
    )
    // Reports violations below:
    //    line 3, col 8: A comment inside or on same line after a 'value_parameter' is not allowed. It may be placed on a separate line above. [standard:value-parameter-comment]
    ```

Rule id: `standard:value-parameter-comment`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:value-parameter-comment")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_value-parameter-comment = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_value-parameter-comment = disabled
    ```

## When-entry bracing

Enforces consistent usages of braces inside the when-statement. All when-entries in the when-statement should use braces around their bodies in case at least one when-entry has a multiline body, or when the body is surrounded by braces.

Braces are helpful for following reasons:

- Bodies of the when-conditions are all aligned at same column position
- Closing braces helps in separating the when-conditions

=== "[:material-heart:](#) Ktlint"

    ```kotlin
    val foo1 =
        when (bar) {
            BAR1 -> "bar1"
            BAR2 -> "bar2"
            else -> null
        }

    val foo2 =
        when (bar) {
            BAR1 -> {
                "bar1"
            }
            BAR2 -> {
                "bar2"
            }
            else -> {
                null
            }
        }
    ```

=== "[:material-heart-off-outline:](#) Disallowed"

    ```kotlin
    val foo3 =
        when (bar) {
            BAR1 -> "bar1"
            BAR2 -> {
                "bar2"
            }
            else -> null
        }
    // Reports violations below:
    //    line 3, col 17: Body of when entry should be surrounded by braces if any when entry body is surrounded by braces or has a multiline body [standard:when-entry-bracing]
    //    line 7, col 17: Body of when entry should be surrounded by braces if any when entry body is surrounded by braces or has a multiline body [standard:when-entry-bracing]

    val foo4 =
        when (bar) {
            BAR1 -> "bar1"
            BAR2 ->
                "bar2"
            else -> null
        }
    // Reports violations below:
    //    line 3, col 17: Body of when entry should be surrounded by braces if any when entry body is surrounded by braces or has a multiline body [standard:when-entry-bracing]
    //    line 5, col 13: Body of when entry should be surrounded by braces if any when entry body is surrounded by braces or has a multiline body [standard:when-entry-bracing]
    //    line 6, col 17: Body of when entry should be surrounded by braces if any when entry body is surrounded by braces or has a multiline body [standard:when-entry-bracing]
    ```

Rule id: `standard:when-entry-bracing`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:when-entry-bracing")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_when-entry-bracing = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_when-entry-bracing = disabled
    ```

!!! Note
    This rule is only run when `ktlint_code_style` is set to `ktlint_official` or when the rule is enabled explicitly.

## Wrapping

### Argument list wrapping

All arguments should either be on the same line, or on a separate line.

=== "[:material-heart:](#) Ktlint"

    ```kotlin
    val foo =
        foo(
            a,
            b,
            c,
        )
    ```

=== "[:material-heart-off-outline:](#) Disallowed"

    ```kotlin
    val foo =
        foo(
            a,
            b, c,
        )
    // Reports violations below:
    //    line 4, col 12: Argument should be on a separate line (unless all arguments can fit a single line) [standard:argument-list-wrapping]
    ```

| Configuration setting                                                                                                                                                                                                         | ktlint_official | intellij_idea | android_studio |
|:------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|:---------------:|:-------------:|:--------------:|
| `ktlint_argument_list_wrapping_ignore_when_parameter_count_greater_or_equal_than`                                                                                                                                             |     `unset`     |       8       |       8        |
| `max_line_length`<br/><i>Maximum length of a (regular) line. This property is ignored in case the `max-line-length` rule is disabled, or when using Ktlint via a third party integration that does not provide this rule.</i> |       140       |     `off`     |     `100`      |

Rule id: `standard:argument-list-wrapping`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:argument-list-wrapping")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_argument-list-wrapping = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_argument-list-wrapping = disabled
    ```

### Chain wrapping

When wrapping chained calls `.`, `?.` and `?:` should be placed on the next line

=== "[:material-heart:](#) Ktlint"

    ```kotlin
    val foo1 =
        listOf(1, 2, 3)
            .filter { it > 2 }!!
            .takeIf { it.count() > 100 }
            ?.sum()

    val foo2 =
        foo()
            ?: bar
    ```

=== "[:material-heart-off-outline:](#) Disallowed"

    ```kotlin
    val foo1 =
        listOf(1, 2, 3).
            filter { it > 2 }!!.
            takeIf { it.count() > 100 }?.
            sum()
    // Reports violations below:
    //    line 2, col 20: Line must not end with "." [standard:chain-wrapping]
    //    line 3, col 28: Line must not end with "." [standard:chain-wrapping]
    //    line 4, col 36: Line must not end with "?." [standard:chain-wrapping]

    val foo2 =
        foo() ?:
            bar
    // Reports violations below:
    //    line 2, col 11: Line must not end with "?:" [standard:chain-wrapping]
    ```

Rule id: `standard:chain-wrapping`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:chain-wrapping")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_chain-wrapping = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_chain-wrapping = disabled
    ```

### Comment wrapping

A block comment cannot precede other code on the same line. No multiline block comment can start after code on the same line.

=== "[:material-heart:](#) Ktlint"

    ```kotlin
    // Some comment 1
    val foo1 = "foo1"

    val foo2 = { /* no-op */ } 
    ```

=== "[:material-heart-off-outline:](#) Disallowed"

    ```kotlin
    /* Some comment 1 */ val foo1 = "foo1"
    // Reports violations below:
    //    line 1, col 22: A block comment may not be followed by any other element on that same line [standard:comment-wrapping]

    val foo3 = "foo" /* Some comment
                      * with a newline
                      */
    // Reports violations below:
    //    line 1, col 18: A block comment after any other element on the same line must be separated by a new line [standard:comment-wrapping]
    ```

Rule id: `standard:comment-wrapping`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:comment-wrapping")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_comment-wrapping = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_comment-wrapping = disabled
    ```

### Context receiver wrapping

!!! important
    Context receivers are deprecated starting from Kotlin 2.2.0 and will be removed in a future version. Once KtLint is upgraded to a Kotlin version that no longer supports context receivers, then you will not be able to use that KtLint version as long as your code still contains context receiver.

!!! tip
    This rule does not affect context parameters. See rule `context-parameter-list-wrapping` for wrapping of context parameters.

Wraps the context receiver list containing a context receiver to a separate line regardless of maximum line length. If the maximum line length is configured and is exceeded, wrap the context receivers and if needed its projection types to separate lines.

=== "[:material-heart:](#) Ktlint"

    ```kotlin
    // Context receiver fits on single line
    context(Foo)
    fun foo1()
    
    // Context receiver does not fit on single line
    // Assume that the last allowed character is
    // at the X character on the right                            X
    context(
        Fooooooooooooooooooo1,
        Foooooooooooooooooooooooooooooo2
    )
    fun foo2()
    
    // Context receiver with an argument having a type argument list does not fit on single line
    // Assume that the last allowed character is
    // at the X character on the right      X
    context(
      Fooooooooooooooooooooooo<
            Foo,
            Bar,
            >
    )
    fun foo3()
    ```

=== "[:material-heart-off-outline:](#) Disallowed"

    ```kotlin
    // Should be wrapped regardless of whether max line length is set
    context(Foo) fun foo1()
    // Reports violations below:
    //    line 2, col 14: Expected a newline after the context receiver [standard:context-receiver-wrapping]

    // Context receiver does not fit onsingle line
    // Assume that the last allowed character is
    // at the X character on the right                            X
    context(Fooooooooooooooooooo1, Foooooooooooooooooooooooooooooo2)
    fun foo2()
    // Reports violations below:
    //    line 4, col 9: Newline expected before context receiver as max line length is violated [standard:context-receiver-wrapping]
    //    line 4, col 32: Newline expected before context receiver as max line length is violated [standard:context-receiver-wrapping]
    //    line 4, col 64: Newline expected before closing parenthesis as max line length is violated [standard:context-receiver-wrapping]
    //    line 4, col 64: Exceeded max line length (63) [standard:max-line-length]

    // Context receiver with an argument having a type argument list does not fit on single line
    // Assume that the last allowed character is
    // at the X character on the right      X
    context(Fooooooooooooooooooooooo<Foo, Bar>)
    fun foo3()
    // Reports violations below:
    //    line 4, col 9: Newline expected before context receiver as max line length is violated [standard:context-receiver-wrapping]
    //    line 4, col 42: Exceeded max line length (41) [standard:max-line-length]
    //    line 4, col 43: Newline expected before closing parenthesis as max line length is violated [standard:context-receiver-wrapping]
    ```

| Configuration setting                                                                                                                                                                                                         | ktlint_official | intellij_idea | android_studio |
|:------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|:---------------:|:-------------:|:--------------:|
| `max_line_length`<br/><i>Maximum length of a (regular) line. This property is ignored in case the `max-line-length` rule is disabled, or when using Ktlint via a third party integration that does not provide this rule.</i> |       140       |     `off`     |     `100`      |

Rule id: `standard:context-receiver-wrapping`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:context-receiver-wrapping")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_context-receiver-wrapping = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_context-receiver-wrapping = disabled
    ```
   
### Context parameter list wrapping

!!! tip
    This rule does not affect context receivers. See rule `context-receiver-wrapping` for wrapping of context receivers.

!!! note
    Upon introduction in Ktlint 1.7.0 this rule was named `context-receiver-list-wrapping`. In Ktlint 2.0.0 the rule has been renamed to `context-parameter-list-wrapping` to keep naming aligned with Kotlin naming.

Wraps the context receiver list containing a context parameter to a separate line regardless of maximum line length. If the maximum line length is configured and is exceeded, wrap the context receivers and if needed its projection types to separate lines.

=== "[:material-heart:](#) Ktlint"

    ```kotlin
    // Context parameter list fits on single line
    context(_: Foo)
    fun foo1()
    
    // Context parameter list does not fit on single line
    // Assume that the last allowed character is
    // at the X character on the right                                        X
    context(
        foo1: Fooooooooooooooooooo1,
        foo2: Foooooooooooooooooooooooooooooo2
    )
    fun foo2()
    
    // Context parameter list with an argument having a type argument list does not fit on single line
    // Assume that the last allowed character is
    // at the X character on the right      X
    context(
        _: Foooooooooooooooooooo<
            Foo,
            Bar,
            >
    )
    fun foo3()
    ```

=== "[:material-heart-off-outline:](#) Disallowed"

    ```kotlin
    // Should be wrapped regardless of whether max line length is set
    context(_: Foo) fun foo1()
    // Reports violations below:
    //    line 2, col 17: Expected a newline after the context parameter [standard:context-parameter-list-wrapping]

    // Context parameter list does not fit onsingle line
    // Assume that the last allowed character is
    // at the X character on the right                                        X
    context(foo1: Fooooooooooooooooooo1, foo2: Foooooooooooooooooooooooooooooo2)
    fun foo2()
    // Reports violations below:
    //    line 4, col 9: Newline expected before context parameter as max line length is violated [standard:context-parameter-list-wrapping]
    //    line 4, col 38: Newline expected before context parameter as max line length is violated [standard:context-parameter-list-wrapping]
    //    line 4, col 76: Newline expected before closing parenthesis as max line length is violated [standard:context-parameter-list-wrapping]
    //    line 4, col 76: Exceeded max line length (75) [standard:max-line-length]

    // Context parameter list with an argument having a type argument list does not fit on single line
    // Assume that the last allowed character is
    // at the X character on the right      X
    context(_: Foooooooooooooooooooo<Foo, Bar>)
    fun foo3()
    // Reports violations below:
    //    line 4, col 9: Newline expected before context parameter as max line length is violated [standard:context-parameter-list-wrapping]
    //    line 4, col 42: Exceeded max line length (41) [standard:max-line-length]
    //    line 4, col 43: Newline expected before closing parenthesis as max line length is violated [standard:context-parameter-list-wrapping]
    ```

| Configuration setting                                                                                                                                                                                                         | ktlint_official | intellij_idea | android_studio |
|:------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|:---------------:|:-------------:|:--------------:|
| `max_line_length`<br/><i>Maximum length of a (regular) line. This property is ignored in case the `max-line-length` rule is disabled, or when using Ktlint via a third party integration that does not provide this rule.</i> |       140       |     `off`     |     `100`      |

Rule id: `standard:context-parameter-list-wrapping`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:context-parameter-list-wrapping")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_context-parameter-list-wrapping = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_context-parameter-list-wrapping = disabled
    ```

### Enum wrapping

Each individual enum entry should be on a separate line. Multiple enums cannot be on the same line. In case the enumeration contains enum entries and declarations, those are to be separated by a blank line.

=== "[:material-heart:](#) Ktlint"

    ```kotlin
    enum class Foo1 { A, B, C, D }

    enum class Foo2 {
        A,
        B,
        C,
        D,
        ;

        fun foo() = "foo"
    }
    ```

=== "[:material-heart-off-outline:](#) Disallowed"

    ```kotlin
    enum class Foo1 {
        A,
        B, C,
        D
    }
    // Reports violations below:
    //    line 3, col 8: Enum entry should start on a separate line [standard:enum-wrapping]

    enum class Foo2 {
        A;
        fun foo() = "foo"
    }
    // Reports violations below:
    //    line 3, col 1: Expected blank line between enum entries and other declaration(s) [standard:enum-wrapping]
    ```

Rule id: `standard:enum-wrapping`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:enum-wrapping")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_enum-wrapping = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_enum-wrapping = disabled
    ```

### If else wrapping

A single line if-statement should be kept simple. It may contain no more than one else-branch. The branches may not be wrapped in a block.

=== "[:material-heart:](#) Ktlint"

    ```kotlin
    fun foo1() {
        if (true) foo2()
        if (true) foo2() else foo3()
    }
    ```

=== "[:material-heart-off-outline:](#) Disallowed"

    ```kotlin
    fun foo1() {
        if (true) if (false) foo2() else foo3()
        if (true) foo2() else if (false) foo3() else foo4()
        if (true) { foo2() } else foo3()
        if (true) foo2() else { if (false) foo3() else foo4() }
    }
    // Reports violations below:
    //    line 2, col 15: Expected a newline [standard:if-else-wrapping]
    //    line 2, col 26: Expected a newline [standard:if-else-wrapping]
    //    line 2, col 33: Expected a newline [standard:if-else-wrapping]
    //    line 2, col 38: Expected a newline [standard:if-else-wrapping]
    //    line 3, col 15: Expected a newline [standard:if-else-wrapping]
    //    line 3, col 22: Expected a newline [standard:if-else-wrapping]
    //    line 3, col 38: Expected a newline [standard:if-else-wrapping]
    //    line 3, col 45: Expected a newline [standard:if-else-wrapping]
    //    line 3, col 50: Expected a newline [standard:if-else-wrapping]
    //    line 4, col 15: A single line if-statement should be kept simple. The 'THEN' may not be wrapped in a block. [standard:if-else-wrapping]
    //    line 5, col 27: A single line if-statement should be kept simple. The 'ELSE' may not be wrapped in a block. [standard:if-else-wrapping]
    ```

Rule id: `standard:if-else-wrapping`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:if-else-wrapping")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_if-else-wrapping = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_if-else-wrapping = disabled
    ```

!!! Note
    This rule is only run when `ktlint_code_style` is set to `ktlint_official` or when the rule is enabled explicitly.

### Multiline expression wrapping

Multiline expressions on the right hand side of an expression are forced to start on a separate line. Expressions in return statement are excluded as that would result in a compilation error.

Setting `ktlint_function_signature_body_expression_wrapping` of the `function-signature` rule takes precedence when set to `default`. This setting keeps the first line of a multiline expression body on the same line as the end of function signature as long as the max line length is not exceeded. In that case, this rule does not wrap the multiline expression. 

=== "[:material-heart:](#) Ktlint"

    ```kotlin
    val foo =
        foo(
            parameterName =
                "The quick brown fox "
                    .plus("jumps ")
                    .plus("over the lazy dog"),
        )
    ```

=== "[:material-heart-off-outline:](#) Disallowed"

    ```kotlin
    val foo = foo(
        parameterName = "The quick brown fox "
            .plus("jumps ")
            .plus("over the lazy dog"),
    )
    // Reports violations below:
    //    line 1, col 11: A multiline expression should start on a new line [standard:multiline-expression-wrapping]
    //    line 2, col 21: A multiline expression should start on a new line [standard:multiline-expression-wrapping]
    ```

Rule id: `standard:multiline-expression-wrapping`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:multiline-expression-wrapping")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_multiline-expression-wrapping = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_multiline-expression-wrapping = disabled
    ```

!!! Note
    This rule is only run when `ktlint_code_style` is set to `ktlint_official` or when the rule is enabled explicitly.

### Parameter list wrapping

When class/function signature doesn't fit on a single line, each parameter must be on a separate line.

!!! Note
    Wrapping of parameters is also influenced by the `function-signature` rule.

=== "[:material-heart:](#) Ktlint (ktlint_official)"

    ```kotlin
    class Foo1a(a: String, b: String, c: String)
    class Foo1b(
        a: String,
        b: String,
        c: String
    )
    
    fun foo1a(a: Any, b: Any, c: Any)
    fun foo1b(
        a: Any,
        b: Any,
        c: Any
    )
    
    fun foo2(
        @Bar fooBar: FooBar
    )
    ```
    
=== "[:material-heart-off-outline:](#) Disallowed (ktlint_official)"

    ```kotlin
    class Foo(
        a: String, b: String,
        c: String
    )
    // Reports violations below:
    //    line 2, col 16: Parameter should start on a newline [standard:parameter-list-wrapping]

    fun foo1(
        a: Any,
        b: Any, c: Any
    )
    // Reports violations below:
    //    line 3, col 13: Parameter should start on a newline [standard:parameter-list-wrapping]

    fun foo2(@Bar fooBar: FooBar)
    // Reports violations below:
    //    line 1, col 10: Parameter should start on a newline [standard:parameter-list-wrapping]
    //    line 1, col 29: Missing newline before ")" [standard:parameter-list-wrapping]
    ```

=== "[:material-heart:](#) Ktlint (android_studio, intellij_idea)"

    ```kotlin
    class Foo1a(a: String, b: String, c: String)
    class Foo1b(
        a: String,
        b: String,
        c: String
    )
    
    fun foo1a(a: Any, b: Any, c: Any)
    fun foo1b(
        a: Any,
        b: Any,
        c: Any
    )
    
    fun foo2a(@Bar fooBar: FooBar)
    fun foo2b(
        @Bar fooBar: FooBar
    )
    ```

=== "[:material-heart-off-outline:](#) Disallowed (android_studio, intellij_idea)"

    ```kotlin
    class Foo(
        a: String, b: String,
        c: String
    )
    // Reports violations below:
    //    line 2, col 16: Parameter should start on a newline [standard:parameter-list-wrapping]

    fun foo1(
        a: Any,
        b: Any, c: Any
    )
    // Reports violations below:
    //    line 3, col 13: Parameter should start on a newline [standard:parameter-list-wrapping]
    ```

| Configuration setting                                                                                                                                                                                                         | ktlint_official | intellij_idea | android_studio |
|:------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|:---------------:|:-------------:|:--------------:|
| `max_line_length`<br/><i>Maximum length of a (regular) line. This property is ignored in case the `max-line-length` rule is disabled, or when using Ktlint via a third party integration that does not provide this rule.</i> |       140       |     `off`     |     `100`      |

Rule id: `standard:parameter-list-wrapping`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:parameter-list-wrapping")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_parameter-list-wrapping = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_parameter-list-wrapping = disabled
    ```

### Parameter wrapping

When a function or class parameter doesn't fit on a single line, wrap the type or value to a separate line.

=== "[:material-heart:](#) Ktlint (ktlint_official)"

    ```kotlin
    // Class parameter is too long to fit on single line
    // Assume that the last allowed character is
    // at the X character on the right           X
    class Bar(
        val foooooooooooooooooooooooooTooLong:
            Foo,
    )

    // Function parameter is too long to fit on single line
    // Assume that the last allowed character is
    // at the X character on the right           X
    fun bar(
      foooooooooooooooooooooooooooooTooLong:
            Foo,
    )
    ```

=== "[:material-heart-off-outline:](#) Disallowed (ktlint_official)"

    ```kotlin
    // Class parameter is too long to fit on single line
    // Assume that the last allowed character is
    // at the X character on the right           X
    class Bar(
        val foooooooooooooooooooooooooTooLong: Foo,
    )
    // Reports violations below:
    //    line 5, col 43: Missing newline before "Foo" [standard:parameter-wrapping]
    //    line 5, col 47: Exceeded max line length (46) [standard:max-line-length]

    // Function parameter is too long to fit on single line
    // Assume that the last allowed character is
    // at the X character on the right           X
    fun bar(
        foooooooooooooooooooooooooooooTooLong: Foo,
    )
    // Reports violations below:
    //    line 5, col 43: Missing newline before "Foo" [standard:parameter-wrapping]
    //    line 5, col 47: Exceeded max line length (46) [standard:max-line-length]
    ```

=== "[:material-heart:](#) Ktlint (android_studio, intellij_idea)"

    ```kotlin
    // Class parameter is too long to fit on single line
    // Assume that the last allowed character is
    // at the X character on the right           X
    class Bar(
        val foooooooooooooooooooooooooTooLong:
        Foo,
    )

    // Function parameter is too long to fit on single line
    // Assume that the last allowed character is
    // at the X character on the right           X
    fun bar(
      foooooooooooooooooooooooooooooTooLong:
      Foo,
    )
    ```

=== "[:material-heart-off-outline:](#) Disallowed (android_studio, intellij_idea)"

    ```kotlin
    // Class parameter is too long to fit on single line
    // Assume that the last allowed character is
    // at the X character on the right           X
    class Bar(
        val foooooooooooooooooooooooooTooLong: Foo,
    )
    // Reports violations below:
    //    line 5, col 43: Missing newline before "Foo" [standard:parameter-wrapping]
    //    line 5, col 47: Exceeded max line length (46) [standard:max-line-length]

    // Function parameter is too long to fit on single line
    // Assume that the last allowed character is
    // at the X character on the right           X
    fun bar(
        foooooooooooooooooooooooooooooTooLong: Foo,
    )
    // Reports violations below:
    //    line 5, col 43: Missing newline before "Foo" [standard:parameter-wrapping]
    //    line 5, col 47: Exceeded max line length (46) [standard:max-line-length]
    ```

| Configuration setting                                                                                                                                                                                                         | ktlint_official | intellij_idea | android_studio |
|:------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|:---------------:|:-------------:|:--------------:|
| `max_line_length`<br/><i>Maximum length of a (regular) line. This property is ignored in case the `max-line-length` rule is disabled, or when using Ktlint via a third party integration that does not provide this rule.</i> |       140       |     `off`     |     `100`      |

Rule id: `standard:parameter-wrapping`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:parameter-wrapping")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_parameter-wrapping = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_parameter-wrapping = disabled
    ```

### Property wrapping

When a property doesn't fit on a single line, wrap the type or value to a separate line.

=== "[:material-heart:](#) Ktlint"

    ```kotlin
    // Assume that the last allowed character is
    // at the X character on the right          X
    val aVariableWithALooooooooooooongName:
        String
    ```

=== "[:material-heart-off-outline:](#) Disallowed"

    ```kotlin
    // Assume that the last allowed character is
    // at the X character on the right          X
    val aVariableWithALooooooooooooongName: String
    // Reports violations below:
    //    line 3, col 40: Missing newline before "String" [standard:property-wrapping]
    //    line 3, col 46: Exceeded max line length (45) [standard:max-line-length]
    ```

| Configuration setting                                                                                                                                                                                                         | ktlint_official | intellij_idea | android_studio |
|:------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|:---------------:|:-------------:|:--------------:|
| `max_line_length`<br/><i>Maximum length of a (regular) line. This property is ignored in case the `max-line-length` rule is disabled, or when using Ktlint via a third party integration that does not provide this rule.</i> |       140       |     `off`     |     `100`      |

Rule id: `standard:property-wrapping`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:property-wrapping")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_property-wrapping = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_property-wrapping = disabled
    ```

### Statement wrapping

A function, class/object body or other block body statement has to be placed on different line than the braces of the body block.

=== "[:material-heart:](#) Ktlint"

    ```kotlin
    fun foo() {
        if (true) {
            // do something
        }
    }

    class Foo1 {
        val a = 0
        val b = 1
    }

    enum class Foo2 { FOO, BAR }

    enum class Foo3 {
        FOO,
        BAR,
    }
    ```

=== "[:material-heart-off-outline:](#) Disallowed"

    ```kotlin
    fun foo() { if (true) {
            // do something
        }
    }
    // Reports violations below:
    //    line 1, col 13: Missing newline after '{' [standard:statement-wrapping]

    class A { val a = 0
        val b = 1 }
    // Reports violations below:
    //    line 1, col 11: Missing newline after '{' [standard:statement-wrapping]
    //    line 2, col 15: Missing newline before '}' [standard:statement-wrapping]
    ```

Rule id: `standard:statement-wrapping`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:statement-wrapping")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_statement-wrapping = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_statement-wrapping = disabled
    ```

### Wrapping

Inserts missing newlines (for example, between parentheses of a multi-line function call).

=== "[:material-heart:](#) Ktlint"

    ```kotlin
    val foo =
        foo(
            a,
            b,
            c,
        )
    ```

=== "[:material-heart-off-outline:](#) Disallowed"

    ```kotlin
    val foo = foo(
        a,
        b,
        c)
    // Reports violations below:
    //    line 4, col 5: Missing newline before ")" [standard:wrapping]
    ```

| Configuration setting                                                                                                                                                                                                         | ktlint_official | intellij_idea | android_studio |
|:------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|:---------------:|:-------------:|:--------------:|
| `max_line_length`<br/><i>Maximum length of a (regular) line. This property is ignored in case the `max-line-length` rule is disabled, or when using Ktlint via a third party integration that does not provide this rule.</i> |       140       |     `off`     |     `100`      |

Rule id: `standard:wrapping`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:wrapping")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_wrapping = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_wrapping = disabled
    ```
