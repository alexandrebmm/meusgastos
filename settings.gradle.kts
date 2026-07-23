pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "MeusGastos"
include(":app")
include(":core:domain")
include(":core:data")
include(":core:ui")
include(":feature:add")
include(":feature:list")
include(":feature:details")
include(":feature:settings")
