# Build & test documentation on local machine

## Unit tests rule pages

The [standard](docs/rules/standard.md) and [experimental](docs/rules/experimental.md) rule pages contain lots of examples of code that is formatted or linted. Those examples (for the SNAPSHOT documentation only) are verified by the [DocumentationExamplesTest](../../ktlint-ruleset-standard/src/test/kotlin/io/github/ktlint/core/ruleset/standard/DocumentationExamplesTest.kt) which is run during normal unit testing. Or you can just run `./gradlew :ktlint-ruleset-standard:verifyDocumentationExamples`.

The documentation test uses the [DocumentationExampleExtractor](../../ktlint-ruleset-standard/src/test/kotlin/io/github/ktlint/core/ruleset/standard/DocumentationExampleExtractor.kt) to parse the Markdown pages of the rules and transforms the code examples dynamically to unit tests.

### How do I write rule documentation that can be validated automatically?

An easy way to get started, is to copy the documentation of another existing rule. Or just read along...

#### Rule section

Each rule has its own section. The general layout of a rule section is:
```markdown
## Rule title

Description

=== "[:material-heart:](#) Ktlint"

    ```kotlin
    Well formatted code (does not emit lint violations)
    ```

=== "[:material-heart-off-outline:](#) Disallowed"

    ```kotlin
    Code that does emit lint violations
    ```

| Configuration setting                                                     |    ktlint_official    |    intellij_idea    |    android_studio    |
|:--------------------------------------------------------------------------|:---------------------:|:-------------------:|:--------------------:|
| `configuration_setting_name`<br/><i>Configuration setting description</i> | value_ktlint_official | value_intellij_idea | value_android_studio |

Rule id: `rule_id`

Suppress or disable rule (1)
{ .annotate }

1. Suppress rule in code with annotation below:
    ```kotlin
    @Suppress("rule_id")
    ```
   Enable rule via `.editorconfig`
    ```editorconfig
    editor_config_rule_id = enabled
    ```
   Disable rule via `.editorconfig`
    ```editorconfig
    editor_config_rule_id = disabled
    ```
```
The number of tabs (and their titles) can vary.

Examples are only assigned to a rule when found between the section title and the line containing the rule id, a line in the exact format below:
```markdown
Rule id: `standard:function-type-modifier-spacing`
```

#### Code blocks

The code examples can be found in tabs. A tab is noted in Markdown as `=== "<tab name>"`, followed by an indented code block:
````markdown
=== "[:material-heart:](#) Ktlint"

    ```kotlin
    val foo = "foo"
    ```
````

Requirements for the code block:
* The fence must be indented with exactly 4 spaces and be opened with <code>```kotlin</code> (lowercase).
* Only the first code block below a tab is validated. Any other code block between the end of that block and the next tab is ignored.

The following tab names are supported:
* [Ktlint](TabAllowedGeneric.png) when applicable to all code styles. Or in Markdown noted as:
  ```markdown
  === "[:material-heart:](#) Ktlint"
  ```
* [Disallowed](TabDisallowedGeneric.png) when applicable to all code styles. Or in Markdown noted as:
  ```markdown
  === "[:material-heart-off-outline:](#) Disallowed"
  ```
* [Ktlint (ktlint_official)](TabAllowedKtlintOfficialOnly.png) when applicable to `ktlint_official` code style only. Or in Markdown noted as:
  ```markdown
  === "[:material-heart:](#) Ktlint (ktlint_official)"
  ```
* [Disallowed (android_studio, intellij_idea)](TabDisallowedAndroidStudioAndIntellijIdea.png) when applicable to code styles `android_studio` and `intellij_idea`. Or in Markdown noted as:
  ```markdown
  === "[:material-heart-off-outline:](#) Disallowed (android_studio, intellij_idea)"
  ```

The code styles between parentheses must be listed explicitly, separated by commas. Valid values are `ktlint_official`, `intellij_idea` and `android_studio`. When no code styles are specified, the tab applies to all code styles.

When a tab starts with the `:material-heart-off-outline:` icon, it means that the code in this tab should contain lint violations that have to be checked for the code styles to which the tab applies. Otherwise, the code should be formatted well, and not result in any lint violation.

Prefer to use [Ktlint](TabAllowedGeneric.png) and [Disallowed](TabDisallowedGeneric.png) when possible.

#### Blank lines as separator

Blank lines in the code block are interpreted as a separator when they are at the top level (e.g. not inside a block).

For example:
```kotlin
fun foo1(): String {
    println("one")
  
    println("two")
}

fun foo2(): String {
  println("foo2")
}
```

will be split into two separate examples:
```kotlin
fun foo1(): String {
    println("one")
  
    println("two")
}
```
and
```kotlin
fun foo2(): String {
  println("foo2")
}
```

Note: the top level is detected by counting opening and closing brackets (`{`, `(` and `[`). Lines starting with `//` are not counted, but brackets inside string literals or at the end of a line comment are. Such brackets can result in wrongly detected sub examples. Use the marker below in such a case.

In rare cases where the blank line should not be used as a separator, you can add a special marker between the tab name and the example block like shown below:
````markdown
=== "[:material-heart:](#) Ktlint"
    <!-- ktlint-doc: do-not-split-in-sub-examples-on-blank-line -->

    ```kotlin
    /*
     * Copyright comment
     */

    @file:Foo
    ```
````

#### Violations in 'Disallowed' tabs

The example blocks in the 'Disallowed' tabs must contain the exact violations thrown by Ktlint `lint`. Note that as a result of splitting the code block into sub examples that the violations have to be reported directly below each sub example.

```kotlin
val foo: suspend() -> Unit = {}
// Reports violations below:
//    line 1, col 17: Expected a single space between the modifier list and the function type [standard:function-type-modifier-spacing]

suspend fun bar(baz: suspend   () -> Unit) = baz()
// Reports violations below:
//    line 1, col 32: Expected a single space between the modifier list and the function type [standard:function-type-modifier-spacing]
```

* Each violation is formatted as `line <line>, col <col>: <message> [<rule id>]`. The line number is relative to the first line of the sub example, not to the code block or the Markdown file. The comment block with the violations is not part of the code.
* A 'Disallowed' sub example without violations block fails when ktlint reports violations for it.
* A violations block in a tab that is not a 'Disallowed' tab (well formatted code) fails the test.

Note: at the bottom on each failed unit test you will find the exact information that you need to copy into the Markdown file (see [example](DocumentationExamplesTestDisallowedBlockMissingViolations.png)) 

#### Additional `.editorconfig` settings

Each sub example can be configured with additional `.editorconfig` settings. Sub examples do *not* share any `.editorconfig` settings set in other sub examples.

For `max_line_length` use the special format below, which also makes it clear for the reader of the rendered page where the last allowed character is:
```kotlin
// Assume that the last allowed character is
// at the X character on the right           X
```

All other `.editorconfig` settings that start with `ktlint_` or `ij_` can be set as follows:
```kotlin
// Additional '.editorconfig' settings:
//     ij_kotlin_line_break_after_multiline_when_entry = true
```
Settings with another prefix (e.g. `indent_size`) are not recognized and silently ignored.

## Mkdocs

The documentation of ktlint is served with [mkdocs-material](https://squidfunk.github.io/mkdocs-material/creating-your-site/#advanced-configuration). For full documentation visit [mkdocs.org](https://www.mkdocs.org). 

To build and test documentation on your local development machine, follow steps below:

### Setup
1. In IntelliJ IDEA
    * Open `Preferences`
    * Search for `JSON Schema mappings`
    * Add new schema for url `https://squidfunk.github.io/mkdocs-material/schema.json` and add file `mkdocs.yml` for this url.
2. Pull docker image
   ```shell
   $ docker pull squidfunk/mkdocs-material
   ```

### Build server
The following steps build and host the documentation locally, updating automatically whenever a local file is changed.

1. Start mkdocs server from root of project (e.g. from same directory where file mkdocs.yml is located)
   ```shell
   docker run --rm -it -p 8000:8000 -v ${PWD}:/docs squidfunk/mkdocs-material
   ```
2. Visit page `http://0.0.0.0:8000/` in your browser.
3. Edit the documentation and explicitly save the file. The mkdocs server refreshes its cache and the current page in the browser is automatically refreshed.

### Build once
If you do not want to run a local server, or if you want to inspect the built files, you can run the following command from the project's main directory to build the documentation in the `site/` directory.

```shell
docker run --rm -it -p 8000:8000 -v ${PWD}:/docs squidfunk/mkdocs-material build
```
