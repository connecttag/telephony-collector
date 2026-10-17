plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.jetbrains.kotlin.serialization.plugin)
    `maven-publish`
}

group = "org.connecttag.libs.kotlin"
version = "1.0.0"

android {
    namespace = "org.connecttag.services.telephony.collector"
    compileSdk = 36

    defaultConfig {
        minSdk = 24
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    publishing {
        singleVariant("release") {
            withSourcesJar()
        }
    }
}

dependencies {
    implementation(libs.androidx.ktx)
    implementation(libs.androidx.annotation.jvm)
    implementation(libs.kotlinx.serialization.json)
}

afterEvaluate {
    publishing {
        publications {
            create<MavenPublication>("release") {
                from(components["release"])
                groupId = "org.connecttag.libs.kotlin"
                artifactId = "telephony-collector"
                version = "1.0.0"

                pom {
                    name.set("ConnectTag Telephony Collector")
                    description.set("Android library for collecting SIM card details, telephony state, multi-SIM configurations, and network signal metrics")
                    url.set("https://github.com/connecttag/telephony-collector")
                    licenses {
                        license {
                            name.set("The Apache License, Version 2.0")
                            url.set("https://www.apache.org/licenses/LICENSE-2.0.txt")
                        }
                    }
                    developers {
                        developer {
                            id.set("connecttagye")
                            name.set("Connect Tag")
                            email.set("connecttagye@gmail.com")
                        }
                    }
                    scm {
                        connection.set("scm:git:https://github.com/connecttag/telephony-collector.git")
                        developerConnection.set("scm:git:ssh://git@github.com:connecttag/telephony-collector.git")
                        url.set("https://github.com/connecttag/telephony-collector/tree/main")
                    }
                }
            }
        }
    }
}
