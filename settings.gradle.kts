pluginManagement {
    repositories {
        gradlePluginPortal()
        google()
        mavenCentral()
        maven(url = "https://artifactory-external.vkpartner.ru/artifactory/vkid-sdk-android/")
        maven(url = "https://artifactory-external.vkpartner.ru/artifactory/maven/")
    }
}

val githubPackageUsername = providers.gradleProperty("gpr.user").orNull
    ?: System.getenv("GITHUB_USERNAME")
val githubPackageToken = providers.gradleProperty("gpr.token").orNull
    ?: System.getenv("GITHUB_TOKEN")

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()

        maven {
            url = uri("file:C:/Users/KNS/StudioProjects/flow/flow/build/repo")
        }
        maven {
            url = uri("file:C:/Users/KNS/StudioProjects/DiamondTimer/app/build/repo")
        }
        maven {
            url = uri("https://maven.pkg.github.com/anastas-makar/Flow")
            credentials {
                username = githubPackageUsername
                password = githubPackageToken
            }
            content {
                includeModule("pro.progr", "flow")
            }
        }
        maven {
            url = uri("https://maven.pkg.github.com/anastas-makar/AuthApi")
            credentials {
                username = githubPackageUsername
                password = githubPackageToken
            }
            content {
                includeModule("pro.progr", "auth-api")
            }
        }
        maven {
            url = uri("https://maven.pkg.github.com/anastas-makar/DiamondApi")
            credentials {
                username = githubPackageUsername
                password = githubPackageToken
            }
            content {
                includeModule("pro.progr", "diamond-api")
            }
        }
        maven {
            url = uri("https://maven.pkg.github.com/anastas-makar/FallingDiamonds")
            credentials {
                username = githubPackageUsername
                password = githubPackageToken
            }
            content {
                includeModule("pro.progr", "fallingdiamonds")
            }
        }
        maven {
            url = uri("https://maven.pkg.github.com/anastas-makar/AuthVk")
            credentials {
                username = githubPackageUsername
                password = githubPackageToken
            }
            content {
                includeModule("pro.progr", "auth-vk")
            }
        }
        maven {
            url = uri("https://maven.pkg.github.com/anastas-makar/OwlGame")
            credentials {
                username = githubPackageUsername
                password = githubPackageToken
            }
            content {
                includeModule("pro.progr", "owlgame")
            }
        }
        maven {
            url = uri("https://maven.pkg.github.com/anastas-makar/Todos")
            credentials {
                username = githubPackageUsername
                password = githubPackageToken
            }
            content {
                includeModule("pro.progr", "todos")
            }
        }
        maven {
            url = uri("https://maven.pkg.github.com/anastas-makar/PersonalCrypto")
            credentials {
                username = githubPackageUsername
                password = githubPackageToken
            }
            content {
                includeModule("pro.progr", "personal-crypto")
            }
        }

        maven {
            url = uri("https://maven.pkg.github.com/anastas-makar/Diagnostics")
            credentials {
                username = githubPackageUsername
                password = githubPackageToken
            }
            content {
                includeModule("pro.progr", "diagnostics")
            }
        }

        maven {
            url = uri("https://maven.pkg.github.com/anastas-makar/AuthKit")
            credentials {
                username = githubPackageUsername
                password = githubPackageToken
            }
            content {
                includeModule("pro.progr", "auth-kit")
            }
        }

        maven {
            url =
                uri("https://artifactory-external.vkpartner.ru/artifactory/vkid-sdk-android/")
        }
        maven {
            url = uri("https://artifactory-external.vkpartner.ru/artifactory/maven/")
        }
        maven {
            url =
                uri("https://artifactory-external.vkpartner.ru/artifactory/vk-id-captcha/android/")
        }
        maven(url = "https://nexus-external.vkteam.ru/repository/maven/")
        maven {
            url = uri("https://maven.pkg.github.com/anastas-makar/AuthGoogle")
            content { includeModule("pro.progr", "auth-google") }
            credentials {
                username = providers.gradleProperty("gpr.user").orElse(System.getenv("GITHUB_USERNAME") ?: "").get()
                password = providers.gradleProperty("gpr.token").orElse(System.getenv("GITHUB_TOKEN") ?: "").get()
            }
        }
    }
}

rootProject.name = "Save An Owl"
include(":app")
 
