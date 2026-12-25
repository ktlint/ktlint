!!! important
    Up and until Ktlint version `0.47`, experimental were located in a separate `experimental` rule set. As of Ktlint version `0.48`, each rule set can optionally define experimental rules.

All experimental rules described below are part of the `standard` rule set of Ktlint. To enable all experimental rules (from all rule sets), set `editorconfig` property below:
```ini
[*.{kt,kts}]
ktlint_experimental=enabled
```
Also see [enable/disable specific rules](configuration-ktlint.md#disable-rules).

## Annotation ordering

Kotlin has a variety of annotation notation. Normally those would not be mixed together. But if they do, KtLint distinct them in the following groups (in order of most important to least important):

1. Annotations without use-site target (e.g. `@Alpha`)
2. Grouped annotations without use-site target  (e.g. `@[Beta Epsilon]`)
3. Annotations with use-site target (e.g. `get:[Gamma Kappa]` or `set:[Lambda]`)

Within each group the annotations are sorted alphabetically. Optionally, specific annotations can be pinned to a fixed position using the `.editorconfig` property `ktlint_annotation_ordering`. Pinned annotations appear first in the specified order; all remaining annotations follow in alphabetical order.

If the `annotation` rule is configured to allow multiple annotations to be placed on the same line, those annotation are sorted in a similar way.

=== "[:material-heart:]() Ktlint"

    ```kotlin
    @Alpha
    @Delta
    @[Beta Epsilon]
    @get:[Gamma Kappa]
    @set:Lambda
    val foo: String
    
    // Additional '.editorconfig' settings:
    //     ktlint_annotation_ordering = Suppress,Deprecated
    @Suppress("FOO")
    @Deprecated("Use bar instead")
    @Alpha
    fun foo() {}
    
    // With `annotation` rule configured to allow multiple annotations on the same line
    @Alpha @Beta fun foo()
    @Alpha @Delta @[Beta Epsilon] @get:[Gamma Kappa] @set:Lambda val foo: String
    ```

=== "[:material-heart-off-outline:]() Disallowed"

    ```kotlin
    @set:Lambda
    @get:[Kappa Gamma]
    @Delta
    @[Epsilon Beta]
    @Alpha
    val foo: String
    // Reports violations below:
    //    line 1, col 1: Annotation with use-site target '@set:Lambda' should be sorted after all annotations without use-site target [standard:annotation-ordering]

    // Additional '.editorconfig' settings:
    //     ktlint_annotation_ordering = Suppress,Deprecated
    @Deprecated("Use bar instead")
    @Suppress("FOO")
    @Alpha
    fun foo() {}
    // Reports violations below:
    //    line 3, col 1: Annotation '@Deprecated("Use bar instead")' should be sorted after '@Suppress("FOO")' according to the configured annotation order 'Suppress, Deprecated, *' [standard:annotation-ordering]

    // With `annotation` rule configured to allow multiple annotations on the same line
    @Beta @Alpha fun foo()
    @set:Lambda @get:[Kappa Gamma] @Delta @[Epsilon Beta] @Alpha val foo: String
    // Reports violations below:
    //    line 2, col 1: Annotation '@Beta' should be sorted after '@Alpha' [standard:annotation-ordering]
    //    line 3, col 1: Annotation with use-site target '@set:Lambda' should be sorted after all annotations without use-site target [standard:annotation-ordering]
    ```

| Configuration setting                                                                                                                                                                                                                              | ktlint_official | intellij_idea | android_studio |
|:---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|:---------------:|:-------------:|:--------------:|
| `ktlint_annotation_ordering`<br/><i>Comma-separated list of annotation names defining a fixed ordering. Listed annotations are placed first in the specified order; remaining annotations are sorted alphabetically. List the annotation names without the `@` prefix.</i> |     `unset`     |    `unset`    |    `unset`     |

Rule id: `standard:annotation-ordering`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:annotation-ordering")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_annotation-ordering = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_annotation-ordering = disabled
    ```

## Argument list joining

Joins a value argument list to a single line when it can be written as a single line that fits within `max_line_length`. A value argument list that contains a multiline argument value, or a comment, is not rewritten to a single line even if it would fit. 

!!! note
    When property `max-line-length` is set to `off` this rule is not executed.

=== "[:material-heart:]() Ktlint"

    ```kotlin
    val foo1 = foo(a = "a", b = "b")

    val foo2 = foo(a = "a", b = "b") {
        bar()
    }

    val foo3 =
        foo(
            a = "a",
            b = {
                bar()
            },
        )
    ```

=== "[:material-heart-off-outline:]() Disallowed (ktlint_official, android_studio)"

    ```kotlin
    // Assume that the last allowed character is
    // at the X character on the right   X
    val foo1 =
        foo(
            a = "a",
            b =
                "b",
        )
    // Reports violations below:
    //    line 4, col 8: Argument list can be written on a single line [standard:argument-list-joining]
    //    line 6, col 12: Value of named argument can be written on the same line as the argument name [standard:argument-list-joining]
    
    // Assume that the last allowed character is
    // at the X character on the right       X
    public class Foo : Bar(
        "foo",
        bar =
            "Bar",
    ) 
    // Reports violations below:
    //    line 3, col 23: Argument list can be written on a single line [standard:argument-list-joining]
    //    line 5, col 10: Value of named argument can be written on the same line as the argument name [standard:argument-list-joining]

    // Assume that the last allowed character is
    // at the X character on the right                       X
    @Target(
        AnnotationTarget.CLASS,
        AnnotationTarget.FUNCTION,
    )
    annotation class Foo
    // Reports violations below:
    //    line 3, col 8: Argument list can be written on a single line [standard:argument-list-joining]

    // Assume that the last allowed character is
    // at the X character on the right                X
    class Foo {
        public constructor() : this(
            "foo",
            bar =
                "bar"
        )
    }
    // Reports violations below:
    //    line 4, col 32: Argument list can be written on a single line [standard:argument-list-joining]
    //    line 6, col 14: Value of named argument can be written on the same line as the argument name [standard:argument-list-joining]
    ```


| Configuration setting                                                                                                                                                                                                         | ktlint_official | intellij_idea | android_studio |
|:------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|:---------------:|:-------------:|:--------------:|
| `ktlint_argument_list_wrapping_ignore_when_parameter_count_greater_or_equal_than`                                                                                                                                             |     `unset`     |       8       |       8        |
| `max_line_length`<br/><i>Maximum length of a (regular) line. This property is ignored in case the `max-line-length` rule is disabled, or when using Ktlint via a third party integration that does not provide this rule.</i> |       140       |     `off`     |     `100`      |

Rule id: `standard:argument-list-joining`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:argument-list-joining")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_argument-list-joining = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_argument-list-joining = disabled
    ```

## Blank line before file annotation

Requires a blank line before the file annotation unless that file annotation is on the first line of the file.

!!! note
    This rule is ignored for `intellij_idea` code style.

=== "[:material-heart:]() Ktlint (ktlint_official, android_studio)"
    <!-- ktlint-doc: do-not-split-in-sub-examples-on-blank-line -->

    ```kotlin
    /*
     * Copyright comment
     */

    @file:Foo
    ```

=== "[:material-heart-off-outline:]() Disallowed (ktlint_official, android_studio)"

    ```kotlin
    /*
     * Copyright comment
     */
    @file:Foo
    // Reports violations below:
    //    line 4, col 1: Expected a blank line before the file annotation(s) [standard:blank-line-before-file-annotation]
    ```

Rule id: `standard:blank-line-before-file-annotation`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:blank-line-before-file-annotation")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_blank-line-before-file-annotation = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_blank-line-before-file-annotation = disabled
    ```

## Blank line before imports

Requires a blank line before the imports unless the imports starts at the first line of the file.

!!! note
    This rule is ignored for `intellij_idea` code style.

=== "[:material-heart:]() Ktlint (ktlint_official, android_studio)"

    ```kotlin
    package bar

    import foo
    ```

=== "[:material-heart-off-outline:]() Disallowed (ktlint_official, android_studio)"

    ```kotlin
    package bar
    import foo
    // Reports violations below:
    //    line 2, col 1: Expected a blank line before the import(s) [standard:blank-line-before-imports]
    ```

Rule id: `standard:blank-line-before-imports`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:blank-line-before-imports")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_blank-line-before-imports = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_blank-line-before-imports = disabled
    ```

## Blank line before package

Requires a blank line before the package statement unless the package statement is the first line of the file.

!!! note
    This rule is ignored for `intellij_idea` code style.

=== "[:material-heart:]() Ktlint (ktlint_official, android_studio)"

    ```kotlin
    @file:Bar

    package foo
    ```

=== "[:material-heart-off-outline:]() Disallowed (ktlint_official, android_studio)"

    ```kotlin
    @file:Bar
    package foo
    // Reports violations below:
    //    line 2, col 1: Expected a blank line before the package statement [standard:blank-line-before-package]
    ```

Rule id: `standard:blank-line-before-package`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:blank-line-before-package")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_blank-line-before-package = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_blank-line-before-package = disabled
    ```

!!! Note
    This rule is only run when `ktlint_code_style` is set to `ktlint_official` or `android_studio` or when the rule is enabled explicitly.

## Call expression wrapping

In case a call expression does not fit on the line, the lambda expression, and/or the value argument list after a reference expression are wrapped. 

=== "[:material-heart:]() Ktlint"

    ```kotlin
    // Assume that the last allowed character is
    // at the X character on the right   X
    val foo1 = barrrrr() {
        "some message"
    }
   
    // Assume that the last allowed character is
    // at the X character on the right   X
     val foo2 = bar(
        "foobarrrrrrrrrrrrrrrr"
    ) { "some message" }

    // Assume that the last allowed character is
    // at the X character on the right   X
    val foo3 = bar(
        "foobarrrrrrrrrrrrrrrr"
    ) {
        "some longgggggggggg message"
    }
    ```

=== "[:material-heart-off-outline:]() Disallowed"

    ```kotlin
    // Assume that the last allowed character is
    // at the X character on the right   X
    val foo1 = barrrrr() { "some message" }
    // Reports violations below:
    //    line 3, col 22: Expected new line after '{' [standard:call-expression-wrapping]
    //    line 3, col 39: Expected new line before '}' [standard:call-expression-wrapping]
    //    line 3, col 39: Exceeded max line length (38) [standard:max-line-length]

    // Assume that the last allowed character is
    // at the X character on the right   X
    val foo2 = bar("foobarrrrrrrrrrrrrrrr") { "some message" }
    // Reports violations below:
    //    line 3, col 15: Expected new line after '(' [standard:call-expression-wrapping]
    //    line 3, col 39: Expected new line before ')' [standard:call-expression-wrapping]
    //    line 3, col 39: Exceeded max line length (38) [standard:max-line-length]
    //    line 3, col 41: Expected new line after '{' [standard:call-expression-wrapping]
    //    line 3, col 58: Expected new line before '}' [standard:call-expression-wrapping]

    // Assume that the last allowed character is
    // at the X character on the right   X
    val foo3 = bar("foobarrrrrrrrrrrrrrrr") { "some longgggggggggg message" }
    // Reports violations below:
    //    line 3, col 15: Expected new line after '(' [standard:call-expression-wrapping]
    //    line 3, col 39: Expected new line before ')' [standard:call-expression-wrapping]
    //    line 3, col 39: Exceeded max line length (38) [standard:max-line-length]
    //    line 3, col 41: Expected new line after '{' [standard:call-expression-wrapping]
    //    line 3, col 73: Expected new line before '}' [standard:call-expression-wrapping]
    ```

Rule id: `standard:call-expression-wrapping`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:call-expression-wrapping")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_call-expression-wrapping = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_call-expression-wrapping = disabled
    ```

## Elvis chain wrapping

Wraps every elvis operator (`?:`) in a chain of elvis operators to a separate line as soon as two or more elvis operators of that chain are on the same line, or when some but not all elvis operators of that chain are wrapped. The chain is wrapped regardless of whether it fits within `max_line_length`. An expression with a single elvis operator is not changed by this rule.

!!! note
    Elvis operators inside a string template are ignored. The IntelliJ IDEA property `ij_kotlin_wrap_elvis_expressions` is ignored as well.

=== "[:material-heart:]() Ktlint"

    ```kotlin
    val label1 = selected?.displayName ?: fallback?.displayName

    val label2 =
        selected?.displayName
            ?: fallback?.displayName

    val label3 =
        selected?.displayName
            ?: fallback?.displayName
            ?: "unknown"
    ```

=== "[:material-heart-off-outline:]() Disallowed"

    ```kotlin
    val label1 =
        selected?.displayName ?: fallback?.displayName ?: "unknown"
    // Reports violations below:
    //    line 2, col 27: Newline expected before '?:' in a chain of elvis operators [standard:elvis-chain-wrapping]
    //    line 2, col 52: Newline expected before '?:' in a chain of elvis operators [standard:elvis-chain-wrapping]

    val label2 =
        selected?.displayName ?: fallback?.displayName
            ?: "unknown"
    // Reports violations below:
    //    line 2, col 27: Newline expected before '?:' in a chain of elvis operators [standard:elvis-chain-wrapping]
    ```

!!! note
    This rule is only run when `ktlint_experimental` is enabled and `ktlint_code_style` is set to `ktlint_official`, or when the rule is enabled explicitly.

Rule id: `standard:elvis-chain-wrapping`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:elvis-chain-wrapping")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_elvis-chain-wrapping = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_elvis-chain-wrapping = disabled
    ```

## Expression operand wrapping

Wraps each operand in a multiline expression to a separate line.

=== "[:material-heart:]() Ktlint"

    ```kotlin
    // Single line binary expression 
    val foo1a = bar || baz
    val foo1b = bar + baz

    // Multiline binary expression 
    val foo2a =
        bar1 ||
            bar2 ||
            baz1 ||
            (baz2 && baz3)
    val foo2b =
        bar1 -
            bar2 -
            baz1 -
            (baz2 * baz3)

    // Multiline binary expression with a multiline operand 
     val foo3 =
        multiLineOperand(
            "bar"
        ) ||
            baz

    // Multiline if-condition
    fun foo() {
        if (bar1 ||
            bar2 ||
            baz1 ||
            (baz2 && baz3)
        ) {
          // do something
        }
    }
    ```

=== "[:material-heart-off-outline:]() Disallowed"

    ```kotlin
    // Multiline binary expression 
    val foo2a =
        bar1 ||
            bar2 || baz1 || (baz2 && baz3)
    val foo2b =
        bar1 -
            bar2 - baz1 - (baz2 * baz3)
    // Reports violations below:
    //    line 4, col 17: Newline expected before operand in multiline expression [standard:expression-operand-wrapping]
    //    line 4, col 25: Newline expected before operand in multiline expression [standard:expression-operand-wrapping]
    //    line 7, col 16: Newline expected before operand in multiline expression [standard:expression-operand-wrapping]
    //    line 7, col 23: Newline expected before operand in multiline expression [standard:expression-operand-wrapping]
   
    // Multiline binary expression with a multiline operand 
     val foo3 =
      multiLineOperand(
          "bar"
      ) || baz
    // Reports violations below:
    //    line 5, col 8: Newline expected before operand in multiline expression [standard:expression-operand-wrapping]
   
    // Multiline if-condition
    fun foo() {
        if (bar1 || bar2 ||
          baz1 || (baz2 && baz3)
        ) {
          // do something
        }
    }
    // Reports violations below:
    //    line 3, col 17: Newline expected before operand in multiline expression [standard:expression-operand-wrapping]
    //    line 4, col 15: Newline expected before operand in multiline expression [standard:expression-operand-wrapping]
    ```

Rule id: `standard:expression-operand-wrapping`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:expression-operand-wrapping")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_expression-operand-wrapping = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_expression-operand-wrapping = disabled
    ```

## KDoc delimiter

A single-line KDoc comment starts with `/** ` and ends with ` */`. A multi-line KDoc comment starts with a line containing only `/**`, ends with a line containing only `*/`, and every other line starts with a leading asterisk indented one space more than the opening `/**`, followed by a single space and the content of that line, or by nothing in case the line is empty. The line directly after the opening delimiter, and the line directly before the closing delimiter, must not be empty. An empty (or blank) KDoc comment is not allowed.

Autocorrect is only applied to whitespace and delimiters, and only when doing so will not change the meaning, or the visual indentation, of the actual content of the KDoc comment. Most notably, a continuation line which is missing its leading asterisk is always reported without being autocorrected, as inserting the asterisk could change the intended visual indentation of that content.

=== "[:material-heart:]() Ktlint"

    ```kotlin
    /** A group of *members* */

    /**
     * A group of *members*.
     *
     * This class has no useful logic; it's just a documentation example.
     *
     * @param T the type of a member in this group.
     * @property name the name of this group.
     * @constructor Creates an empty group.
     */
    ```
=== "[:material-heart-off-outline:]() Disallowed"

    ```kotlin
    /***
     * A group of *members*.
     */
    // Reports violations below:
    //    line 1, col 4: Opening '/**' of a multi-line KDoc comment should not be followed by any other text on the same line [standard:kdoc-delimiter]

    /**A group of *members* */
    // Reports violations below:
    //    line 1, col 4: Expected a single space after '/**' in a single-line KDoc comment [standard:kdoc-delimiter]

    /** A group of *members*.
     * This class has no useful logic; it's just a documentation example.
     */
    // Reports violations below:
    //    line 1, col 4: Opening '/**' of a multi-line KDoc comment should not be followed by any other text on the same line [standard:kdoc-delimiter]

    /**
     * A group of *members*.
       This class has no useful logic; it's just a documentation example.
     */
    // Reports violations below:
    //    line 3, col 4: Each line of a multi-line KDoc comment should start with a leading asterisk [standard:kdoc-delimiter]

    /**
     * A group of *members*.
     * This class has no useful logic; it's just a documentation example.
    */
    // Reports violations below:
    //    line 4, col 1: Closing '*/' should align with the leading asterisks of the KDoc comment [standard:kdoc-delimiter]

    /**
     *
     * A group of *members*.
     */
    // Reports violations below:
    //    line 2, col 2: No empty line expected after opening delimiter [standard:kdoc-delimiter]

    /***/
    // Reports violations below:
    //    line 1, col 4: An empty KDoc comment is not allowed [standard:kdoc-delimiter]
    ```

!!! note
    This rule is only run when `ktlint_experimental` is enabled and `ktlint_code_style` is set to `ktlint_official`, or when the rule is enabled explicitly.

Rule id: `standard:kdoc-delimiter`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:kdoc-delimiter")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_kdoc-delimiter = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_kdoc-delimiter = disabled
    ```

## Lambda return

Do not use a labeled return for the last statement in a lambda if that label refers to the lambda itself.

=== "[:material-heart:]() Ktlint"

    ```kotlin
    val foo =
        "Foo"
            .let outer@{ foo ->
                if (foo != "Foo") {
                    return@outer "$foo is not expected input"
                }
                foo
                    .let { "$it was a" }
                    .let secondLet@{
                        if (foo != "Foo") {
                            return@secondLet "$foo is not expected input"
                        }
                        "$it success"
                    }.let { return@outer "$it (map after let)" }
                // This is unreachable code due to "return@outer" in let above.
                "$foo was a failure"
            }.let { "$it (let after also)" }
    ```

=== "[:material-heart-off-outline:]() Disallowed"

    ```kotlin
    val foo =
        "Foo"
            .let outer@{ foo ->
                if (foo != "Foo") {
                    return@outer "$foo is not expected input"
                }
                foo
                    .let { return@let "$it was a" }
                    .let secondLet@{
                        if (foo != "Foo") {
                            return@secondLet "$foo is not expected input"
                        }
                        return@secondLet "$it success"
                    }.let { return@outer "$it (map after let)" }
                // This is unreachable code due to "return@outer" in let above.
                return@outer "$foo was a failure"
            }.let { return@let "$it (let after also)" }
    // Reports violations below:
    //    line 8, col 24: Unnecessary return [standard:lambda-return]
    //    line 13, col 21: Unnecessary return [standard:lambda-return]
    //    line 16, col 13: Unnecessary return [standard:lambda-return]
    //    line 17, col 17: Unnecessary return [standard:lambda-return]
    ```

Rule id: `standard:lambda-return`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:lambda-return")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_lambda-return = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_lambda-return = disabled
    ```

## No blank line at start of file

Don't allow whitespace at the start of the file.

=== "[:material-heart:]() Ktlint"

    ```kotlin 
    package foo
    ```

=== "[:material-heart-off-outline:]() Disallowed"
    <!-- ktlint-doc: do-not-split-in-sub-examples-on-blank-line -->

    <div height="0">x</div>
    ```kotlin

    package foo
    // Reports violations below:
    //    line 1, col 1: Unexpected whitespace at start of file [standard:no-blank-line-at-start-of-file]
    ```

Rule id: `standard:no-blank-line-at-start-of-file`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("ktlint:standard:no-blank-line-at-start-of-file")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_no-blank-line-at-start-of-file = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    ktlint_standard_no-blank-line-at-start-of-file = disabled
    ```
