plugins {
    id("geyser.publish-conventions")
    id("io.freefair.lombok")
}

dependencies {
    api(libs.bundles.protocol) {
        exclude("com.fasterxml.jackson.core", "jackson-annotations")
    }

    api("com.netease.mc:authlib-test:1.2")
    api("org.msgpack:msgpack:0.6.12")
    api("com.zaxxer:HikariCP:4.0.3")
    api("redis.clients:jedis:4.4.8")
    implementation("org.mariadb.jdbc:mariadb-java-client:3.4.1")

    implementation(libs.netty.handler)

    testImplementation(platform("org.junit:junit-bom:6.0.0"))
    testImplementation(libs.junit)
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}
