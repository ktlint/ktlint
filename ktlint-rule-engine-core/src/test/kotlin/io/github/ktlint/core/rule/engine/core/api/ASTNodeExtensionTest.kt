package io.github.ktlint.core.rule.engine.core.api

import com.intellij.lang.ASTNode
import com.intellij.lang.FileASTNode
import com.intellij.psi.tree.TokenSet
import io.github.ktlint.core.rule.engine.api.Code
import io.github.ktlint.core.rule.engine.api.KtLintRuleEngine
import io.github.ktlint.core.rule.engine.core.api.ElementType.ANNOTATION_ENTRY
import io.github.ktlint.core.rule.engine.core.api.ElementType.BINARY_EXPRESSION
import io.github.ktlint.core.rule.engine.core.api.ElementType.BLOCK
import io.github.ktlint.core.rule.engine.core.api.ElementType.CLASS
import io.github.ktlint.core.rule.engine.core.api.ElementType.CLASS_BODY
import io.github.ktlint.core.rule.engine.core.api.ElementType.CLASS_KEYWORD
import io.github.ktlint.core.rule.engine.core.api.ElementType.COLON
import io.github.ktlint.core.rule.engine.core.api.ElementType.DOT_QUALIFIED_EXPRESSION
import io.github.ktlint.core.rule.engine.core.api.ElementType.ELSE
import io.github.ktlint.core.rule.engine.core.api.ElementType.ENUM_ENTRY
import io.github.ktlint.core.rule.engine.core.api.ElementType.EOL_COMMENT
import io.github.ktlint.core.rule.engine.core.api.ElementType.FILE
import io.github.ktlint.core.rule.engine.core.api.ElementType.FUN
import io.github.ktlint.core.rule.engine.core.api.ElementType.FUN_KEYWORD
import io.github.ktlint.core.rule.engine.core.api.ElementType.IDENTIFIER
import io.github.ktlint.core.rule.engine.core.api.ElementType.LAMBDA_EXPRESSION
import io.github.ktlint.core.rule.engine.core.api.ElementType.LBRACE
import io.github.ktlint.core.rule.engine.core.api.ElementType.LPAR
import io.github.ktlint.core.rule.engine.core.api.ElementType.MODIFIER_LIST
import io.github.ktlint.core.rule.engine.core.api.ElementType.PRIVATE_KEYWORD
import io.github.ktlint.core.rule.engine.core.api.ElementType.PROPERTY
import io.github.ktlint.core.rule.engine.core.api.ElementType.RPAR
import io.github.ktlint.core.rule.engine.core.api.ElementType.SAFE_ACCESS_EXPRESSION
import io.github.ktlint.core.rule.engine.core.api.ElementType.THEN
import io.github.ktlint.core.rule.engine.core.api.ElementType.THROW
import io.github.ktlint.core.rule.engine.core.api.ElementType.TYPE_REFERENCE
import io.github.ktlint.core.rule.engine.core.api.ElementType.VALUE_PARAMETER
import io.github.ktlint.core.rule.engine.core.api.ElementType.VALUE_PARAMETER_LIST
import io.github.ktlint.core.rule.engine.core.api.ElementType.WHITE_SPACE
import io.github.ktlint.core.test.SPACE
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatNoException
import org.assertj.core.api.Assertions.entry
import org.jetbrains.kotlin.psi.KtAnnotated
import org.jetbrains.kotlin.psi.KtBlockExpression
import org.jetbrains.kotlin.psi.KtLambdaExpression
import org.jetbrains.kotlin.psi.psiUtil.leaves
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import kotlin.reflect.KFunction1

class ASTNodeExtensionTest {
    @Test
    fun `Given an enum class body then get all leaves in the open range of the class body`() {
        val code =
            """
            enum class Shape {
                FOO, FOOBAR, BAR
            }
            """.trimIndent()
        val enumClassBody = code.transformAst(::toEnumClassBodySequence)

        val actual =
            leavesInOpenRange(enumClassBody.first(), enumClassBody.last())
                .map { it.text }
                .toList()

        assertThat(actual).containsExactly(
            // LBRACE is omitted from class body as it is an open range
            "\n    ",
            "FOO",
            ",",
            " ",
            "FOOBAR",
            ",",
            " ",
            "BAR",
            "\n",
            // RBRACE is omitted from class body as it is an open range
        )
    }

    @Test
    fun `Given an enum class body then get all leaves in the closed range of the class body`() {
        val code =
            """
            enum class Shape {
                FOO, FOOBAR, BAR
            }
            """.trimIndent()
        val enumClassBody = code.transformAst(::toEnumClassBodySequence)

        val actual =
            leavesInClosedRange(enumClassBody.first(), enumClassBody.last())
                .map { it.text }
                .toList()

        assertThat(actual).containsExactly("{", "\n    ", "FOO", ",", " ", "FOOBAR", ",", " ", "BAR", "\n", "}")
    }

    @Nested
    inner class NoNewLineInOpenRange {
        @Test
        fun `Given an enum class with no whitespace leaf containing a newline between the first and last enum entry`() {
            val code =
                """
                enum class Shape {
                    FOO, FOOBAR, BAR
                }
                """.trimIndent()
            val enumEntries =
                code
                    .transformAst(::toEnumClassBodySequence)
                    .filter { it.elementType == ENUM_ENTRY }

            val actual = noNewLineInOpenRange(enumEntries.first(), enumEntries.last())

            assertThat(actual).isTrue
        }

        @Test
        fun `Given a range of nodes not starting or ending with a whitespace leaf containing a newline but containing another whitespace leaf containing a newline`() {
            val code =
                """
                enum class Shape {
                    FOO,
                    FOOBAR,
                    BAR
                }
                """.trimIndent()
            val enumClassBody = code.transformAst(::toEnumClassBodySequence)

            val actual = noNewLineInClosedRange(enumClassBody.first(), enumClassBody.last())

            assertThat(actual).isFalse
        }

        @Test
        fun `Given a range of nodes not containing a newline inside a block comment in between`() {
            val code =
                """
                enum class Shape { FOO, /*
                newline in a block comment is ignored as it is not part of a whitespace leaf
                */ FOOBAR, BAR }
                """.trimIndent()
            val enumClassBody = code.transformAst(::toEnumClassBodySequence)

            val actual = noNewLineInClosedRange(enumClassBody.first(), enumClassBody.last())

            assertThat(actual).isFalse
        }
    }

    @Nested
    inner class HasNewLineInClosedRange {
        @Test
        fun `Given an enum class with no whitespace leaf containing a newline between the first and last enum entry`() {
            val code =
                """
                enum class Shape { FOO, FOOBAR, BAR }
                """.trimIndent()
            val enumEntries = code.transformAst(::toEnumClassBodySequence)

            val actual = hasNewLineInClosedRange(enumEntries.first(), enumEntries.last())

            assertThat(actual).isFalse
        }

        @Test
        fun `Given a range of nodes starting with a whitespace leaf containing a newline but other whitespace leaves not containing a newline`() {
            val code =
                """
                enum class Shape
                    { FOO, FOOBAR, BAR } // Malformed on purpose for test
                """.trimIndent()
            val enumClass = code.transformAst(::toEnumClassSequence)

            val actual =
                hasNewLineInClosedRange(enumClass.first { it.isWhiteSpaceWithNewline }, enumClass.last())

            assertThat(actual).isTrue
        }

        @Test
        fun `Given a range of nodes not starting or ending with a whitespace leaf containing a newline but containing another whitespace leaf containing a newline`() {
            val code =
                """
                enum class Shape {
                    FOO,
                    FOOBAR,
                    BAR
                }
                """.trimIndent()
            val enumClassBody = code.transformAst(::toEnumClassBodySequence)

            val actual = hasNewLineInClosedRange(enumClassBody.first(), enumClassBody.last())

            assertThat(actual).isTrue
        }

        @Test
        fun `Given a range of nodes ending with a whitespace leaf containing a newline but other whitespace leaves not containing a newline`() {
            val code =
                """
                enum class Shape { FOO, FOOBAR, BAR
                } // Malformed on purpose for test
                """.trimIndent()
            val enumBodyClass = code.transformAst(::toEnumClassBodySequence)

            val actual =
                hasNewLineInClosedRange(enumBodyClass.first(), enumBodyClass.last { it.isWhiteSpaceWithNewline })

            assertThat(actual).isTrue
        }

        @Test
        fun `Given a range of nodes containing a newline inside a block comment in between`() {
            val code =
                """
                enum class Shape { FOO, /*
                newline in a block comment is ignored as it is not part of a whitespace leaf
                */ FOOBAR, BAR }
                """.trimIndent()
            val enumClassBody = code.transformAst(::toEnumClassBodySequence)

            val actual = hasNewLineInClosedRange(enumClassBody.first(), enumClassBody.last())

            assertThat(actual).isTrue
        }
    }

    @Nested
    inner class NoNewLineInClosedRange {
        @Test
        fun `Given an enum class with no whitespace leaf containing a newline between the first and last enum entry`() {
            val code =
                """
                enum class Shape {
                    FOO, FOOBAR, BAR
                }
                """.trimIndent()
            val enumEntries =
                code
                    .transformAst(::toEnumClassBodySequence)
                    .filter { it.elementType == ENUM_ENTRY }

            val actual = noNewLineInClosedRange(enumEntries.first(), enumEntries.last())

            assertThat(actual).isTrue
        }

        @Test
        fun `Given a range of nodes starting with a whitespace leaf containing a newline but other whitespace leaves not containing a newline`() {
            val code =
                """
                enum class Shape {
                    FOO, FOOBAR, BAR } // Malformed on purpose for test
                """.trimIndent()
            val enumClassBody = code.transformAst(::toEnumClassBodySequence)

            val actual = noNewLineInClosedRange(enumClassBody.first(), enumClassBody.last())

            assertThat(actual).isFalse
        }

        @Test
        fun `Given a range of nodes not starting or ending with a whitespace leaf containing a newline but containing another whitespace leaf containing a newline`() {
            val code =
                """
                enum class Shape {
                    FOO,
                    FOOBAR,
                    BAR
                }
                """.trimIndent()
            val enumClassBody = code.transformAst(::toEnumClassBodySequence)

            val actual = noNewLineInClosedRange(enumClassBody.first(), enumClassBody.last())

            assertThat(actual).isFalse
        }

        @Test
        fun `Given a range of nodes ending with a whitespace leaf containing a newline but other whitespace leaves not containing a newline`() {
            val code =
                """
                enum class Shape { FOO, FOOBAR, BAR
                } // Malformed on purpose for test
                """.trimIndent()
            val enumClassBody = code.transformAst(::toEnumClassBodySequence)

            val actual = noNewLineInClosedRange(enumClassBody.first(), enumClassBody.last())

            assertThat(actual).isFalse
        }

        @Test
        fun `Given a range of nodes not containing a newline inside a block comment in between`() {
            val code =
                """
                enum class Shape { FOO, /*
                newline in a block comment is ignored as it is not part of a whitespace leaf
                */ FOOBAR, BAR }
                """.trimIndent()
            val enumClassBody = code.transformAst(::toEnumClassBodySequence)

            val actual = noNewLineInClosedRange(enumClassBody.first(), enumClassBody.last())

            assertThat(actual).isFalse
        }
    }

    @Nested
    inner class UpsertWhitespaceBeforeMe {
        @Test
        fun `Given an upsert of a whitespace based before another whitespace node then replace the existing whitespace element`() {
            val code =
                """
                fun foo( ) = 42
                """.trimIndent()
            val formattedCode =
                """
                fun foo(
                ) = 42
                """.trimIndent()

            val actual =
                code
                    .transformAst {
                        findChildByType(FUN)
                            ?.findChildByType(VALUE_PARAMETER_LIST)
                            ?.findChildByType(WHITE_SPACE)
                            ?.upsertWhitespaceBeforeMe("\n")
                    }.text

            assertThat(actual).isEqualTo(formattedCode)
        }

        @Test
        fun `Given an upsert of a whitespace before a non-whitespace node (RPAR) which is preceded by a whitespace leaf element (LPAR) then then replace the whitespace element`() {
            val code =
                """
                fun foo( ) = 42
                """.trimIndent()
            val formattedCode =
                """
                fun foo(

                ) = 42
                """.trimIndent()

            val actual =
                code
                    .transformAst {
                        nextLeaf { it.elementType == RPAR }
                            ?.upsertWhitespaceBeforeMe("\n\n")
                    }.text

            assertThat(actual).isEqualTo(formattedCode)
        }

        @Test
        fun `Given an upsert of a whitespace before a non-whitespace node (RPAR) which is preceded by another non-whitespace leaf element (LPAR) then create a new whitespace element`() {
            val code =
                """
                fun foo() = 42
                """.trimIndent()
            val formattedCode =
                """
                fun foo(

                ) = 42
                """.trimIndent()

            val actual =
                code
                    .transformAst {
                        nextLeaf { it.elementType == RPAR }
                            ?.upsertWhitespaceBeforeMe("\n\n")
                    }.text

            assertThat(actual).isEqualTo(formattedCode)
        }

        @Test
        fun `Given an upsert of a whitespace before a composite node (ANNOTATION_ENTRY) which is the first child of another composite element then create a new whitespace before (VALUE_PARAMETER)`() {
            val code =
                """
                fun foo(@Bar string: String) = 42
                """.trimIndent()
            val formattedCode =
                """
                fun foo(
                    @Bar string: String) = 42
                """.trimIndent()

            val actual =
                code
                    .transformAst {
                        findChildByType(FUN)
                            ?.findChildByType(VALUE_PARAMETER_LIST)
                            ?.findChildByType(VALUE_PARAMETER)
                            ?.findChildByType(MODIFIER_LIST)
                            ?.findChildByType(ANNOTATION_ENTRY)
                            ?.upsertWhitespaceBeforeMe("\n    ")
                    }.text

            assertThat(actual).isEqualTo(formattedCode)
        }

        @Test
        fun `Given an upsert of a whitespace before a composite node (VALUE_PARAMETER) which is preceded by a non-whitespace leaf element (LPAR) then create a new whitespace element before the node (VALUE_PARAMETER)`() {
            val code =
                """
                fun foo(string: String) = 42
                """.trimIndent()
            val formattedCode =
                """
                fun foo(
                    string: String) = 42
                """.trimIndent()

            val actual =
                code
                    .transformAst {
                        findChildByType(FUN)
                            ?.findChildByType(VALUE_PARAMETER_LIST)
                            ?.findChildByType(VALUE_PARAMETER)
                            ?.upsertWhitespaceBeforeMe("\n    ")
                    }.text

            assertThat(actual).isEqualTo(formattedCode)
        }

        @Test
        fun `Given an upsert of a whitespace before a composite node (ANNOTATION_ENTRY) which is preceded by another composite node (ANNOTATION_ENTRY) then create a new whitespace between the ANNOTATION_ENTRIES`() {
            val code =
                """
                fun foo(@Bar@Foo string: String) = 42
                """.trimIndent()
            val formattedCode =
                """
                fun foo(@Bar @Foo string: String) = 42
                """.trimIndent()

            val actual =
                code
                    .transformAst {
                        findChildByType(FUN)
                            ?.findChildByType(VALUE_PARAMETER_LIST)
                            ?.findChildByType(VALUE_PARAMETER)
                            ?.findChildByType(MODIFIER_LIST)
                            ?.findChildByType(ANNOTATION_ENTRY)
                            ?.nextSibling
                            ?.upsertWhitespaceBeforeMe(" ")
                    }.text

            assertThat(actual).isEqualTo(formattedCode)
        }

        @Test
        fun `Issue 2688 - Given a class without a space between the identifier and the left curly brace then insert the whitespace at the correct position in the AST`() {
            val code =
                """
                class Foo{
                    // some comment
                }
                """.trimIndent()

            val actual =
                code
                    .transformAst {
                        findChildByType(CLASS)
                            ?.findChildByType(CLASS_BODY)
                            ?.findChildByType(LBRACE)
                            ?.upsertWhitespaceBeforeMe(" ")
                    }.findChildByType(CLASS)
                    ?.findChildByType(CLASS_BODY)
                    ?.prevSibling
                    ?.let { it.isWhiteSpace && it.text == " " }
                    ?: false

            assertThat(actual).isTrue()
        }
    }

    @Nested
    inner class UpsertWhitespaceAfterMe {
        @Test
        fun `Given an upsert of a whitespace based after another whitespace node then replace the existing whitespace element`() {
            val code =
                """
                fun foo( ) = 42
                """.trimIndent()
            val formattedCode =
                """
                fun foo(
                ) = 42
                """.trimIndent()

            val actual =
                code
                    .transformAst {
                        findChildByType(FUN)
                            ?.findChildByType(VALUE_PARAMETER_LIST)
                            ?.findChildByType(WHITE_SPACE)
                            ?.upsertWhitespaceAfterMe("\n")
                    }.text

            assertThat(actual).isEqualTo(formattedCode)
        }

        @Test
        fun `Given an upsert of a whitespace after a non-whitespace node (LPAR) which is followed by a whitespace leaf element (RPAR) then then replace the whitespace element`() {
            val code =
                """
                fun foo( ) = 42
                """.trimIndent()
            val formattedCode =
                """
                fun foo(

                ) = 42
                """.trimIndent()

            val actual =
                code
                    .transformAst {
                        nextLeaf { it.elementType == LPAR }
                            ?.upsertWhitespaceAfterMe("\n\n")
                    }.text

            assertThat(actual).isEqualTo(formattedCode)
        }

        @Test
        fun `Given an upsert of a whitespace after a non-whitespace node (LPAR) which is followed by another non-whitespace leaf element (RPAR) then create a new whitespace element`() {
            val code =
                """
                fun foo() = 42
                """.trimIndent()
            val formattedCode =
                """
                fun foo(

                ) = 42
                """.trimIndent()

            val actual =
                code
                    .transformAst {
                        nextLeaf { it.elementType == LPAR }
                            ?.upsertWhitespaceAfterMe("\n\n")
                    }.text

            assertThat(actual).isEqualTo(formattedCode)
        }

        @Test
        fun `Given an upsert of a whitespace after a composite node (ANNOTATION_ENTRY) which is the last child of another composite element then create a new whitespace after (VALUE_PARAMETER)`() {
            val code =
                """
                fun foo(@Bar string: String) = 42
                """.trimIndent()
            val formattedCode =
                """
                fun foo(@Bar string: String
                ) = 42
                """.trimIndent()

            val actual =
                code
                    .transformAst {
                        findChildByType(FUN)
                            ?.findChildByType(VALUE_PARAMETER_LIST)
                            ?.findChildByType(VALUE_PARAMETER)
                            ?.findChildByType(TYPE_REFERENCE)
                            ?.upsertWhitespaceAfterMe("\n")
                    }.text

            assertThat(actual).isEqualTo(formattedCode)
        }

        @Test
        fun `Given an upsert of a whitespace after a composite node (VALUE_PARAMETER) which is followed by a non-whitespace leaf element (RPAR) then create a new whitespace element after the node (VALUE_PARAMETER)`() {
            val code =
                """
                fun foo(string: String) = 42
                """.trimIndent()
            val formattedCode =
                """
                fun foo(string: String
                ) = 42
                """.trimIndent()

            val actual =
                code
                    .transformAst {
                        findChildByType(FUN)
                            ?.findChildByType(VALUE_PARAMETER_LIST)
                            ?.findChildByType(VALUE_PARAMETER)
                            ?.upsertWhitespaceAfterMe("\n")
                    }.text

            assertThat(actual).isEqualTo(formattedCode)
        }

        @Test
        fun `Given an upsert of a whitespace after a composite node (ANNOTATION_ENTRY) which is followed by another composite node (ANNOTATION_ENTRY) then create a new whitespace between the ANNOTATION_ENTRIES`() {
            val code =
                """
                fun foo(@Bar@Foo string: String) = 42
                """.trimIndent()
            val formattedCode =
                """
                fun foo(@Bar @Foo string: String) = 42
                """.trimIndent()

            val actual =
                code
                    .transformAst {
                        findChildByType(FUN)
                            ?.findChildByType(VALUE_PARAMETER_LIST)
                            ?.findChildByType(VALUE_PARAMETER)
                            ?.findChildByType(MODIFIER_LIST)
                            ?.findChildByType(ANNOTATION_ENTRY)
                            ?.upsertWhitespaceAfterMe(" ")
                    }.text

            assertThat(actual).isEqualTo(formattedCode)
        }

        @Test
        fun `Issue 2688 - Given a class without a space between the identifier and the left curly brace then insert the whitespace at the correct position in the AST`() {
            val code =
                """
                fun foo(){
                    // some comment
                }
                """.trimIndent()

            val actual =
                code
                    .transformAst {
                        findChildByType(FUN)
                            ?.findChildByType(VALUE_PARAMETER_LIST)
                            ?.findChildByType(RPAR)
                            ?.upsertWhitespaceAfterMe(" ")
                    }.findChildByType(FUN)
                    ?.findChildByType(VALUE_PARAMETER_LIST)
                    ?.nextSibling
                    ?.let { it.isWhiteSpace && it.text == " " }
                    ?: false

            assertThat(actual).isTrue()
        }
    }

    @Test
    fun `Given some identifiers at different indentation levels`() {
        val code =
            """
            class Foo1 {
                val foo2 = "foo2"

                fun foo3() {
                    val foo4 = "foo4"
                }
            }
            """.trimIndent()

        val actual =
            transformCodeToAST(code)
                .firstChildLeafOrSelf
                .leaves()
                .filter { it.elementType == IDENTIFIER }
                .associate { it.text to it.indent }

        assertThat(actual).contains(entry("Foo1", "\n"), entry("foo2", "\n    "), entry("foo3", "\n    "), entry("foo4", "\n        "))
    }

    @Test
    @Suppress("DEPRECATION")
    fun `Given some line containing identifiers at different indentation levels then check that all leaves on those line are found`() {
        val code =
            """
            class Foo1 {
                val foo2 = "foo2"

                fun foo3() {
                    val foo4 = "foo4"
                }
            }
            """.trimIndent()

        val actual =
            transformCodeToAST(code)
                .firstChildLeafOrSelf
                .leaves()
                .filter { it.elementType == IDENTIFIER }
                .map { identifier ->
                    identifier
                        .leavesOnLine
                        .joinToString(separator = "") { it.text }
                }.toList()

        assertThat(actual).contains(
            """
            |class Foo1 {
            """.trimMargin(),
            """
            |
            |    val foo2 = "foo2"
            """.trimMargin(),
            """
            |
            |
            |    fun foo3() {
            """.trimMargin(),
            """
            |
            |        val foo4 = "foo4"
            """.trimMargin(),
        )
    }

    @Nested
    inner class LineLengthWithoutNewlinePrefix {
        @Test
        @Suppress("DEPRECATION")
        fun `Given some lines containing identifiers at different indentation levels then get line length exclusive the leading newline characters`() {
            val code =
                """
                class Foo1 {
                    val foo2 = "foo2"

                    fun foo3() {
                        val foo4 = "foo4"
                    }
                }
                """.trimIndent()

            val actual =
                transformCodeToAST(code)
                    .firstChildLeafOrSelf
                    .leaves()
                    .filter { it.elementType == IDENTIFIER }
                    .map { identifier -> identifier.leavesOnLine.lineLength }
                    .toList()

            assertThat(actual).contains(
                "class Foo1 {".length,
                "    val foo2 = \"foo2\"".length,
                "    fun foo3() {".length,
                "        val foo4 = \"foo4\"".length,
            )
        }

        @Test
        @Suppress("DEPRECATION")
        fun `Given some lines containing identifiers and EOL comment then get line length exclusive the leading newline characters and exclusive EOL comment`() {
            val code =
                """
                class Foo1 {
                    val foo2 = "foo2" // some comment

                    fun foo3() {
                        val foo4 = "foo4" // some comment
                    }
                }
                """.trimIndent()

            val actual =
                transformCodeToAST(code)
                    .firstChildLeafOrSelf
                    .leaves()
                    .filter { it.elementType == IDENTIFIER }
                    .map { identifier -> identifier.leavesOnLine.lineLength }
                    .toList()

            assertThat(actual).contains(
                "class Foo1 {".length,
                "    val foo2 = \"foo2\" // some comment".length,
                "    fun foo3() {".length,
                "        val foo4 = \"foo4\" // some comment".length,
            )
        }

        @Test
        @Suppress("DEPRECATION")
        fun `Given some lines containing identifiers at different indentation levels then get line length exclusive the leading newline characters until and including the identifier`() {
            val code =
                """
                class Foo1 {
                    val foo2 = "foo2"

                    fun foo3() {
                        val foo4 = "foo4"
                    }
                }
                """.trimIndent()

            val actual =
                transformCodeToAST(code)
                    .firstChildLeafOrSelf
                    .leaves()
                    .filter { it.elementType == IDENTIFIER }
                    .map { identifier ->
                        identifier
                            .leavesOnLine
                            .takeWhile { it.prevLeaf != identifier }
                            .lineLength
                    }.toList()

            assertThat(actual).contains("class Foo1".length, "    val foo2".length, "    fun foo3".length, "        val foo4".length)
        }

        @Test
        @Suppress("DEPRECATION")
        fun `xxGiven some lines containing identifiers at different indentation levels then get line length exclusive the leading newline characters until and including the identifier`() {
            val code =
                """
                val foo1 = "foo1"$SPACE
                val foo2 = "foo2"
                """.trimIndent()

            assertThatNoException()
                .isThrownBy {
                    transformCodeToAST(code)
                        .firstChildLeafOrSelf
                        .leaves()
                        .filter { it.elementType == IDENTIFIER }
                        .map { identifier ->
                            identifier
                                .leavesOnLine
                                .takeWhile { it.prevLeaf != identifier }
                                .lineLength
                        }.toList()
                }
        }
    }

    @Nested
    inner class LineLength {
        @Test
        fun `Given some lines containing identifiers at different indentation levels then get line length exclusive the leading newline characters`() {
            val code =
                """
                class Foo1 {
                    val foo2 = "foo2"

                    fun foo3() {
                        val foo4 = "foo4"
                    }
                }
                """.trimIndent()

            val actual =
                transformCodeToAST(code)
                    .firstChildLeafOrSelf
                    .leaves()
                    .filter { it.elementType == IDENTIFIER }
                    .map { identifier -> identifier.leavesOnLine.lineLength }
                    .toList()

            assertThat(actual).contains(
                "class Foo1 {".length,
                "    val foo2 = \"foo2\"".length,
                "    fun foo3() {".length,
                "        val foo4 = \"foo4\"".length,
            )
        }

        @Test
        fun `Given some lines containing identifiers and EOL comment then get line length exclusive the leading newline characters`() {
            val code =
                """
                class Foo1 {
                    val foo2 = "foo2" // some comment

                    fun foo3() {
                        val foo4 = "foo4" // some comment
                    }
                }
                """.trimIndent()

            val actual =
                transformCodeToAST(code)
                    .firstChildLeafOrSelf
                    .leaves()
                    .filter { it.elementType == IDENTIFIER }
                    .map { identifier -> identifier.leavesOnLine.lineLength }
                    .toList()

            assertThat(actual).contains(
                "class Foo1 {".length,
                "    val foo2 = \"foo2\" // some comment".length,
                "    fun foo3() {".length,
                "        val foo4 = \"foo4\" // some comment".length,
            )
        }

        @Test
        fun `Given some lines containing identifiers and EOL comment then get line length exclusive the leading newline characters and exclusive EOL comment`() {
            val code =
                """
                class Foo1 {
                    val foo2 = "foo2" // some comment

                    fun foo3() {
                        val foo4 = "foo4" // some comment
                    }
                }
                """.trimIndent()

            val actual =
                transformCodeToAST(code)
                    .firstChildLeafOrSelf
                    .leaves()
                    .filter { it.elementType == IDENTIFIER }
                    .map { identifier -> identifier.leavesOnLine.dropTrailingEolComment().lineLength }
                    .toList()

            assertThat(actual).contains(
                "class Foo1 {".length,
                "    val foo2 = \"foo2\"".length,
                "    fun foo3() {".length,
                "        val foo4 = \"foo4\"".length,
            )
        }

        @Test
        fun `Given a line only containing an EOL-comment`() {
            val code =
                """
                fun bar() {
                    // no-op
                }
                """.trimIndent()
            val actual =
                transformCodeToAST(code)
                    .firstChildLeafOrSelf
                    .leavesForwardsIncludingSelf
                    .first { it.elementType == EOL_COMMENT }
                    .leavesOnLine
                    .dropTrailingEolComment()
                    .lineLength

            assertThat(actual).isEqualTo(4)
        }
    }

    @ParameterizedTest(name = "Text between FUN_KEYWORD and IDENTIFIER: {0}")
    @ValueSource(
        strings = [
            " ",
            "\n",
            "/* some comment*/",
            "// some EOL comment\n",
        ],
    )
    fun `Given a function declaration then the IDENTIFIER should be after the FUN_KEYWORD element type`(separator: String) {
        val code =
            """
            fun${separator}foo() = 42
            """.trimIndent()
        val actual =
            transformCodeToAST(code)
                .findChildByType(FUN)
                ?.findChildByType(IDENTIFIER)
                ?.afterCodeSibling(FUN_KEYWORD)

        assertThat(actual).isTrue()
    }

    @ParameterizedTest(name = "Text between FUN_KEYWORD and IDENTIFIER: {0}")
    @ValueSource(
        strings = [
            " ",
            "\n",
            "/* some comment*/",
            "// some EOL comment\n",
        ],
    )
    fun `Given a function declaration then the FUN_KEYWORD should be before the IDENTIFIER element type`(separator: String) {
        val code =
            """
            fun${separator}foo() = 42
            """.trimIndent()
        val actual =
            transformCodeToAST(code)
                .findChildByType(FUN)
                ?.findChildByType(FUN_KEYWORD)
                ?.beforeCodeSibling(IDENTIFIER)

        assertThat(actual).isTrue()
    }

    @Test
    fun `Given a function declaration then the IDENTIFIER should be between the FUN_KEYWORD and the VALUE_PARAMETER_LIST element type`() {
        val code =
            """
            public fun /*test*/ foo /*test*/ (): Int = 42
            """.trimIndent()
        val identifier =
            transformCodeToAST(code)
                .findChildByType(FUN)
                ?.findChildByType(IDENTIFIER)

        assertThat(identifier?.betweenCodeSiblings(FUN_KEYWORD, VALUE_PARAMETER_LIST)).isTrue()
        assertThat(identifier?.betweenCodeSiblings(MODIFIER_LIST, TYPE_REFERENCE)).isTrue()
    }

    @Test
    fun `Given that getFirstLeafOnLineOrSelf is called for the FILE element type then do not throw a null pointer exception`() {
        val code =
            """
            // some comment
            """.trimIndent()

        val actual =
            transformCodeToAST(code)
                .also { require(it.elementType == FILE) }
                .firstLeafOnLineOrSelf
                .text

        assertThat(actual).contains(code)
    }

    @Test
    fun `Issue 2602 - Given that getFirstLeafOnLineOrSelf is called for a block comment containing a new line then do not throw a null pointer exception`() {
        val code =
            """
            val foo = /* some
                comment */ "foo"
            """.trimIndent()

        val actual =
            transformCodeToAST(code)
                .lastChildLeafOrSelf
                .firstLeafOnLineOrSelf
                .text

        // The newline (and indentation spaces) before the word "comment" inside the block comment is entirely ignored. As there are no
        // whitespace nodes containing a newline, this piece of code is considered to be a oneliner starting with the word "val".
        assertThat(actual).contains("val")
    }

    @Nested
    inner class HasModifier {
        @Test
        fun `Given a node having the specified modifier then return true`() {
            val code =
                """
                private fun foo() = 42
                """.trimIndent()
            val actual =
                transformCodeToAST(code)
                    .findChildByType(FUN)
                    ?.hasModifier(PRIVATE_KEYWORD)

            assertThat(actual).isTrue()
        }

        @Test
        fun `Given a node having a modifier list but not having the specified modifier then return false`() {
            val code =
                """
                internal fun foo() = 42
                """.trimIndent()
            val actual =
                transformCodeToAST(code)
                    .findChildByType(FUN)
                    ?.hasModifier(PRIVATE_KEYWORD)

            assertThat(actual).isFalse()
        }

        @Test
        fun `Given a node not having a modifier list then return false`() {
            val code =
                """
                fun foo() = 42
                """.trimIndent()
            val actual =
                transformCodeToAST(code)
                    .findChildByType(FUN)
                    ?.hasModifier(PRIVATE_KEYWORD)

            assertThat(actual).isFalse()
        }
    }

    @Nested
    inner class FindChildByTypeRecursively {
        @Test
        fun `Given a node with a target type return non-null`() {
            val code =
                """
                class MyClass {
                    fun foo() = 42
                }
                """.trimIndent()
            val result =
                transformCodeToAST(code)
                    .findChildByTypeRecursively(FUN)
            assertThat(result).isNotNull()
        }

        @Test
        fun `Given a node without a target type return null`() {
            val code =
                """
                class MyClass {

                }
                """.trimIndent()
            val result =
                transformCodeToAST(code)
                    .findChildByTypeRecursively(FUN)
            assertThat(result).isNull()
        }
    }

    @Test
    fun `Given a simple class declaration without body then the declaration itself is derived from KtAnnotated while its child elements are not derived from KtAnnotated`() {
        val code =
            """
            class Foo
            """.trimIndent()

        val actual = transformCodeToAST(code).findChildByType(CLASS)!!

        assertThat(actual.isKtAnnotated).isTrue()
        assertThat(actual.findChildByType(CLASS_KEYWORD)!!.isKtAnnotated).isFalse()
        assertThat(actual.findChildByType(IDENTIFIER)!!.isKtAnnotated).isFalse()

        assertThat(actual.isPsiType<KtAnnotated>()).isTrue()
        assertThat(actual.findChildByType(CLASS_KEYWORD)!!.isPsiType<KtAnnotated>()).isFalse()
        assertThat(actual.findChildByType(IDENTIFIER)!!.isPsiType<KtAnnotated>()).isFalse()
    }

    @Test
    fun `Issue 3510 - Given a function with a block body containing a lambda then the block and lambda are not derived from KtAnnotated`() {
        val code =
            """
            fun foo() {
                bar { }
            }
            """.trimIndent()

        val actual = transformCodeToAST(code)

        assertThat(actual.findChildByTypeRecursively(BLOCK)!!.isKtAnnotated).isFalse()
        assertThat(actual.findChildByTypeRecursively(LAMBDA_EXPRESSION)!!.isKtAnnotated).isFalse()

        assertThat(actual.findChildByTypeRecursively(BLOCK)!!.isPsiType<KtBlockExpression>()).isTrue()
        assertThat(actual.findChildByTypeRecursively(LAMBDA_EXPRESSION)!!.isPsiType<KtLambdaExpression>()).isTrue()
    }

    @Nested
    inner class HasNoMaxLineLengthSuppression {
        val ktlintRuleEngine =
            KtLintRuleEngine(ruleProviders = setOf(RuleV2Provider { DummyRule() }))

        @Test
        fun `Given an ASTNode, and all of its parents are not annotated with suppression then return true`() {
            val code =
                """
                class Foo {
                    fun bar() =
                         throw RuntimeException("some very long message")
                }
                """.trimIndent()

            val actual = ktlintRuleEngine.transformToAst(Code.fromSnippet(code)).findChildByTypeRecursively(THROW)!!

            assertThat(actual.hasNoMaxLineLengthSuppression()).isTrue()
        }

        @Test
        fun `Given an ASTNode annotated with suppression for other rule than max-line-length, then return true`() {
            val code =
                """
                class Foo {
                    fun bar() =
                         @Suppress("ktlint:standard:some-rule")
                         throw RuntimeException("some very long message")
                }
                """.trimIndent()

            val actual = ktlintRuleEngine.transformToAst(Code.fromSnippet(code)).findChildByTypeRecursively(THROW)!!

            assertThat(actual.hasNoMaxLineLengthSuppression()).isTrue()
        }

        @Test
        fun `Given an expression annotated with suppression for max-line-length rule, then return false`() {
            val code =
                """
                class Foo {
                    fun bar() =
                         @Suppress("ktlint:standard:max-line-length")
                         throw RuntimeException("some very long message")
                }
                """.trimIndent()

            val actual = transformCodeToAST(code).findChildByTypeRecursively(THROW)!!

            assertThat(actual.hasNoMaxLineLengthSuppression()).isFalse()
        }

        @Test
        fun `Given an expression annotated with suppression for multiple rules including max-line-length rule, then return false`() {
            val code =
                """
                class Foo {
                    fun bar() =
                         @Suppress("ktlint:standard:abc", "ktlint:standard:max-line-length", "ktlint:standard:xyz")
                         throw RuntimeException("some very long message")
                }
                """.trimIndent()

            val actual = transformCodeToAST(code).findChildByTypeRecursively(THROW)!!

            assertThat(actual.hasNoMaxLineLengthSuppression()).isFalse()
        }

        @Test
        fun `Given an expression, for which a parent is annotated with suppression for max-line-length rule, then return false`() {
            val code =
                """
                class Foo {
                     @Suppress("ktlint:standard:max-line-length")
                    fun bar() =
                         throw RuntimeException("some very long message")
                }
                """.trimIndent()

            val actual = transformCodeToAST(code).findChildByTypeRecursively(THROW)!!

            assertThat(actual.hasNoMaxLineLengthSuppression()).isFalse()
        }

        @Test
        fun `Given an expression, for which a grandparent is annotated with suppression for max-line-length rule, then return false`() {
            val code =
                """
                @Suppress("ktlint:standard:max-line-length")
                class Foo {
                    fun bar() =
                         throw RuntimeException("some very long message")
                }
                """.trimIndent()

            val actual = transformCodeToAST(code).findChildByTypeRecursively(THROW)!!

            assertThat(actual.hasNoMaxLineLengthSuppression()).isFalse()
        }

        @Test
        fun `Given a file annotated with suppression for max-line-length rule, then return false`() {
            val code =
                """
                @file:Suppress("ktlint:standard:max-line-length")

                class Foo {
                    fun bar() =
                         throw RuntimeException("some very long message")
                }
                """.trimIndent()

            val actual = transformCodeToAST(code).findChildByTypeRecursively(THROW)!!

            assertThat(actual.hasNoMaxLineLengthSuppression()).isFalse()
        }
    }

    @Nested
    inner class InnerLeaves {
        @Test
        fun `Given a node with complex nodes having child nodes`() {
            val code =
                """
                fun foo(string: String) = 42
                """.trimIndent()

            val actual =
                transformCodeToAST(code)
                    .findChildByTypeRecursively(FUN)
                    ?.innerLeaves()
                    ?.joinToString(separator = "") { it.text }

            assertThat(actual).isEqualTo(code)
        }
    }

    @Nested
    inner class IsAnnotatedBlock {
        val code =
            """
            fun foo() {
                if (true) {
                    bar()
                } else @Suppress("DEPRECATION") @Suppress("UNUSED") {
                    baz()
                }
            }
            """.trimIndent()

        @Test
        fun `Given a normal block then return false`() {
            val actual = transformCodeToAST(code).findChildByTypeRecursively(THEN)!!.firstChildNode

            assertThat(actual.isAnnotatedBlock()).isFalse()
        }

        @Test
        fun `Given an annotated block then return true`() {
            val actual = transformCodeToAST(code).findChildByTypeRecursively(ELSE)!!.firstChildNode

            assertThat(actual.isAnnotatedBlock()).isTrue()
        }
    }

    @Nested
    inner class Remove {
        @Test
        fun `Given some function call with a parameter which is to be removed then the removal succeeds`() {
            val code =
                """
                fun foo(bar: String) = "foo"
                """.trimIndent()

            val actual =
                transformCodeToAST(code)
                    .also {
                        it
                            .findChildByTypeRecursively(VALUE_PARAMETER)!!
                            .remove(VALUE_PARAMETER)
                    }

            assertThat(actual.text)
                .isEqualTo(
                    """
                    fun foo() = "foo"
                    """.trimIndent(),
                )
        }

        @Test
        fun `Given some function call with a parameter which is to be removed using a token set then the removal succeeds`() {
            val code =
                """
                fun foo(bar: String) = "foo"
                """.trimIndent()

            val actual =
                transformCodeToAST(code)
                    .also {
                        val tokenSet = TokenSet.create(IDENTIFIER, COLON, TYPE_REFERENCE, WHITE_SPACE)
                        it
                            .findChildByTypeRecursively(VALUE_PARAMETER)!!
                            .children
                            .toList()
                            .forEach { child ->
                                // After removing all children from the AST, the empty VALUE_PARAMETER stays behind. Although the AST is not
                                // in a correct state, it serves the purpose for this test as the value of the parameter resolved to an
                                // empty string ("").
                                child.remove(tokenSet)
                            }
                    }

            assertThat(actual.text)
                .isEqualTo(
                    """
                    fun foo() = "foo"
                    """.trimIndent(),
                )
        }

        @Test
        fun `Given some function call with a parameter which is to be removed but incorrect element type is specified then the parameter is not removed`() {
            val code =
                """
                fun foo(bar: String) = "foo"
                """.trimIndent()

            val actual =
                transformCodeToAST(code)
                    .also {
                        it
                            .findChildByTypeRecursively(VALUE_PARAMETER)!!
                            // The element type of the current element does not match with the actual type on purpose for this test
                            .remove(WHITE_SPACE)
                    }

            assertThat(actual.text).isEqualTo(code)
        }
    }

    @Nested
    inner class RootOf {
        @Test
        fun `Given a binary expression`() {
            val code =
                """
                val foo = 1 + 2 + 3 + 4
                """.trimIndent()

            val actual =
                transformCodeToAST(code)
                    .findChildByTypeRecursively(PROPERTY)!!
                    .firstChildLeafOrSelf
                    .leaves()
                    .first { it.text == "3" }
                    .rootOf(BINARY_EXPRESSION)

            assertThat(actual.text).isEqualTo("1 + 2 + 3 + 4")
            assertThat(actual.elementType).isEqualTo(BINARY_EXPRESSION)
            assertThat(actual.parent?.elementType).isNotEqualTo(BINARY_EXPRESSION)
        }

        @Test
        fun `Given a method chain`() {
            val code =
                """
                val foo = "text".foo()?.bar()?.baz()
                """.trimIndent()

            val actual =
                transformCodeToAST(code)
                    .findChildByTypeRecursively(PROPERTY)!!
                    .firstChildLeafOrSelf
                    .leaves()
                    .first { it.text == "baz" }
                    .rootOf { it == DOT_QUALIFIED_EXPRESSION || it == SAFE_ACCESS_EXPRESSION }

            assertThat(actual.text).isEqualTo(""""text".foo()?.bar()?.baz()""")
            assertThat(actual.elementType).isEqualTo(SAFE_ACCESS_EXPRESSION)
            assertThat(actual.parent?.elementType).isNotEqualTo(SAFE_ACCESS_EXPRESSION)
        }
    }

    private inline fun String.transformAst(block: FileASTNode.() -> Unit): FileASTNode =
        transformCodeToAST(this)
            .apply(block)

    private fun String.transformAst(kFunction1: KFunction1<FileASTNode, Sequence<ASTNode>>) = kFunction1(transformCodeToAST(this))

    private fun transformCodeToAST(code: String) =
        KtLintRuleEngine(ruleProviders = setOf(RuleV2Provider { DummyRule() })).transformToAst(Code.fromSnippet(code))

    private fun toEnumClassBodySequence(fileASTNode: FileASTNode) =
        fileASTNode
            .findChildByType(CLASS)
            ?.findChildByType(CLASS_BODY)
            ?.children
            .orEmpty()

    private fun toEnumClassSequence(fileASTNode: FileASTNode) =
        fileASTNode
            .findChildByType(CLASS)
            ?.children
            .orEmpty()

    /**
     * A dummy rule for testing. Optionally, the rule can be created with a lambda to be executed for each node visited.
     */
    private open class DummyRule(
        val block: (node: ASTNode) -> Unit = {},
    ) : RuleV2(ruleId = RuleId("test:dummy-rule"), about = About()) {
        override fun beforeVisitChildNodes(node: ASTNode) {
            block(node)
        }
    }
}
