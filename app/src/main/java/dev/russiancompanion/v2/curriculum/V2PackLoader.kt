package dev.russiancompanion.v2.curriculum

import android.content.Context
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.*
import java.security.MessageDigest

internal object V2PackLoader {
    const val ASSET = "content/v2-curriculum.json"

    private val json = Json {
        ignoreUnknownKeys = false
        explicitNulls = true
    }

    fun readAsset(context: Context): String? {
        return try {
            context.assets.open(ASSET).bufferedReader().use { it.readText() }
        } catch (_: Exception) {
            null
        }
    }

    fun parse(text: String): V2CurriculumPack =
        json.decodeFromJsonElement(V2CurriculumPack.serializer(), expandedDocument(text))

    /** Expand storage references before strict model decoding; retain legacy inline packs. */
    internal fun expandedDocument(text: String): JsonObject = expandedDocument(json.parseToJsonElement(text))

    private fun expandedDocument(document: JsonElement): JsonObject {
        require(document is JsonObject) { "The curriculum must be an object" }
        val poolValue = document["sourceTextPool"]
        require(poolValue == null || poolValue is JsonObject) { "sourceTextPool must be an object" }
        val pool = poolValue as? JsonObject ?: JsonObject(emptyMap())
        val spans = pool.mapValues { (key, value) ->
            require(key.matches(Regex("[0-9a-f]{64}")) && value is JsonPrimitive && value.isString) {
                "Invalid source-pool entry"
            }
            val original = (value as JsonPrimitive).content
            val digest = MessageDigest.getInstance("SHA-256").digest(original.toByteArray(Charsets.UTF_8))
                .joinToString("") { "%02x".format(it) }
            require(digest == key) { "Source pool hash mismatch" }
            original
        }
        val used = mutableSetOf<String>()
        val records = document["provenanceRecords"]
        require(records is JsonArray) { "Provenance records must be an array" }
        val expanded = JsonArray(records.map { value ->
            require(value is JsonObject) { "A provenance record must be an object" }
            val reference = value["originalSourceTextRef"]
            if (reference == null) value else {
                require(reference is JsonPrimitive && reference.isString && "originalSourceText" !in value) {
                    "Invalid source-text reference"
                }
                val key = (reference as JsonPrimitive).content
                val recordHash = value["sourceHash"]
                require(recordHash is JsonPrimitive && recordHash.isString && recordHash.content == key) {
                    "Record source hash does not bind its reference"
                }
                val original = spans[key] ?: throw IllegalArgumentException("Missing source-pool entry")
                used += key
                JsonObject((value - "originalSourceTextRef") + ("originalSourceText" to JsonPrimitive(original)))
            }
        })
        require(used == spans.keys) { "Unreferenced source-pool entry" }
        return JsonObject((document - "sourceTextPool") + ("provenanceRecords" to expanded))
    }

    /**
     * SHA-256 of the packaged [ASSET] that passed [V2Validator] in CI. V2PackLoaderPinTest keeps it equal to the
     * asset and checks that the asset validates, so any content change must re-pin it.
     *
     * Startup skips the full validator for this exact asset. On a phone the validator ran out of memory (its
     * whole-pack canonical digest needs well over 256 MB) or took minutes on a debug build, which left the app on
     * "Loading curriculum" (device finding, 12/09/2026). Any other bytes are still validated before use.
     */
    const val VALIDATED_ASSET_SHA256 = "28f29c4c01da5bbdddc2307b4fc8bb7f09d0cb4454cd4c179c5dfd10cfd8f088"

    fun readAssetBytes(context: Context): ByteArray? {
        return try {
            context.assets.open(ASSET).use { it.readBytes() }
        } catch (_: Exception) {
            null
        }
    }

    fun sha256(bytes: ByteArray): String =
        MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }

    fun load(context: Context): V2CurriculumPack {
        val bytes = readAssetBytes(context) ?: error("The v2 curriculum pack is missing")
        return loadBytes(bytes)
    }

    /**
     * The pinned asset loads on the fast path: [parseRuntime] leaves out the provenance records and the source-text
     * pool, which are about 26 MB of the 31 MB pack and which no study screen reads, and decodes the rest straight
     * from text without building a JSON tree. Any other bytes still get the full parse and the full validator.
     */
    internal fun loadBytes(bytes: ByteArray, validated: String = VALIDATED_ASSET_SHA256): V2CurriculumPack {
        if (sha256(bytes) == validated) return parseRuntime(bytes)
        val pack = parse(String(bytes, Charsets.UTF_8))
        val validation = V2Validator.validate(pack)
        if (!validation.ok) error(validation.errors.joinToString("; "))
        return pack
    }

    /** Top-level members the study screens never read; only the Attributions screen needs the provenance records. */
    internal val RUNTIME_OMITTED_MEMBERS = setOf("provenanceRecords", "sourceTextPool")

    /** The pack without [RUNTIME_OMITTED_MEMBERS]; equal to [parse] with an empty provenanceRecords list. */
    internal fun parseRuntime(bytes: ByteArray): V2CurriculumPack =
        json.decodeFromString(V2CurriculumPack.serializer(), topLevelMembers(bytes) { it !in RUNTIME_OMITTED_MEMBERS })

    /** The full provenance records (source texts expanded from the pool), read on demand for the Attributions screen. */
    internal fun provenanceRecords(bytes: ByteArray): List<V2ProvenanceRecord> {
        val expanded = expandedDocument(json.parseToJsonElement(topLevelMembers(bytes) { it in RUNTIME_OMITTED_MEMBERS }))
        return json.decodeFromJsonElement(ListSerializer(V2ProvenanceRecord.serializer()), expanded.getValue("provenanceRecords"))
    }

    fun provenanceRecords(context: Context): List<V2ProvenanceRecord> =
        provenanceRecords(readAssetBytes(context) ?: error("The v2 curriculum pack is missing"))

    /**
     * Copies the top-level members of a JSON object whose names pass [keep] into a new object, without parsing the
     * values. The scan only tracks strings and nesting, so it is linear in the size of the pack.
     */
    internal fun topLevelMembers(bytes: ByteArray, keep: (String) -> Boolean): String {
        val out = java.io.ByteArrayOutputStream(bytes.size)
        var i = skipSpace(bytes, 0)
        require(i < bytes.size && bytes[i] == '{'.code.toByte()) { "The curriculum must be an object" }
        out.write('{'.code)
        i = skipSpace(bytes, i + 1)
        var first = true
        while (i < bytes.size && bytes[i] != '}'.code.toByte()) {
            require(bytes[i] == '"'.code.toByte()) { "Expected a member name" }
            val nameEnd = skipString(bytes, i)
            val name = String(bytes, i + 1, nameEnd - i - 2, Charsets.UTF_8)
            var j = skipSpace(bytes, nameEnd)
            require(j < bytes.size && bytes[j] == ':'.code.toByte()) { "Expected a colon" }
            j = skipSpace(bytes, j + 1)
            val valueEnd = skipValue(bytes, j)
            if (keep(name)) {
                if (!first) out.write(','.code)
                out.write(bytes, i, nameEnd - i)
                out.write(':'.code)
                out.write(bytes, j, valueEnd - j)
                first = false
            }
            i = skipSpace(bytes, valueEnd)
            if (i < bytes.size && bytes[i] == ','.code.toByte()) i = skipSpace(bytes, i + 1)
        }
        require(i < bytes.size) { "The curriculum object is not closed" }
        out.write('}'.code)
        return out.toString(Charsets.UTF_8.name())
    }

    private fun skipSpace(b: ByteArray, start: Int): Int {
        var i = start
        while (i < b.size && (b[i] == ' '.code.toByte() || b[i] == '\n'.code.toByte() || b[i] == '\r'.code.toByte() || b[i] == '\t'.code.toByte())) i++
        return i
    }

    /** Index just past the string that opens at [start]. */
    private fun skipString(b: ByteArray, start: Int): Int {
        var i = start + 1
        while (i < b.size) {
            when (b[i]) {
                '\\'.code.toByte() -> i += 2
                '"'.code.toByte() -> return i + 1
                else -> i++
            }
        }
        throw IllegalArgumentException("Unterminated string")
    }

    /** Index just past the value that starts at [start]. */
    private fun skipValue(b: ByteArray, start: Int): Int {
        require(start < b.size) { "Missing value" }
        return when (b[start]) {
            '"'.code.toByte() -> skipString(b, start)
            '{'.code.toByte(), '['.code.toByte() -> {
                var depth = 0
                var i = start
                while (i < b.size) {
                    when (b[i]) {
                        '"'.code.toByte() -> { i = skipString(b, i); continue }
                        '{'.code.toByte(), '['.code.toByte() -> depth++
                        '}'.code.toByte(), ']'.code.toByte() -> { depth--; if (depth == 0) return i + 1 }
                    }
                    i++
                }
                throw IllegalArgumentException("Unterminated value")
            }
            else -> {
                var i = start
                while (i < b.size && b[i] != ','.code.toByte() && b[i] != '}'.code.toByte() && b[i] != ']'.code.toByte() &&
                    b[i] != ' '.code.toByte() && b[i] != '\n'.code.toByte() && b[i] != '\r'.code.toByte() && b[i] != '\t'.code.toByte()) i++
                i
            }
        }
    }
}
