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

include(":core:model")
include(":core:database")
include(":core:network")
include(":core:data")
include(":core:ui")

include(":feature:add")
include(":feature:list")
include(":feature:details")
include(":feature:settings")
