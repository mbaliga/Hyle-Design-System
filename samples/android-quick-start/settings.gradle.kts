pluginManagement { repositories { google(); mavenCentral(); gradlePluginPortal() } }
dependencyResolutionManagement { repositories { google(); mavenCentral() } }
rootProject.name = "quick-start"
includeBuild(providers.gradleProperty("hyle").getOrElse("Hyle-Design-System"))
