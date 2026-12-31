import kotlinx.kover.gradle.plugin.dsl.tasks.KoverReport
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

plugins {
  id("uk.gov.justice.hmpps.gradle-spring-boot") version "11.2.0"
  kotlin("plugin.spring") version "2.5.0"
  id("dev.detekt") version "2.0.0-alpha.7"
  id("org.jetbrains.kotlinx.kover") version "0.9.11"
}

configurations.all {
  resolutionStrategy.eachDependency {
    if (requested.group == "org.apache.httpcomponents.client5" &&
      requested.name == "httpclient5"
    ) {
      useVersion("5.6.6")
      because("Fix CVE-2026-135460 CVE-2026-135461")
    }
  }
}

configurations.register("koverCli") {
  isCanBeConsumed = false
  isTransitive = true
  isCanBeResolved = true
}

configurations {
  testImplementation { exclude(group = "org.junit.vintage") }
  all {
    exclude(group = "dev.detekt", module = "detekt-report-checkstyle")
  }
}

configurations.matching { it.name.startsWith("test") }.all {
  resolutionStrategy.eachDependency {
    if (requested.group == "org.springdoc") {
      useVersion("3.2.0")
      because("Downgrade springdoc to 3.2.0 in tests for OpenApiInteractionValidator (Swagger Core 2.x) compatibility")
    }
  }
}

dependencies {
  runtimeOnly("io.jsonwebtoken:jjwt-impl:0.13.0")
  runtimeOnly("io.jsonwebtoken:jjwt-jackson:0.13.0")
  runtimeOnly("org.flywaydb:flyway-database-postgresql")
  runtimeOnly("org.postgresql:postgresql:42.7.15")
  runtimeOnly("org.flywaydb:flyway-core")
  implementation("org.springframework.boot:spring-boot-starter-webflux")
  implementation("org.springframework.boot:spring-boot-starter-cache")
  implementation("org.springframework.boot:spring-boot-starter-jdbc")
  runtimeOnly("org.springframework.boot:spring-boot-starter-flyway")
  implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.13.0")
  implementation("io.sentry:sentry-spring-boot-4-starter:8.69.1")
  implementation("io.sentry:sentry-logback:8.69.1")
  implementation("org.springframework.data:spring-data-jdbc")
  implementation("org.springframework.data:spring-data-commons")
  implementation("org.springframework:spring-aop")
  implementation("org.aspectj:aspectjweaver")
  implementation("tools.jackson.module:jackson-module-kotlin:3.3.1")
  implementation("uk.gov.justice.service.hmpps:hmpps-sqs-spring-boot-starter:7.7.0") {
    exclude("org.springframework.security", "spring-security-config")
    exclude("org.springframework.security", "spring-security-core")
    exclude("org.springframework.security", "spring-security-crypto")
    exclude("org.springframework.security", "spring-security-web")
  }
  implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:3.3.1")
  implementation("javax.xml.bind:jaxb-api:2.3.1")
  implementation("org.glassfish.jaxb:jaxb-runtime:4.0.10")
  implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.11.0")
  implementation("io.github.microutils:kotlin-logging:3.0.5")
  implementation("io.jsonwebtoken:jjwt-api:0.13.0")
  implementation("com.jayway.jsonpath:json-path:3.0.0")
  implementation("com.github.ben-manes.caffeine:caffeine:3.3.1")
  implementation("org.jetbrains.kotlin:kotlin-compiler-embeddable:2.5.0")
  implementation("software.amazon.awssdk:dynamodb:2.56.0")
  implementation("software.amazon.awssdk:dynamodb-enhanced:2.56.0")
  implementation("software.amazon.awssdk:url-connection-client:2.56.0")

  testImplementation("org.springframework.boot:spring-boot-starter-test")
  testImplementation("org.springframework.boot:spring-boot-starter-webmvc-test")
  testImplementation("io.kotest:kotest-assertions-json-jvm:6.3.0")
  testImplementation("io.kotest:kotest-runner-junit5-jvm:6.3.0")
  testImplementation("io.kotest:kotest-assertions-core-jvm:6.3.0")
  testImplementation("io.kotest:kotest-extensions-spring:6.3.0")
  add("koverCli", "org.jetbrains.kotlinx:kover-cli:0.9.11")
  testImplementation("org.wiremock:wiremock-standalone:3.13.3")
  testImplementation("org.mockito:mockito-core:5.25.0")
  testImplementation("org.awaitility:awaitility-kotlin:4.4.1")
  testImplementation("com.atlassian.oai:swagger-request-validator-wiremock:2.46.1") {
    // Exclude WireMock artifacts
    exclude(group = "com.github.tomakehurst", module = "wiremock")
    exclude(group = "com.github.tomakehurst", module = "wiremock-jre8")
    exclude(group = "com.github.tomakehurst", module = "wiremock-standalone")

    // Exclude Jetty components to prevent the validator from pulling in conflicting versions
    exclude(group = "org.eclipse.jetty")
    exclude(group = "javax.servlet")
  }
  // Explicitly add all necessary Jetty and Servlet dependencies
  testImplementation("javax.servlet:javax.servlet-api:4.0.1")
  testImplementation("org.eclipse.jetty:jetty-util:12.1.16")
  testImplementation("org.eclipse.jetty:jetty-server:12.1.16")
  testImplementation("org.eclipse.jetty:jetty-http:12.1.16")
  testImplementation("org.eclipse.jetty:jetty-io:12.1.16")
  annotationProcessor("org.springframework.boot:spring-boot-configuration-processor")
  testImplementation(kotlin("test"))
  testImplementation("io.mockk:mockk:1.14.13")
  testImplementation("net.javacrumbs.json-unit:json-unit-assertj:6.4.1")
}

java {
  toolchain.languageVersion.set(JavaLanguageVersion.of(25))
}

repositories {
  mavenCentral()
}

tasks {
  // Define the classes to be excluded from coverage reports.
  // ***APPROVAL** Please obtain approval from Service Technical Architect prior updating this list
  val classesToBeExcluded =
    arrayOf(
      "uk.gov.justice.digital.hmpps.hmppsintegrationapi.HmppsIntegrationApiKt",
      "uk.gov.justice.digital.hmpps.hmppsintegrationapi.config.SchedulingConfig",
      "uk.gov.justice.digital.hmpps.hmppsintegrationapi.util.DocumentationGenerator",
      "uk.gov.justice.digital.hmpps.hmppsintegrationapi.util.FileManager",
      "uk.gov.justice.digital.hmpps.hmppsintegrationapi.util.documentation.EndpointToGatewayDocumentationManager",
    )

  // Enables the coverage report to be created for only unit tests or integration tests
  // This is so the unit and integration tests can be run in parallel
  // Could have just called
  withType<KoverReport>().configureEach {
    val environment = System.getenv()
    val testType = environment["TEST_TYPE"] ?: "UNIT"
    val excluded = if (testType == "UNIT") "integrationTest" else "unitTest"
    kover {
      currentProject {
        instrumentation {
          disabledForTestTasks.add(excluded)
          disabledForTestTasks.add("test")
        }
      }
      reports {
        filters {
          excludes {
            packages("uk.gov.justice.digital.hmpps.hmppsintegrationapi.util.documentation")
            classes(*classesToBeExcluded)
          }
        }
      }
    }
  }

  val mergeCoverageReport by registering(JavaExec::class) {
    classpath = files("lib/kover-cli.jar")
    args =
      listOf(
        "merge",
        "lib/unitTest.ic",
        "lib/integrationTest.ic",
        "--target=lib/merged.ic",
      )
  }

  val createCoverageReport by registering(JavaExec::class) {
    classpath = files("lib/kover-cli.jar")
    args =
      listOf(
        "report",
        "lib/merged.ic",
        "--src=src/main",
        "--classfiles=build/classes/kotlin/main",
        "--html=coverage",
        "--xml=coverage/report.xml",
      ) + classesToBeExcluded.map { "--exclude=$it" }
  }

  val koverCli by registering(Copy::class) {
    from(configurations.getByName("koverCli")).include("kover-cli*.jar")
    into("lib")
    rename("(.*).jar", "kover-cli.jar")
  }
  getByName("mergeCoverageReport").dependsOn(koverCli)
  getByName("createCoverageReport").dependsOn(mergeCoverageReport)

  register<JavaExec>("generateDocumentation") {
    description = "Generates Event documentation"
    classpath = sourceSets["main"].output + configurations["testRuntimeClasspath"] + sourceSets["test"].output
    mainClass.set("uk.gov.justice.digital.hmpps.hmppsintegrationapi.util.DocumentationGenerator")
  }

  register<Test>("unitTest") {
    group = "verification"
    testClassesDirs = sourceSets["test"].output.classesDirs
    classpath = sourceSets["main"].output + configurations["testRuntimeClasspath"] + sourceSets["test"].output
    filter {
      excludeTestsMatching("uk.gov.justice.digital.hmpps.hmppsintegrationapi.integration*")
    }
  }

  register<Test>("integrationTest") {
    description = "Runs the integration tests, make sure that dependencies are available first by running `make serve`."
    group = "verification"
    testClassesDirs = sourceSets["test"].output.classesDirs
    classpath = sourceSets["main"].output + configurations["testRuntimeClasspath"] + sourceSets["test"].output
    filter {
      includeTestsMatching("uk.gov.justice.digital.hmpps.hmppsintegrationapi.integration*")
    }
  }

  withType<KotlinCompile> {
    compilerOptions {
      jvmTarget = JvmTarget.JVM_25
      freeCompilerArgs.add("-Xannotation-default-target=param-property")
    }
  }

  withType<Test> {
    systemProperty("kotest.framework.config.fqn", "uk.gov.justice.digital.hmpps.hmppsintegrationapi.kotest.ProjectConfig")
  }

  getByName("check") {
    dependsOn(":ktlintCheck", "detekt")
  }
}

detekt {
  config.setFrom("./detekt.yml")
  buildUponDefaultConfig = true
  ignoreFailures = true
  baseline = file("./detekt-baseline.xml")
}

dependencyCheck {
  suppressionFiles.add(".hmpps-external-api-suppressions.xml")
}

// detekt must use a specific kotlin version when running, this block ensures it's using the correct version
// this is variation on https://detekt.dev/docs/gettingstarted/gradle/#gradle-runtime-dependencies
configurations.matching { it.name == "detekt" }.all {
  resolutionStrategy.eachDependency {
    if (requested.group == "org.jetbrains.kotlin") {
      useVersion(
        dev.detekt.gradle.plugin
          .getSupportedKotlinVersion(),
      )
    }
  }
}

kotlin {
  kotlinDaemonJvmArgs = listOf("-Xmx2g")
}

testlogger {
  theme = com.adarshr.gradle.testlogger.theme.ThemeType.MOCHA
}

// this is to address JLLeitschuh/ktlint-gradle#809
ktlint {
  version = "1.5.0"
}

springBoot {
  mainClass.set("uk.gov.justice.digital.hmpps.hmppsintegrationapi.HmppsIntegrationApiKt")
}
