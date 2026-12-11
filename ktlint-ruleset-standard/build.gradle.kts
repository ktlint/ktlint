plugins {
    id("ktlint-publication-library")
}

dependencies {
    implementation(projects.ktlintLogger)
    implementation(libs.kotlin.analysisApiImplementation)

    api(projects.ktlintCliRulesetCore)
    api(projects.ktlintRuleEngineCore)

    testImplementation(projects.ktlintRuleEngine)
    testImplementation(projects.ktlintTest)
    testImplementation(libs.kotlin.reflect)
    testRuntimeOnly(libs.logback)

    testImplementation(libs.junit5.jupiter)
    // Since Gradle 8 the platform launcher needs explicitly be defined as runtime dependency to avoid classpath problems
    // https://docs.gradle.org/8.12/userguide/upgrading_version_8.html#test_framework_implementation_dependencies
    testRuntimeOnly(libs.junit5.platform.launcher)
}

tasks.register<Test>("verifyDocumentationExamples") {
    description = "Validates that all Kotlin code examples in the snapshot documentation are correct from ktlint's perspective"
    group = "verification"

    // Reuse compiled test classes and classpath from the standard test task
    val testTask = tasks.named<Test>("test").get()
    classpath = testTask.classpath
    testClassesDirs = testTask.testClassesDirs

    // Pass the absolute path to the documentation rules directory so DocumentationExamplesTest can find the markdown files
    systemProperty(
        "documentation.dir",
        rootProject.file("documentation/snapshot/docs/rules").absolutePath,
    )

    filter {
        includeTestsMatching("*.DocumentationExamplesTest")
    }
}
