plugins {
    kotlin("jvm")
    kotlin("plugin.serialization")
}

dependencies {
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.kotlinx.coroutines)

    implementation("org.jetbrains.exposed:exposed-core:1.6.2")
    implementation("org.jetbrains.exposed:exposed-dao:1.6.2")
    implementation("org.jetbrains.exposed:exposed-jdbc:1.6.2")

    testImplementation(kotlin("test"))
    testImplementation(libs.kotlinx.coroutines.test)
}

tasks.test {
    useJUnitPlatform()
}
