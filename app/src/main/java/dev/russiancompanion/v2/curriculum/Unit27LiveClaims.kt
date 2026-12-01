package dev.russiancompanion.v2.curriculum

import java.security.MessageDigest

/**
 * D75b. The live Unit 27 stress claim is recognition of attested headwords.
 * The live comprehension claim is the frozen Ivan sentence. Same-word stress
 * contrasts and the Anna sentences stay on the planted historical fixture.
 */
internal object Unit27LiveClaims {
    private const val STRESS_HASH = "1ca7b59a1c3e355791a1a45565f75fe11b8b10f68f43fb963d895ecb5d4c776f"
    private const val READING_HASH = "f288190c655d646940a9a13c574a58a82126707650cd44444d715b13b00db220"

    fun stress(capability: V2SourceCapability): Boolean =
        capability.id == "cap-obj-u27-stress" &&
            capability.supportedClaim == "participle-stress" &&
            capability.unitNumber == 27 &&
            capability.objectiveId == "obj-u27-stress" &&
            capability.sourceId == "src-enwiktionary-napisannyj-74228228" &&
            capability.sourceRevision == "74228228" &&
            capability.sourceRecordId.startsWith("napisannyj:") &&
            capability.sourceHash == STRESS_HASH &&
            sha256(capability.exactSpan) == STRESS_HASH

    fun reading(capability: V2SourceCapability): Boolean =
        capability.id == "cap-obj-u27-comprehension" &&
            capability.supportedClaim == "participle-comprehension" &&
            capability.unitNumber == 27 &&
            capability.objectiveId == "obj-u27-comprehension" &&
            capability.sourceId == "src-wikipedia-russian-grammar-1369617627" &&
            capability.sourceRevision == "1369617627" &&
            capability.sourceRecordId.startsWith("grammar:logical subject of passive clause:") &&
            capability.sourceHash == READING_HASH &&
            sha256(capability.exactSpan) == READING_HASH

    fun matches(capability: V2SourceCapability): Boolean = stress(capability) || reading(capability)

    private fun sha256(text: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(text.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }
}
