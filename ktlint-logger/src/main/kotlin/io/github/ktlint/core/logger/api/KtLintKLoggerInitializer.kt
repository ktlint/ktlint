package io.github.ktlint.core.logger.api

import io.github.oshai.kotlinlogging.KLogger
import io.github.oshai.kotlinlogging.KotlinLogging
import io.github.oshai.kotlinlogging.KotlinLoggingConfiguration

/**
 * Default modifier for the KLogger. It can be set via [ktlintLogger] (preferred) or via [setDefaultLoggerModifier]. Make sure to set it on
 * the first Logger that is initialized to ensure that all loggers are modified in the same way.
 */
private lateinit var defaultLoggerModifier: (KLogger) -> Unit

/**
 * This function is deprecated. Prefer to pass a "loggerModifier" in the initialization of the ktlintLogger:
 * ```
 * val LOGGER =
 *    ktlintLogger(
 *        loggerModifier = { logger -> ... },
 *    ) {}
 * ```
 */
@Deprecated("Initialize the logger as 'ktlintLogger(loggerModifier = { ... }) {}'")
public fun KLogger.setDefaultLoggerModifier(loggerModifier: (KLogger) -> Unit): KLogger {
    if (::defaultLoggerModifier.isInitialized) {
        warn {
            """
            The defaultLoggerModifier has been set before and might already have been applied when initializing
            Loggers. Loggers which will be initialized after resetting the defaultLoggerModifier will be initialized
            with the new value. This might result in unpredictable behavior. Except for in unit tests, it is
            recommended to ensure to call this function only once.
            """.trimIndent()
        }
    }
    defaultLoggerModifier = loggerModifier
    return this
}

/**
 * This function is deprecated. Prefer to initialize with ktlintLogger:
 * ```
 * val LOGGER = ktlintLogger {}
 * ```
 */
@Deprecated(
    message = "Replace 'KotlinLogging.logger {}.initKtLintKLogger()' with 'ktlintLogger {}'",
    level = DeprecationLevel.WARNING,
)
public fun KLogger.initKtLintKLogger(): KLogger {
    if (!::defaultLoggerModifier.isInitialized) {
        // Initialize the defaultLoggerModifier on the first invocation of initKtlintLogger when it is not yet set.
        // In this way it can be ensured that all loggers are initialized with the exact same logger modifier.
        defaultLoggerModifier = { _ -> }
    }

    return apply { defaultLoggerModifier.invoke(this) }
}

/**
 * Creates a logger for the file in which it is defined. Preferred usage:
 * ```
 * private val LOGGER = ktlintLogger {}
 * ```
 * Note that it depends on the actual logging framework what capabilities can be set at runtime. For example: Ktlint CLI uses
 * 'ch.qos.logback:logback-classic' as it allows the log level to be changed at run time. See the 'ktlint-api-consumer' module for an
 * example that uses 'org.slf4j:slf4j-simple' that is configured via a properties file.
 */
public fun ktlintLogger(
    /**
     * Disables the startup message of kotlin-logging `kotlin-logging: initializing... active logger factory: ...`.
     */
    kotlinLoggingConfigurationModifier: () -> Unit = { KotlinLoggingConfiguration.logStartupMessage = false },
    /**
     * Modifies the KLogger. Prefer to define the [loggerModifier] only on the first logger that is created. When not possible, use a
     * constant to pass the exact same instance of the [loggerModifier] to logger that should be modified in the same way.
     */
    loggerModifier: ((KLogger) -> Unit)? = null,
    /**
     * [loggerNameReference] is used to determine the name of the file/class in which the logger is actually defined.
     */
    loggerNameReference: () -> Unit,
): KLogger {
    kotlinLoggingConfigurationModifier()
    return KotlinLogging
        .logger(loggerNameReference)
        .apply {
            if (loggerModifier != null) {
                if (::defaultLoggerModifier.isInitialized && loggerModifier != defaultLoggerModifier) {
                    warn {
                        """
                        The loggerModifier has been set before for another Logger. All loggers which will be initialized from this moment
                        forwards inherit the current loggerModifier, unless a loggerModifier is specified. This might result in
                        unpredictable behavior. Except for in unit tests, it is recommended to specify the loggerModifier only on the first
                        logger that is initialized.
                        """.trimIndent()
                    }
                }
                // Current and future loggers will be initialized with this loggerModifier until it is changed again
                defaultLoggerModifier = loggerModifier
            }
            if (::defaultLoggerModifier.isInitialized) {
                defaultLoggerModifier.invoke(this)
            }
        }
}
