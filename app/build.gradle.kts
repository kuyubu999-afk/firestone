import java.io.File
import java.net.URL

plugins {
    id("com.android.application")
}

android {
    namespace = "com.firestone.volcanolab"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.firestone.volcanolab"
        minSdk = 23
        targetSdk = 35
        versionCode = 1
        versionName = "0.1.0"
    }
}


// Download openly licensed specimen photographs during CI build and package them
// into the APK assets so the gallery works offline after installation.
val rockPhotoDir = layout.projectDirectory.dir("src/main/assets/rocks")
tasks.register("downloadRockPhotos") {
    outputs.dir(rockPhotoDir)
    doLast {
        val photoFiles = mapOf(
            "basalt.jpg" to "https://commons.wikimedia.org/wiki/Special:FilePath/Lotterberg_basalt.jpg?width=1200",
            "pumice.jpg" to "https://commons.wikimedia.org/wiki/Special:FilePath/Pumice_%28GeoDIL_number_-_415%29.jpg?width=1200",
            "obsidian.jpg" to "https://commons.wikimedia.org/wiki/Special:FilePath/Obsidian_stone.jpg?width=1200",
            "rhyolite.jpg" to "https://commons.wikimedia.org/wiki/Special:FilePath/Rhyolite_Sample.jpg?width=1200",
            "andesite.jpg" to "https://commons.wikimedia.org/wiki/Special:FilePath/Andesite.jpg?width=1200",
            "scoria.jpg" to "https://commons.wikimedia.org/wiki/Special:FilePath/Scoria_-_Igneous_Rock.jpg?width=1200",
            "columnar-joints.jpg" to "https://commons.wikimedia.org/wiki/Special:FilePath/Columnar%20joints.jpg?width=1200"
        )
        val targetDir = rockPhotoDir.asFile
        targetDir.mkdirs()
        photoFiles.forEach { (name, address) ->
            val target = File(targetDir, name)
            val connection = URL(address).openConnection()
            connection.setRequestProperty("User-Agent", "FirestoneVolcanoLab/1.0 (educational Android app)")
            connection.connectTimeout = 20000
            connection.readTimeout = 30000
            connection.getInputStream().use { input ->
                target.outputStream().use { output -> input.copyTo(output) }
            }
            if (target.length() < 5000) {
                throw GradleException("Downloaded rock photo is unexpectedly small: $name")
            }
            println("Downloaded specimen photo: $name (${target.length()} bytes)")
        }
    }
}
tasks.named("preBuild").configure {
    dependsOn("downloadRockPhotos")
}
