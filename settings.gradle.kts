pluginManagement {
    repositories {
        clear()
        mavenCentral()
        gradlePluginPortal()
    }
}

rootProject.name = "kotlin-agent-harness"

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.PREFER_SETTINGS)
    repositories {
        clear()
        mavenCentral()
    }
}
