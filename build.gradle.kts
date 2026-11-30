import com.vanniktech.maven.publish.JavaLibrary
import com.vanniktech.maven.publish.JavadocJar
import com.vanniktech.maven.publish.SonatypeHost

plugins {
    java
    idea
    id("com.vanniktech.maven.publish") version("0.28.0") // `maven-publish` doesn't support new maven central
}

version = "1.2.0"
group = "com.moulberry.mixinconstraints"

idea.module.isDownloadSources = true

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(17))
    }
}

repositories {
    mavenCentral()
    maven("https://maven.fabricmc.net/")
    maven("https://repo.spongepowered.org/maven") // provides lexforge
    maven("https://maven.neoforged.net/releases")
}

val fabric: SourceSet by sourceSets.creating {
    compileClasspath += sourceSets.main.get().output
}

val forge: SourceSet by sourceSets.creating {
    compileClasspath += sourceSets.main.get().output
}

val neoforge: SourceSet by sourceSets.creating {
    compileClasspath += sourceSets.main.get().output
}

val neoforgeV3: SourceSet by sourceSets.creating {
    compileClasspath += sourceSets.main.get().output
    compileClasspath += neoforge.output
}

val neoforgeV10: SourceSet by sourceSets.creating {
    compileClasspath += sourceSets.main.get().output
    compileClasspath += neoforge.output
}

dependencies {
    compileOnly("org.spongepowered:mixin:0.8.5")
    compileOnly("org.ow2.asm:asm-tree:9.7")
    compileOnly("org.slf4j:slf4j-api:2.0.12")
    compileOnly("org.jetbrains:annotations:24.1.0")

    "fabricImplementation"("net.fabricmc:fabric-loader:0.15.0")

    "forgeImplementation"("net.minecraftforge:fmlloader:1.20.1-47.3.27")
    "forgeImplementation"("net.minecraftforge:fmlcore:1.20.1-47.3.27")

    "neoforgeImplementation"("net.neoforged.fancymodloader:loader:3.0.13")
    "neoforgeV3Implementation"("net.neoforged.fancymodloader:loader:3.0.13")

    "neoforgeV10Implementation"("net.neoforged.fancymodloader:loader:10.0.8")
}

tasks.withType<JavaCompile>().configureEach {
    val version = if (name == "compileNeoforgeV10Java") 21 else 17

    options.release.set(version)
    javaCompiler.set(javaToolchains.compilerFor {
        languageVersion.set(JavaLanguageVersion.of(version))
    })
}

tasks.jar {
    from(fabric.output)
    from(forge.output)
    from(neoforge.output)
    from(neoforgeV3.output)
    from(neoforgeV10.output)
    manifest {
        attributes(
            "FMLModType" to "GAMELIBRARY",
            "Automatic-Module-Name" to "MixinConstraints"
        )
    }
}

tasks.register<Jar>("sourcesJar") {
    group = "build"
    archiveClassifier.set("sources")
    sourceSets.map { it.allSource }.forEach {
        from(it)
    }
}

mavenPublishing {
    configure(JavaLibrary(JavadocJar.Javadoc(), true))

    publishToMavenCentral(SonatypeHost.CENTRAL_PORTAL)

    signAllPublications()

    coordinates("com.moulberry", "mixinconstraints", version.toString())

    pom {
        name = "MixinConstraints"
        description = "Library to enable/disable mixins using annotations"
        url = "https://github.com/Moulberry/MixinConstraints"
        inceptionYear = "2024"
        packaging = "jar"

        licenses {
            license {
                name = "MIT License"
                url = "https://opensource.org/license/mit"
            }
        }

        developers {
            developer {
                name = "Moulberry"
                url = "https://github.com/Moulberry"
            }
        }

        contributors {
            contributor {
                name = "rdh"
                url = "https://github.com/rhysdh540"
            }
            contributor {
                name = "IThundxr"
                url = "https://ithundxr.dev"
            }
        }

        issueManagement {
            system = "GitHub"
            url = "https://github.com/Moulberry/MixinConstraints/issues"
        }

        scm {
            url = "https://github.com/Moulberry/MixinConstraints/"
            connection = "scm:git:git://github.com/Moulberry/MixinConstraints.git"
            developerConnection = "scm:git:ssh://git@github.com/Moulberry/MixinConstraints.git"
        }
    }
}
