pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        // Mirror resmi Maven Central milik Google lebih dulu: repo.maven.apache.org
        // berulang kali membalas 429 di CI (mis. nativeruntime-dist-compat).
        maven { url = uri("https://maven-central.storage-download.googleapis.com/maven2") }
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        // Mirror resmi Maven Central milik Google lebih dulu: repo.maven.apache.org
        // berulang kali membalas 429 di CI (mis. nativeruntime-dist-compat).
        maven { url = uri("https://maven-central.storage-download.googleapis.com/maven2") }
        mavenCentral()
    }
}

rootProject.name = "PAKAR"
include(":app")
