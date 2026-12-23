!!! important
    Make sure to read the [Contributing guideline](guidelines.md) and the [code of conduct](code-of-conduct.md) first.

## Development

Development starts with cloning and building the project on your local machine:

```sh
git clone https://github.com/ktlint/ktlint && cd ktlint
./gradlew ktlintCheck build
```

!!! tip
    Open the repository in IntelliJ IDEA using <kbd>File</kbd> -> <kbd>Open...</kbd>.
    The build compiles with Java 27 and produces bytecode for Java 17, as configured by `java-compilation` and `java-target` in `gradle/libs.versions.toml`.
    The Gradle Foojay toolchain resolver may download the required JDK.

Useful commands:

```sh
./gradlew test                          # Run all tests
./gradlew ktlintFormat                  # Format Kotlin and Kotlin script sources
./gradlew testOnJdk17 -PtestJdkVersion=17
./gradlew testOnJdk21 -PtestJdkVersion=21
```

