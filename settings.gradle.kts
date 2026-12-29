rootProject.name = "kotlin-compiler-server"
include(":executors")
include(":indexation")
include(":common")
include(":dependencies")

pluginManagement {
    repositories {
        gradlePluginPortal()
        mavenCentral()
        maven("https://packages.jetbrains.team/maven/p/kt/bootstrap")
    }
}