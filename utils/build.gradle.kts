plugins {
    kotlin("jvm") version "2.2.21"
    application
}

repositories {
    mavenCentral()
}

dependencies {
    implementation("de.fabmax.kool:kool-core:0.19.0")
    implementation("org.jetbrains.kotlin:kotlin-stdlib:2.2.21")  // ← ДОБАВИТЬ
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.10.2")  // ← ДОБАВИТЬ
}

application {
    mainClass.set("MainKt")
}

tasks.withType<JavaCompile> {
    sourceCompatibility = "17"
    targetCompatibility = "17"
}

kotlin {
    jvmToolchain(17)
}