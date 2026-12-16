package io.github.ktlint.core.rule.engine.api

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.PrintStream
import java.net.URLClassLoader

class KotlinLoggingStartupMessageTest {
    @Test
    fun `Given an API consumer which creates the rules of the standard ruleset before kotlin-logging is initialized then do not print the kotlin-logging startup message`() {
        val classpath =
            System
                .getProperty("java.class.path")
                .split(File.pathSeparator)
                .map { File(it).toURI().toURL() }
                .toTypedArray()
        val originalOut = System.out
        val stdout = ByteArrayOutputStream()
        System.setOut(PrintStream(stdout, true))
        try {
            // A fresh class loader is needed as kotlin-logging is already initialized in the class loader of the test
            URLClassLoader(classpath, ClassLoader.getPlatformClassLoader()).use { classLoader ->
                val ruleSetProvider =
                    classLoader
                        .loadClass("io.github.ktlint.core.ruleset.standard.StandardRuleSetProvider")
                        .getDeclaredConstructor()
                        .newInstance()
                val ruleProviders = ruleSetProvider.javaClass.getMethod("getRuleProviders").invoke(ruleSetProvider) as Set<*>
                ruleProviders.forEach { ruleProvider ->
                    ruleProvider!!.javaClass.getMethod("createNewRuleInstance").invoke(ruleProvider)
                }
            }
        } finally {
            System.setOut(originalOut)
        }

        assertThat(stdout.toString()).doesNotContain("kotlin-logging: initializing")
    }
}
