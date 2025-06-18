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

nukkit {
    main = "it.bitrule.chorpi.support.ChorpiPlugin"
    api = listOf("2.0.0")
    version = "${project.version}"
    authors = listOf("bitrule")
    description = "${findProperty("plugin-description")}"
    name = "${findProperty("plugin-name")}"

    softDepend = listOf("Chorpi")
}