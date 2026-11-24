// Zap of Nakamoto's design in code: its animated mark, wordmark and components (White Wallet's docs/WHITE_LABEL.md,
// "Design"). Built into the app because this brand directory has a code/ module; it may use core:brand-api and
// core:brand-ui only.
plugins {
    id("whitewallet.brand-code")
}

android {
    namespace = "io.github.zapofnakamoto.design"
    testOptions.unitTests.isIncludeAndroidResources = true
    sourceSets.getByName("test").resources.directories.add(rootProject.file("build-logic/test-resources").path)
}

dependencies {
    // Component tests on the JVM: Compose UI tests under Robolectric, as in White Wallet's modules.
    testImplementation(libs.junit4)
    testImplementation(libs.robolectric)
    testImplementation(platform(libs.compose.bom))
    testImplementation(libs.compose.ui.test.junit4)
    debugImplementation(libs.compose.ui.test.manifest)
}

tasks.withType<Test>().configureEach {
    // Robolectric reaches into JDK internals for file descriptors.
    jvmArgs("--add-exports=java.base/jdk.internal.access=ALL-UNNAMED", "--add-opens=java.base/java.io=ALL-UNNAMED")
}
