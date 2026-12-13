plugins {
    id("java")
    id("application")
}

group = "com.ads.bd2"
version = "1.0.0"

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.mongodb:mongodb-driver-sync:5.2.1")
    implementation("org.apache.cassandra:java-driver-core:4.19.4")
    implementation("com.basho.riak:riak-client:2.1.1")
    implementation("org.slf4j:slf4j-simple:2.0.16")
}

application {
    mainClass = "com.ads.bd2.telemetria.Main"

    applicationDefaultJvmArgs = listOf(
        "--add-opens=java.base/java.nio=ALL-UNNAMED",
        "--add-opens=java.base/sun.nio.ch=ALL-UNNAMED"
    )
}

tasks.named<JavaExec>("run") {
    standardInput = System.`in`
}
