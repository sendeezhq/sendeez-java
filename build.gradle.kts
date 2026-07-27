plugins {
    `java-library`
    id("com.vanniktech.maven.publish") version "0.37.0"
}

group = "io.github.sendeezhq"
version = "0.1.0"

repositories {
    mavenCentral()
}

dependencies {
    implementation("com.google.code.gson:gson:2.11.0")

    testImplementation(platform("org.junit:junit-bom:5.11.3"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.withType<JavaCompile> {
    options.release.set(17)
}

tasks.test {
    useJUnitPlatform()
}

mavenPublishing {
    publishToMavenCentral(automaticRelease = true)
    // Only sign when a key is actually configured (real Maven Central publish jobs).
    // Without this, `publishToMavenLocal` fails everywhere else — e.g. CI's sdk-kotlin
    // job, which needs this artifact in mavenLocal until it's really on Maven Central.
    if (project.hasProperty("signingInMemoryKey")) {
        signAllPublications()
    }

    coordinates("io.github.sendeezhq", "sendeez", version.toString())

    pom {
        name.set("sendeez")
        description.set("Java SDK for the Sendeez transactional email API.")
        inceptionYear.set("2026")
        url.set("https://github.com/sendeezhq/sendeez-java")

        licenses {
            license {
                name.set("MIT License")
                url.set("https://github.com/sendeezhq/sendeez-java/blob/main/LICENSE")
                distribution.set("https://github.com/sendeezhq/sendeez-java/blob/main/LICENSE")
            }
        }

        developers {
            developer {
                id.set("sendeez")
                name.set("Sendeez")
                url.set("https://github.com/sendeezhq")
            }
        }

        scm {
            url.set("https://github.com/sendeezhq/sendeez-java")
            connection.set("scm:git:git://github.com/sendeezhq/sendeez-java.git")
            developerConnection.set("scm:git:ssh://git@github.com/sendeezhq/sendeez-java.git")
        }
    }
}
