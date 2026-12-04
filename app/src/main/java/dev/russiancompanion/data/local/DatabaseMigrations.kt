package dev.russiancompanion.data.local

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/** Dev installs drop learner rows. Old review-assignment documents are not converted. */
internal val MIGRATION_11_12 = object : Migration(11, 12) {
    override fun migrate(db: SupportSQLiteDatabase) {
        listOf(
            "v2_review_answers",
            "v2_review_assignments",
            "v2_step_progress",
            "v2_attempts",
            "v2_bookmarks",
            "v2_notes",
            "v2_tutor_queue",
            "v2_book_attestations",
            "v2_unit_completions",
            "v2_profiles",
            "recording_records",
            "activity_logs",
            "plan_instances",
            "learner_state",
            "gate_evidence",
            "gate_tutor_requirements",
            "gate_decisions",
            "export_records",
        ).forEach { table -> db.execSQL("DELETE FROM `$table`") }
    }
}

/** New development queue schema starts with fresh learner data, never converted schedules. */
internal val MIGRATION_12_13 = object : Migration(12, 13) {
    override fun migrate(db: SupportSQLiteDatabase) {
        MIGRATION_11_12.migrate(db)
        db.execSQL("CREATE TABLE IF NOT EXISTS `v2_spaced_reviews` (`itemId` TEXT NOT NULL, `document` TEXT NOT NULL, PRIMARY KEY(`itemId`))")
    }
}

/** Unit target dates (A2-31) start empty with fresh development learner data. */
internal val MIGRATION_13_14 = object : Migration(13, 14) {
    override fun migrate(db: SupportSQLiteDatabase) {
        MIGRATION_11_12.migrate(db)
        db.execSQL("DELETE FROM `v2_spaced_reviews`")
        db.execSQL("CREATE TABLE IF NOT EXISTS `v2_unit_targets` (`unitNumber` INTEGER NOT NULL, `targetEpochDay` INTEGER NOT NULL, PRIMARY KEY(`unitNumber`))")
    }
}

/** Unit-test attempts and binder self-checks (A2-32, A2-34) start empty with fresh development learner data. */
internal val MIGRATION_14_15 = object : Migration(14, 15) {
    override fun migrate(db: SupportSQLiteDatabase) {
        MIGRATION_11_12.migrate(db)
        db.execSQL("DELETE FROM `v2_spaced_reviews`")
        db.execSQL("DELETE FROM `v2_unit_targets`")
        db.execSQL("CREATE TABLE IF NOT EXISTS `v2_unit_test_attempts` (`id` TEXT NOT NULL, `unitNumber` INTEGER NOT NULL, `document` TEXT NOT NULL, PRIMARY KEY(`id`))")
        db.execSQL("CREATE TABLE IF NOT EXISTS `v2_binder_self_checks` (`unitNumber` INTEGER NOT NULL, `document` TEXT NOT NULL, PRIMARY KEY(`unitNumber`))")
    }
}

internal val MIGRATION_15_16 = object : Migration(15, 16) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE recording_records ADD COLUMN lessonStepId TEXT")
    }
}
