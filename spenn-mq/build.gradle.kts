plugins {
    id("no.nav.sykepenger.deployable")
}

sykepengerDeployable {
    mainClass = "no.nav.helse.spenn.oppdrag.ApplicationKt"
    imageName = "helse-spenn-mq"
}

dependencies {
    api(libs.jackson.dataformat.xml)

    implementation(libs.rapids.and.rivers)

    implementation(libs.ibm.mq.allclient) {
        exclude("com.fasterxml.jackson.core", "jackson-core")
        exclude("com.fasterxml.jackson.core", "jackson-annotations")
        exclude("com.fasterxml.jackson.core", "jackson-databind")
    }

    testImplementation(libs.tbd.libs.rapids.and.rivers.test)
    testImplementation(libs.mockk)
    testImplementation(libs.apache.artemis) {
        /* this is a shaded jar that creates conflicts on classpath, see:
            https://github.com/apache/activemq-artemis/blob/181743f3023443d9ea551164b9bbc5d366a3e38f/docs/user-manual/en/client-classpath.md
         */
        exclude("org.apache.activemq", "artemis-jms-client-all")
        exclude("javax.xml.bind", "jaxb-api")
        exclude("com.sun.xml.bind", "jaxb-impl")
        exclude("com.sun.xml.bind", "jaxb-jxc")
    }

    // Transitive sårbarheter fra apache-artemis 2.57.0. Fjern når apache-artemis drar inn
    // jolokia >= 2.6.2, zookeeper >= 3.9.5 og log4j-api >= 2.25.5 selv.
    testImplementation(platform("org.jolokia:jolokia-bom:2.6.5")) // CVE-2026-84218
    testImplementation(platform("org.apache.logging.log4j:log4j-bom:2.26.1")) // CVE-2026-49844
    constraints {
        testImplementation("org.apache.zookeeper:zookeeper:3.9.7") { because("CVE-2025-58457, CVE-2026-24281, CVE-2026-24308") }
        testImplementation("org.apache.zookeeper:zookeeper-jute:3.9.7") { because("Samme versjon som zookeeper") }
    }
}
