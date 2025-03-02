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

apply<ASpotlessPlugin>()
apply<PublishPlugin>()
apply<CommonPlugin>()
apply(plugin = "java")

repositories {
    mavenLocal()
}

dependencies {
    compileOnly(files("lib/powernukkitx.jar"))

    compileOnly(libs.annotations.get())

    compileOnly(libs.commandapiNukkit.get())
    compileOnly(libs.stray.common.get())
    compileOnly(libs.stray.utils.get())

    compileOnly(libs.miwiklark.get())
    compileOnly(libs.gson.get())
    compileOnly(libs.menuapi.get())
    compileOnly(libs.chorpi.get())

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
    main = "it.bitrule.chorpi.support.ChorpiPlugin"
    api = listOf("1.0.0")
    version = "${project.version}"
    authors = listOf("bitrule")
    description = "${findProperty("plugin-description")}"
    name = "${findProperty("plugin-name")}"

    softDepend = listOf("Chorpi", "MenuAPI")
}