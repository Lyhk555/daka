import java.io.File
import java.text.SimpleDateFormat
import java.util.Date

val APP_VERSION = "1.1.3"

plugins {
    id("com.android.application")
}

android {
    namespace = "com.ly.daka"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.ly.daka"
        minSdk = 21
        targetSdk = 37
        versionCode = 1
        versionName = APP_VERSION
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

// ===== 打包完成后自动把 APK 复制一份到 D:\LYAPP =====
androidComponents {
    onVariants { variant ->
        val variantName = variant.name
        tasks.register("exportApkToLyApp${variantName.replaceFirstChar { it.uppercase() }}") {
            group = "export"
            description = "把生成好的 APK 复制到 D:/LYAPP"
            dependsOn("assemble${variantName.replaceFirstChar { it.uppercase() }}")

            doLast {
                val outputDir = File("D:/LYAPP")
                outputDir.mkdirs()
                val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss").format(Date())
                val versionName = APP_VERSION
                val apkRoot = layout.buildDirectory.dir("outputs/apk").get().asFile

                val apkFiles = apkRoot.walkTopDown()
                    .filter { it.isFile && it.extension == "apk" }
                    .toList()

                if (apkFiles.isEmpty()) {
                    logger.lifecycle("未找到 APK 产物，可先执行 Build → Build APK(s)。")
                    return@doLast
                }

                apkFiles.forEach { apk ->
                    val targetName = "daka_v${versionName}_${timestamp}.apk"
                    val target = File(outputDir, targetName)
                    apk.copyTo(target, overwrite = true)
                    logger.lifecycle("APK 已复制到：${target.absolutePath}")
                }
            }
        }
    }
}





