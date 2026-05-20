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
        maven { url "https://jitpack.io" }
    }
}

rootProject.name = "MeshMessenger"

// App module
include ':app'

// Core modules
include ':core:common'
include ':core:crypto'
include ':core:datastore'

// Feature modules
include ':feature:auth'
include ':feature:chat'
include ':feature:mesh'

// Data and Domain layers (for Clean Architecture)
include ':data'
include ':domain'
