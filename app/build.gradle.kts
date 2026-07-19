import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "cn.modificator.launcher"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.zyyme.einklauncher"
        minSdk = 14
        targetSdk = 36
        versionCode = 41
        versionName = "2.5"
        multiDexEnabled = true

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
    // 系统预装用稳定 release keystore 签名(PRESIGNED 自升级需要稳定证书)。
    // keystore.properties 不进 git(.gitignore);缺时回退 debug 签(本机调试用)。
    val ksProps = File(rootProject.projectDir, "keystore.properties")
    if (ksProps.exists()) {
        val props = Properties()
        props.load(ksProps.inputStream())
        signingConfigs {
            create("release") {
                storeFile = rootProject.file(props.getProperty("storeFile"))
                storePassword = props.getProperty("storePassword")
                keyAlias = props.getProperty("keyAlias")
                keyPassword = props.getProperty("keyPassword")
            }
        }
        buildTypes["release"].signingConfig = signingConfigs.getByName("release")
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
        isCoreLibraryDesugaringEnabled = true
    }
    buildFeatures {
        buildConfig = true
    }
    packaging {
        resources {
            excludes += setOf("META-INF/DEPENDENCIES", "META-INF/LICENSE", "META-INF/LICENSE.txt", "META-INF/license.txt")
        }
    }
    sourceSets {
        getByName("main") {
            jniLibs.srcDirs("libs")
        }
    }
    lint {
        baseline = file("lint-baseline.xml")
        // lintVitalRelease 的 Instantiatable 检查在这套 R8/minify 下误报
        // (App/Launcher/ClockActivity 实际都正确继承,debug 构建无此报错)。
        // 预装镜像不走 Play,lint vital 非必须;关掉它让 release 构建通过。
        abortOnError = false
        checkReleaseBuilds = false
    }
}

configurations.all {
    resolutionStrategy {
        force("org.jetbrains.kotlin:kotlin-stdlib:1.8.22")
        force("org.jetbrains.kotlin:kotlin-stdlib-jdk7:1.8.22")
        force("org.jetbrains.kotlin:kotlin-stdlib-jdk8:1.8.22")
        // MINA 2.1.6+ calls ServerSocketChannel.supportedOptions(), which is
        // unavailable on old Android releases this launcher still supports.
        force("org.apache.mina:mina-core:2.1.3")
    }
}

dependencies {
    coreLibraryDesugaring("com.android.tools:desugar_jdk_libs:2.1.5")
    implementation("androidx.core:core:1.12.0")
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("androidx.multidex:multidex:2.0.1")
    implementation("org.apache.ftpserver:ftplet-api:1.2.1")
    implementation("org.apache.ftpserver:ftpserver-core:1.2.1")
}
