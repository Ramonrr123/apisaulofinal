plugins {
    kotlin("jvm") version "1.9.23"
    application
    // Adicione esta linha para o plugin de serialização
    id("org.jetbrains.kotlin.plugin.serialization") version "1.9.23"
}

group = "br.com.api.ramon"
version = "0.0.1"

application {
    mainClass.set("br.com.api.ramon.ApplicationKt")
}

repositories {
    mavenCentral()
}

dependencies {
    // Dependências do Ktor com a versão padronizada
    implementation("io.ktor:ktor-server-core:2.3.10")
    implementation("io.ktor:ktor-server-content-negotiation:2.3.10")
    implementation("io.ktor:ktor-serialization-kotlinx-json:2.3.10")
    implementation("io.ktor:ktor-server-netty:2.3.10")
    implementation("ch.qos.logback:logback-classic:1.5.7")
    implementation("org.postgresql:postgresql:42.7.3")
    implementation("com.zaxxer:HikariCP:5.1.0")
    implementation("org.postgresql:postgresql:42.7.3")
    implementation("io.ktor:ktor-server-status-pages:2.3.10")

    // Adicione a dependência da biblioteca de serialização
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.6.0")
}

tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile>().configureEach {
    kotlinOptions {
        jvmTarget = "21"
    }
}
