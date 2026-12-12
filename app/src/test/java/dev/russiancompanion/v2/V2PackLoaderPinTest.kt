package dev.russiancompanion.v2

import dev.russiancompanion.v2.curriculum.V2PackLoader
import dev.russiancompanion.v2.curriculum.V2Validator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Startup skips the full validator only for the packaged pack pinned in [V2PackLoader.VALIDATED_ASSET_SHA256]
 * (12/09/2026 device finding: the on-device validator left the app on "Loading curriculum"). This test is
 * what makes that pin safe: the pin must equal the packaged bytes, and those bytes must validate.
 */
class V2PackLoaderPinTest {
    private fun root() = File(if (File("app").isDirectory) "." else "..")
    private fun assetBytes() = File(root(), "app/src/main/assets/content/v2-curriculum.json").readBytes()

    @Test
    fun pinnedHashIsThePackagedAsset() {
        assertEquals(V2PackLoader.VALIDATED_ASSET_SHA256, V2PackLoader.sha256(assetBytes()))
    }

    @Test
    fun pinnedAssetPassesTheFullValidator() {
        val validation = V2Validator.validate(V2PackLoader.parse(String(assetBytes(), Charsets.UTF_8)))
        assertTrue(validation.errors.joinToString("; "), validation.ok)
    }

    @Test
    fun unpinnedBytesAreStillValidated() {
        val text = String(assetBytes(), Charsets.UTF_8)
        val broken = text.replaceFirst("\"schemaVersion\":1", "\"schemaVersion\":2")
        check(broken != text) { "schemaVersion field not found in the packaged pack" }
        assertThrows(IllegalStateException::class.java) {
            V2PackLoader.loadBytes(broken.toByteArray(Charsets.UTF_8))
        }
    }

    @Test
    fun pinnedBytesLoadWithoutRevalidating() {
        val pack = V2PackLoader.loadBytes(assetBytes())
        assertEquals(30, pack.units.size)
    }

    /** The fast startup path (no provenance records) must decode every other field exactly as the full parse does. */
    @Test
    fun runtimePackEqualsTheFullPackWithoutProvenance() {
        val bytes = assetBytes()
        val full = V2PackLoader.parse(String(bytes, Charsets.UTF_8))
        val runtime = V2PackLoader.loadBytes(bytes)
        assertTrue(runtime.provenanceRecords.isEmpty())
        assertEquals(full.copy(provenanceRecords = emptyList()), runtime)
    }

    /** The Attributions screen reads the provenance records on demand; they must match the full parse. */
    @Test
    fun onDemandProvenanceEqualsTheFullParse() {
        val bytes = assetBytes()
        val full = V2PackLoader.parse(String(bytes, Charsets.UTF_8))
        assertEquals(full.provenanceRecords, V2PackLoader.provenanceRecords(bytes))
    }

    @Test
    fun topLevelScanHandlesStringsAndNesting() {
        val text = """{ "a" : "x}\\\"]", "provenanceRecords": [ {"b": [1, {"c": "]}"}]} ], "n": -1.5e3, "t": true }"""
        assertEquals("""{"a":"x}\\\"]","n":-1.5e3,"t":true}""",
            V2PackLoader.topLevelMembers(text.toByteArray()) { it != "provenanceRecords" })
    }
}
