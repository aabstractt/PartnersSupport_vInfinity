import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar
import it.bitrule.plorex.script.ASpotlessPlugin
import it.bitrule.plorex.script.CommonPlugin
import it.bitrule.plorex.script.PublishPlugin
import java.util.*

plugins {
    id("java")
    id("maven-publish")
    alias(libs.plugins.shadow)
    alias(libs.plugins.nukkitPluginYAML)
}

group = "it.bitrule.phoenix"
version = findProperty("release") as String

apply<ASpotlessPlugin>()
apply<PublishPlugin>()
apply<CommonPlugin>()
apply(plugin = "java")

repositories {
    mavenLocal()
    maven("https://repo.unnamed.team/repository/unnamed-public/")
}

dependencies {
    compileOnly(libs.annotations.get())
    compileOnly(libs.powernukkitx.get())
    compileOnly(libs.cyrusServer.get())
    compileOnly(libs.cyrusShared.get())
    compileOnly(libs.mongodb.get())
    implementation("team.unnamed:inject:2.0.0")

    compileOnly(libs.lombok.get())
    annotationProcessor(libs.lombok.get())

    testCompileOnly(libs.lombok.get())
    testAnnotationProcessor(libs.lombok.get())
}

tasks {
    named("build") {
        dependsOn(named("spotlessApply"))
    }

    withType<ShadowJar> {
        archiveFileName.set("${rootProject.name}-$version.jar")
    }
}

var targetJavaVersion = 17
tasks.withType(JavaCompile::class.java) {
    sourceCompatibility = JavaVersion.VERSION_17.toString()
    targetCompatibility = JavaVersion.VERSION_17.toString()
    options.encoding = "UTF-8"

    if (targetJavaVersion >= 10 || JavaVersion.current().isJava10Compatible) {
        options.release.set(targetJavaVersion)
    }
}

java {
    val javaVersion = JavaVersion.toVersion(targetJavaVersion)
    if (JavaVersion.current() < javaVersion) {
        toolchain {
            languageVersion.set(JavaLanguageVersion.of(targetJavaVersion));
        }
    }
}

nukkit {
    main = "it.bitrule.phoenix.Phoenix"
    api = listOf("1.0.0")
    version = "${project.version}"
    authors = listOf("bitrule")
    description = "${findProperty("plugin-description")}"
    name = "${findProperty("plugin-name")}"

    softDepend = listOf("Cyrus")
}