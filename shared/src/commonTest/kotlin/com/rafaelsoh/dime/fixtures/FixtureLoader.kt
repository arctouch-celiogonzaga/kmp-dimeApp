package com.rafaelsoh.dime.fixtures

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import okio.FileSystem
import okio.Path
import okio.Path.Companion.toPath

/** One characterization case, in the format `kmp-migration.mdc` section 4 requires. */
@Serializable
data class Fixture(
    val description: String,
    val context: JsonObject,
    val input: JsonElement,
    val expected: JsonElement,
)

/** Set by `shared/build.gradle.kts` for host and simulator tests. */
internal expect fun fixturesDirectory(): String?

object FixtureLoader {
    private val json = Json { ignoreUnknownKeys = false }

    private val root: Path
        get() =
            checkNotNull(fixturesDirectory()) {
                "DIME_FIXTURES_DIR is not set; run tests through Gradle"
            }.toPath()

    /** All fixtures in `fixtures/<area>/`, sorted by file name so runs are deterministic. */
    fun load(area: String): List<Pair<String, Fixture>> {
        val directory = root / area
        return FileSystem.SYSTEM
            .list(directory)
            .filter { it.name.endsWith(".json") }
            .sortedBy { it.name }
            .map { path -> path.name to json.decodeFromString(Fixture.serializer(), FileSystem.SYSTEM.read(path) { readUtf8() }) }
    }
}
