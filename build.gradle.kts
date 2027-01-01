import net.ltgt.gradle.errorprone.errorprone

buildscript {
  configurations.classpath {
    // Spotless brings in JGit 7, which removed GpgObjectSigner used by Waena's JReleaser.
    resolutionStrategy.force("org.eclipse.jgit:org.eclipse.jgit:5.13.5.202508271544-r")
  }
}

plugins {
  id("java-library")
  id("com.github.rahulsom.waena.root").version("0.29.0")
  id("com.github.rahulsom.waena.published").version("0.29.0")
  id("com.diffplug.spotless").version("8.12.0")
  id("com.adarshr.test-logger").version("4.0.0")
  id("net.ltgt.errorprone").version("5.2.0")
  id("org.checkerframework").version("1.0.2")
}

repositories {
  mavenCentral()
}

group = "com.github.rahulsom"
description = "Genealogy"

dependencies {
  api("org.jspecify:jspecify:1.0.1")
  errorprone("com.google.errorprone:error_prone_core:2.54.0")
  errorprone("com.uber.nullaway:nullaway:0.14.4")

  annotationProcessor("org.projectlombok:lombok:1.18.48")
  compileOnly("org.projectlombok:lombok:1.18.48")

  testImplementation("org.junit.jupiter:junit-jupiter-api:6.1.3")
  testImplementation("org.junit.jupiter:junit-jupiter-params:6.1.3")
  testImplementation("org.assertj:assertj-core:3.27.7")
  testRuntimeOnly("org.junit.jupiter:junit-jupiter-engine:6.1.3")
  testRuntimeOnly("org.junit.platform:junit-platform-launcher:6.1.3")

  testImplementation("org.mockito:mockito-core:5.25.0")
  testImplementation("org.mockito:mockito-junit-jupiter:5.25.0")
}

checkerFramework {
  version = "4.2.3"
  checkers =
    listOf(
      "org.checkerframework.framework.util.PurityChecker",
      "org.checkerframework.checker.calledmethods.CalledMethodsChecker",
      "org.checkerframework.checker.regex.RegexChecker",
      "org.checkerframework.checker.resourceleak.ResourceLeakChecker",
    )
  extraJavacArgs = listOf("-AcheckPurityAnnotations")
}

tasks.withType<JavaCompile>().configureEach {
  options.errorprone {
    disableAllChecks = true
    error("NullAway")
    option("NullAway:OnlyNullMarked", "true")
    option("NullAway:JSpecifyMode", "true")
  }
}

spotless {
  java {
    importOrder()
    removeUnusedImports()
    googleJavaFormat()
  }
  kotlinGradle {
    target("*.gradle.kts", "settings.gradle.kts")
    ktlint()
  }
  format("misc") {
    target("*.md", ".gitignore")
    prettier(mapOf("prettier" to "2.8.8"))
  }
  format("yaml") {
    target("**/*.yml")
    prettier(mapOf("prettier" to "2.8.8"))
      .config(mapOf("parser" to "yaml"))
  }
}

tasks.withType<Test> {
  useJUnitPlatform()
}

testlogger {
  theme = com.adarshr.gradle.testlogger.theme.ThemeType.MOCHA
}

contacts {
  addPerson("rahulsom@noreply.github.com") {
    moniker("Rahul Somasunderam")
    roles("owner")
    github("https://github.com/rahulsom")
  }
}