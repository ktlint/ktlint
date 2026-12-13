package io.github.ktlint.core.rule.engine.core.api.editorconfig

import org.assertj.core.api.Assertions.assertThat
import org.ec4j.core.model.PropertyType
import org.junit.jupiter.api.Test
import java.util.Locale

class SafeEnumValueParserTest {
    @Test
    fun `Given a rule execution property for which the value`() {
        val propertyType =
            PropertyType.LowerCasingPropertyType(
                "some-property-type",
                null,
                SafeEnumValueParser(SomePropertyType::class.java),
                SomePropertyType.entries.map { it.name.lowercase() }.toSet(),
            )

        val actual = propertyType.parse(" value2 ")

        assertThat(actual.parsed).isEqualTo(SomePropertyType.VALUE2)
    }

    @Test
    fun `Given a default locale with special casing rules for the letter i then parse the rule execution value`() {
        val propertyType =
            PropertyType.LowerCasingPropertyType(
                "some-property-type",
                null,
                SafeEnumValueParser(RuleExecution::class.java),
                RuleExecution.entries.map { it.name.lowercase() }.toSet(),
            )
        val defaultLocale = Locale.getDefault()
        try {
            Locale.setDefault(Locale.forLanguageTag("tr-TR"))

            val actual = propertyType.parse("disabled")

            assertThat(actual.parsed).isEqualTo(RuleExecution.DISABLED)
        } finally {
            Locale.setDefault(defaultLocale)
        }
    }

    private enum class SomePropertyType {
        VALUE1,
        VALUE2,
    }
}
