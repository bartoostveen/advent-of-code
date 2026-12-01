plugins {
    alias(libs.plugins.kotlin.jvm)
}

kotlin {
    jvmToolchain(libs.versions.jvm.get().toInt())
    compilerOptions {
        freeCompilerArgs.addAll(
            "-XXLanguage:+NameBasedDestructuring"
        )
    }
}
