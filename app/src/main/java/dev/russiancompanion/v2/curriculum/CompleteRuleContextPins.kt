package dev.russiancompanion.v2.curriculum

import java.security.MessageDigest

/** Curated context and tuple identities, pending semantic audit; no acceptance token. */
internal object CompleteRuleContextPins {
    private val hashes = mapOf(
        "ca-rule-context:u8-g-availability-0:existence-v1" to "07d1f7bf3fb2cc4b57286264f39c4a3da3258faa97057b87d9a59fa37cfe0a4b",
        "ca-rule-context:u8-i-availability-1:existence-v1" to "85ceb5fd845fd3d6c2803262f1ebbc7a5ea314accc4b257d1a3fff5853896732",
        "ca-rule-context:u8-i-availability-2:existence-v1" to "bfcf99be6b0e7228c5ea9607a6de772dc56e75ea8362ce5e101bb99fb3dc5664",
        "ca-rule-context:u8-i-availability-3:existence-v1" to "f40fc9faaa639adf3f28daa857d4cab7ad324232d3ab97f8c8153d8616765685",
        "ca-rule-context:u8-g-availability-0" to "fa53f98f2d74dc44f211c909b07e3ee46e9ce5b0b529f0f56cc0beb268970261",
        "ca-rule-context:u8-i-availability-1" to "3cb45ff87a2adfe6f189d6c615bd3158668075ed3af88bbd698163fed13dbe3f",
        "ca-rule-context:u8-i-availability-2" to "ff28331b1cc3029985fc4fb8e7ca84360912721429255ec9928c8b3b0473f2ad",
        "ca-rule-context:u8-i-availability-3" to "a5b879fea6188ac65b04a9c9eaf1c982679ac5487e60ea64bbd50d02cf3b2774",
        "ca-rule-context:u10-g-have-0" to "491543136e5d0103914655386150d3d8968ef58b0be8ad34ea1cf897022fd1ea",
        "ca-rule-context:u10-i-have-1" to "aff63f798517e16a0cb8f10d7aa60a1ba0c8c945251984f0a7e815a4ab0aff97",
        "ca-rule-context:u10-i-have-2" to "125f6734d187e827eaee0f761146d8f7d56f723213c353bc5dcbafd148df1082",
        "ca-rule-context:u10-i-have-3" to "c827f5469086714a3fdca1cda20e0845668c79b5d368bf45b9a2094f2fdb839f",
        "ca-rule-context:u10-i-have-4" to "d63695e270374d69b2ab7b22e2d7e10c514a68a7430f610a22d99ab16712d0b8",
        "ca-rule-context:u10-g-absence-0" to "9dcbfc14ca484a1971e3043597b9cbba31fa653fd0bf9b703edf201bd63ce66f",
        "ca-rule-context:u10-i-absence-1" to "b8d9bca0cf40ae4e8d7610a43c514c9fbe25a6b876729b74de4375f33a593b00",
        "ca-rule-context:u10-i-absence-2" to "f71fdb0cf1147171f2def872d028382337d74641aa2f94a4b20d0cb781bc51fc",
        "ca-rule-context:u10-i-absence-3" to "aff63f798517e16a0cb8f10d7aa60a1ba0c8c945251984f0a7e815a4ab0aff97",
        "ca-rule-context:u10-i-absence-4" to "d63695e270374d69b2ab7b22e2d7e10c514a68a7430f610a22d99ab16712d0b8",
        // T15h (owner decision D25i): the possession counterexample with the frozen cue at personal-pronouns-3598527.txt:28.
        "ca-rule-context:u10-i-absence-5" to "6249ce8eda477dec708c73da288e237a325f093063d2c0e8590d040fefdcca59",
        "ca-rule-context:u9-g-quantity-0" to "ab01f9e22cd568a180d5f433b6445f4379bdb052b0095701a0f8371fb7b4665a",
        "ca-rule-context:u9-i-quantity-1" to "d7fb2d3ee1075d7dcd2f08704e83c8b38f6aa9ce5a829f2b0316b92fb657f690",
        "ca-rule-context:u9-i-quantity-2" to "4c7a0cc8ef8593c47555c350c46289dfec00a23853e8a1db1c5b61ba36568280",
        "ca-rule-context:u9-i-quantity-3" to "12ec03047cd976cdb3c6669b82e0dd04a6fd80aa0b408d3b9e5ad3194a68c82e",
        "ca-rule-context:u9-i-quantity-4" to "c6ba353fe2d21c6f2ffc6bf5b1859f236b0d0e45486c6c2a422530858327e61f",
        "ca-rule-context:u9-i-quantity-5" to "5ce51dde3f3e428ef1d697cd1603f8faf28ba05f406f91c46c656debfd210707",
        "ca-rule-context:u9-i-quantity-6" to "79329167565dcbb23404ccef54603e30f3e8f5fcff3272b77711da4fe22b1c03",
        "ca-rule-context:u9-i-quantity-7" to "d47c4cb2b1cb8ec3eb22f758df601e0989ff2f12692c982358f8593ef1c08e0c",
        "ca-rule-context:u9-i-quantity-8" to "61b4c87827f1a7396c6f8fb99109088e6df85ce3a8ad363c7b3d87cefe01ac34",
        "ca-rule-context:u9-i-quantity-9" to "4381b1e305641449e427937df95d0e97fb57fa537f894de2cc314e13b2b8a6c4",
        "ca-rule-context:u9-g-pattern-0" to "c65945fcaf9bb61dde4ffeff25c87a54380af8d3a876995f07dda8daa2c1ebb1",
        "ca-rule-context:u9-i-pattern-1" to "37a5960aee6cedbaf64ebeefdc141efd0709a5fd9421d6ca805411bb752ccc2b",
        "ca-rule-context:u9-i-pattern-2" to "40b9b54ba28f25c4d392169d54316bbed09497a217b7a3b3bdeb1e968bf73358",
        // T15d, owner direction 11/16/2026: re-pinned because the cue is now the frozen five-years example at
        // numbers-4371358.txt:121, so this check no longer repeats u9-i-quantity-4; answer and distractors unchanged.
        "ca-rule-context:u9-i-pattern-3" to "4868dc23d9e0eb24c0e09696e6e002bc2a1c73c36536a272f279437626467311",
        "ca-rule-context:u9-i-pattern-4" to "8d56873c882a2014e2dcf857c9562428754d792439c78a44ad661009309fa5cf",
        "ca-rule-context:u29-i-active-2" to "95d18c3e8285debf878068b03f7d3429ef4cb0f537d062dfe3ab1a2f9f83bf99",
        "ca-rule-context:u29-g-adjective-form-0" to "e0cf5eb7be494b7ce79111cf1675317ddfe1b91e1739eb00c0f5ea01af8b8efd",
        "ca-rule-context:u29-i-adjective-form-1" to "924786f1419be0c9e7cb535401cb3e436131c828ce2d8fa23936b311d1a232c6",
        "ca-rule-context:u29-i-adjective-form-2" to "3bc652e6baa33cec41c1601054f3e2cc687acd069c841bfdd6550b87c1293dac",
        "ca-rule-context:u29-g-short-agreement-m" to "9d0751422e85c5756cdad2f417758817492117f7e5fea719be22d6fdcf27edec",
        "ca-rule-context:u29-g-short-agreement-n" to "29b6ccb9736e8cbc111fe3631bcef9b095594fa526e16a71c0c619ff09d6c452",
        "ca-rule-context:u29-i-short-agreement-f" to "1d3e78947dcd18ec35de56ea459f502f4a5f0f1b1c9fea03ef8f0c03a2d1603b",
        "ca-rule-context:u29-i-short-agreement-n" to "f53fd1a191feee4a5d80cd25ff8523396ddb6fd8b1943b3688c0d3eaa80e38b0",
        "ca-rule-context:u29-i-short-agreement-pl" to "c12b628c66f89e8eb380eed40645ed9b2f38da40af1297e3a5e1040167f04656",
        "ca-rule-context:u29-g-adjective-function-p" to "75745398f43c89528a63cdda02e51c3e205499761f34e60f10ce80aebb5bb103",
        "ca-rule-context:u29-g-adjective-function-a" to "edb38fef41c45fa4670017d59b638788840d16effb462d12a1606b6f00d72e71",
        "ca-rule-context:u29-i-adjective-function-p" to "54aefc16d00f1d02086708f5c4179c0dc32246995112091d15e5f2949a147df8",
        "ca-rule-context:u29-i-adjective-function-a" to "7911da4d3d2801aff276a748857ad36f62c908688c7acfadda1d3e3f9eb4100b",
        "ca-rule-context:u30-g-native-name-a" to "e3f425a75d361194640545a2d9bb8953bb1210a7a83f4f1bfd5478d616764b15",
        "ca-rule-context:u30-i-native-name-b" to "dad717a9bd2e922ec1928722809889c70ddaa13c8eb592374fa309ccdbd29599",
        "ca-rule-context:u30-i-native-name-v" to "3aa25a0c838ae473dab41d3b342356c8954d3451f936d08b9037da28a0cd42be",
        "ca-rule-context:u30-g-initialism-use" to "e81c42ab58a78291c231a2a16d85653cb2b007c677d52359ca7acab5286f6fc9",
        "ca-rule-context:u30-i-initialism-ussr" to "086cd55cb22cf71d9b3d76b3c14ed7c38374bb9e234aceede9bd49db1423099f",
        "ca-rule-context:u30-i-initialism-usa" to "faa37cf30839ed5b0dad01b7236b594872d6acd39fd6a48bc322ef55bab8062c",
        "ca-rule-context:u20-g-direction-library" to "20318815ccc53ea3827c22b879ba561a400c6d470160e70c23f2935d3c80a7c3",
        "ca-rule-context:u20-g-direction-ability" to "b081223fabe312ca1ad0f26cdf46d476a7359e97d1bb72ee0a21065d72035148",
        "ca-rule-context:u20-i-direction-birds" to "8b8356a976ddcad2ce84b5c83d03b22a94e342c9d3d059a85da9f9540a98fa85",
        "ca-rule-context:u20-i-direction-city" to "0b1142168f9d306f64963f8e6bd5e244a301fc714f8d3adb6dea7aa8b2e781cb",
        "ca-rule-context:u20-i-direction-weekly" to "adcc594ad7f033e607e2c5621fc73b23d645bb992d614e17471f29ca9937ef8c",
        "ca-rule-context:u20-i-direction-round" to "b171342b5221b62065ca1666d6c51a35ca24ee5fc0408e91f80b51f18d6027bb",
        "ca-rule-context:u29-i-punctuation-after" to "c62e02bbf86d3f93ad9d942508d251d80e7d4cf22f7687fdfadf5c07875b786e",
        "ca-rule-context:u29-i-punctuation-pronoun" to "17bed6f170ae6bf962eb73d2462fce256948bf6e32be8f8811674b755eb3ce93",
        "ca-rule-context:u29-i-punctuation-cause" to "ce5857b0173eef631cc5b3781478fe031b5c0c4aa98e29c1014c67feeb1c13d4",
        "ca-rule-context:u29-i-punctuation-terminal" to "58c24d0d711e3a5052a14311d33d50cec6cfb22e63f74fd3211ef06dba0813a1",
        "ca-rule-context:u17-g-question-apple" to "9231fda6efc41c119d4d7a461fe3ceaf05624ea22d46932db105c24d1deb95c8",
        "ca-rule-context:u17-i-question-clock" to "1e08ca44ff016f4e586fce390cd4179327551136457884e4ba631968921554d5",
        "ca-rule-context:u17-i-question-book" to "2e97b3bb0ea7fe5acd37c9de42693036da3c226ca2348af65f4ef27d9737ea61",
        // T15c, owner decision 11/16/2026: re-pinned for the A2-24 third option, the OpenRussian feminine singular
        // nominative cell of the same adjective row (was c2531b0635bff7a90616ae33b160e6f91ff0e5afef0f3994d58f85de360372c0).
        "ca-rule-context:u8-i-agreement-3" to "4a541c59e2211af5de2dc25b7e65c6d4cb306fed5b4ae0d2a51beef04c8ec191",
        "ca-rule-context:u9-i-odindva-4" to "0315d56ca1515ed2adec087f8fbaea9c4f2de720bef39caecaea3a2870e4a44b",
        "ca-rule-context:u21-i-object-reference-2" to "79cfe271dbde889ae4299b784c697f533b8b7f98a24076a73db60071a8f17480",
        "ca-rule-context:u24-g-context-subject-focus" to "7a075170a10d222fa2221ec794f0f5b0bf69a647ecd0c9202e8a3a5683642bef",
        "ca-rule-context:u13-g-reported-0" to "ab6b459efa2a85226d0bcce4b2da08039a14505f3ecbcc07863b9c529f2302d8",
        "ca-rule-context:u13-i-report-frame-time" to "bb16858992d2aecc3561c7838fe8e44ea234e462e672eb1c2e7294c4ef7a52fb",
        "ca-rule-context:u6-i-animacy-3" to "60a52daaaa27cdfd6c5f57ea8ac35fe116c5073470af05646752d6de8b40dac3",
        "ca-rule-context:u4-g-nom-role" to "b1bb5ece65bf72982b4d93da5295dfbc25b76cdeea69744c6423ae35f26cd2f0",
        // T21-FIX (D90), frozen accusative clause: dda4489bc809c77929b0faf6781fd81d77c3205eafbb0d60fcb1cb61c91523c7 -> 23d4240930194acb1d90545601750b5ad93251a8bdde37f7822210caa151c14c
        "ca-rule-context:u4-i-nom-role-train" to "23d4240930194acb1d90545601750b5ad93251a8bdde37f7822210caa151c14c",
        "ca-rule-context:u4-i-nom-role-student" to "043790ba60a423453702eb228e2a3ad405ffd42778ff761d2613feae4adeede0",
    )
    // Current Unit8 scope replaces analyzed absence; original context pins remain immutable evidence.
    private val currentUnit8Contexts = mapOf(
        "u8-g-availability-0" to "ca-rule-context:u8-g-availability-0:existence-v1",
        "u8-i-availability-1" to "ca-rule-context:u8-i-availability-1:existence-v1",
        "u8-i-availability-2" to "ca-rule-context:u8-i-availability-2:existence-v1",
        "u8-i-availability-3" to "ca-rule-context:u8-i-availability-3:existence-v1",
    )
    fun required(itemId: String) = hashes.containsKey("ca-rule-context:$itemId")
    private fun hash(value: String) = MessageDigest.getInstance("SHA-256").digest(value.toByteArray(Charsets.UTF_8))
        .joinToString("") { "%02x".format(it.toInt() and 255) }
    fun matchesIfPinned(record: V2ProvenanceRecord): Boolean {
        if (!record.sourceRecordId.startsWith("ca-rule-context:")) return true
        val expected = hashes[record.sourceRecordId] ?: return false
        if (record.sourceId != ContentAuditSources.SOURCE_ID || record.sourceRevision != ContentAuditSources.REVISION ||
            record.transformation != ContentAuditSources.TRANSFORMATION || record.sourceHash != expected || hash(record.originalSourceText) != expected) return false
        val applications = record.synthesis?.applications ?: return false
        if (applications.size != 1) return false
        val canonical = buildString {
            append("tuple-v1:").append(applications.size).append(';')
            fun field(value: String) { append(value.toByteArray(Charsets.UTF_8).size).append(':').append(value) }
            applications.forEach {
                field(it.cue);field(it.answer);append(it.distractors.size).append(';');it.distractors.forEach { field(it) }
            }
        }
        return record.originalSourceText.substringAfterLast("\nTuple-v1:", "") == canonical
    }
    fun itemMatches(pack: V2CurriculumPack, item: V2CheckItem): Boolean {
        val expectedObjective = when {
            item.id in setOf("u4-g-nom-role","u4-i-nom-role-train","u4-i-nom-role-student") -> "obj-u4-nominative"
            item.id == "u6-i-animacy-3" -> "obj-u6-animacy"
            item.id in setOf("u13-g-reported-0","u13-i-report-frame-time") -> "obj-u13-reported"
            item.id == "u24-g-context-subject-focus" -> "obj-u24-word-order-contrast"
            item.id == "u21-i-object-reference-2" -> "obj-u21-object-reference"
            item.id == "u9-i-odindva-4" -> "obj-u9-odindva"
            item.id == "u8-i-agreement-3" -> "obj-u8-agreement"
            item.id in setOf("u17-g-question-apple","u17-i-question-clock","u17-i-question-book") -> "obj-u17-clock"
            item.id in setOf("u29-i-punctuation-after", "u29-i-punctuation-pronoun", "u29-i-punctuation-cause", "u29-i-punctuation-terminal") -> "obj-u29-punctuation"
            item.id.startsWith("u20-") && "-direction-" in item.id -> "obj-u20-motion"
            item.id.startsWith("u30-") && "-native-name-" in item.id -> "obj-u30-letter-names"
            item.id.startsWith("u30-") && "-initialism-" in item.id -> "obj-u30-abbrev-examples"
            item.id.startsWith("u29-") && ("-short-agreement-" in item.id || "-adjective-function-" in item.id) -> "obj-u29-short-adjective"
            item.id in setOf("u29-g-adjective-form-0", "u29-i-adjective-form-1", "u29-i-adjective-form-2") -> "obj-u29-short-adjective"
            item.id == "u29-i-active-2" -> "obj-u29-active"
            item.id.startsWith("u8-") -> "obj-u8-availability"
            item.id.startsWith("u9-") && "-quantity-" in item.id -> "obj-u9-quantity"
            item.id.startsWith("u9-") -> "obj-u9-pattern"
            "-have-" in item.id -> "obj-u10-have"
            else -> "obj-u10-absence"
        }
        if (item.objectiveId != expectedObjective) return false
        val assessment = item.assessment ?: return false
        if (item.kind != "CONTRAST_SELECTION" || item.sourceId != ContentAuditSources.SOURCE_ID ||
            assessment.relationKind != "STATED_APPLICATION" || assessment.evidenceMode != "STATED_APPLICATION") return false
        val ids = assessment.relationParticipantIds
        if (ids.size != item.options.size + 1 || ids.distinct().size != ids.size) return false
        val records = ids.map { id -> pack.provenanceRecords.firstOrNull { it.itemId == id } ?: return false }
        if (!records.all { it.sourceRecordId == (currentUnit8Contexts[item.id] ?: "ca-rule-context:${item.id}") && it.objectiveId == item.objectiveId && matchesIfPinned(it) }) return false
        val tuple = records[0].synthesis!!.applications.single()
        return tuple.cue == item.promptLetter && tuple.answer == item.answer && tuple.distractors == item.options.filter { it != item.answer } &&
            records[0].shippedText == tuple.cue && records[1].shippedText == tuple.answer &&
            records.drop(2).map { it.shippedText } == tuple.distractors
    }
}
