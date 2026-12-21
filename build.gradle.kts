buildscript {
    repositories.clear()
}

plugins {
    kotlin("jvm") version "2.3.21"
    application
    jacoco
    id("org.jlleitschuh.gradle.ktlint") version "14.0.1"
    id("io.gitlab.arturbosch.detekt") version "1.23.8"
}

kotlin {
    jvmToolchain(21)
    compilerOptions {
        allWarningsAsErrors.set(true)
    }
}

application {
    mainClass.set("MainKt")
}

ktlint {
    version.set("1.5.0")
}

detekt {
    buildUponDefaultConfig = true
    config.setFrom(files("detekt.yml"))
    source.setFrom(files("src"))
}

testing {
    suites {
        register<JvmTestSuite>("integrationTest") {
            dependencies {
                implementation(project())
            }
        }
        withType<JvmTestSuite>().configureEach {
            useJUnitJupiter("5.11.4")
            dependencies {
                implementation("org.jetbrains.kotlin:kotlin-test:2.3.21")
                implementation("io.kotest:kotest-property:6.3.0")
                implementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.10.2")
            }
        }
    }
}

jacoco {
    toolVersion = "0.8.14"
}

val suites = tasks.withType<Test>()
suites.configureEach {
    systemProperty("user.timezone", "UTC")
    systemProperty("kotest.proptest.default.seed", "42")
    systemProperty("kotest.proptest.default.iteration.count", "100")
    systemProperty("kotest.proptest.seed.write-failed", "false")
    addTestListener(
        object : TestListener {
            override fun afterSuite(
                suite: TestDescriptor,
                result: TestResult,
            ) {
                if (suite.parent != null) return
                check(result.testCount > 0) { "No tests ran in $name." }
                check(result.skippedTestCount == 0L) { "Skipped tests in $name. Run every test before committing." }
            }
        },
    )
}

tasks.jacocoTestReport {
    dependsOn(suites)
    executionData(tasks.named<Test>("integrationTest").get())
    reports.xml.required.set(true)
}

tasks.jacocoTestCoverageVerification {
    dependsOn(tasks.jacocoTestReport)
    executionData.setFrom(tasks.jacocoTestReport.get().executionData)
    violationRules {
        rule {
            limit {
                counter = "LINE"
                minimum = "0.80".toBigDecimal()
            }
        }
    }
}

// Only the untouched starter is allowed to have no tests.
val starter = file("src/main/kotlin/Main.kt")
val sources = fileTree("src") { include("**/*.kt", "**/*.java") }

tasks.check {
    dependsOn(tasks.jacocoTestCoverageVerification)
    doLast {
        if (sources.files == setOf(starter) &&
            starter.readLines() == listOf("fun main() {", "    println(\"Hello, Kotlin!\")", "}")
        ) {
            logger.lifecycle("Starter only: tests and coverage have not run.")
            return@doLast
        }
        for (suite in suites) {
            check(!suite.state.noSource) {
                "Add runnable tests to src/${suite.name}/kotlin before running check."
            }
        }
    }
}
