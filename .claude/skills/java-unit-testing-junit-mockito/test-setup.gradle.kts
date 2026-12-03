// Test setup for a Java module, Gradle Kotlin DSL. Merge into the module's build.gradle.kts.
// mockitoAgent attaches Mockito as -javaagent. Adapted from Mockito's docs: a CommandLineArgumentProvider
// resolves the jar path lazily and keeps the absolute path out of the build-cache key.

val mockitoVersion = "5.25.0"

val mockitoAgent = configurations.create("mockitoAgent")

dependencies {
    testImplementation(platform("org.junit:junit-bom:6.1.3"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    testImplementation("org.mockito:mockito-core:$mockitoVersion")
    testImplementation("org.mockito:mockito-junit-jupiter:$mockitoVersion")
    testImplementation("org.assertj:assertj-core:3.27.7")
    mockitoAgent("org.mockito:mockito-core:$mockitoVersion") { isTransitive = false }
}

abstract class MockitoAgentProvider : CommandLineArgumentProvider {
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val agentJar: ConfigurableFileCollection

    override fun asArguments(): Iterable<String> = listOf("-javaagent:${agentJar.asPath}")
}

tasks.test {
    useJUnitPlatform()
    jvmArgumentProviders.add(objects.newInstance<MockitoAgentProvider>().apply { agentJar.from(mockitoAgent) })
}
