package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Migration registry for schema upgrades.
 * Never use destructive fallback migrations so user financial records are always preserved.
 */
object ShiftLogMigrations {
    /**
     * v1 -> v2: Safely adds optional tips, personal expenses, going expense, and returning expense
     * columns to work_records, defaulting all existing records to 0 without altering any existing data.
     */
    val MIGRATION_1_2 = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE work_records ADD COLUMN tipsMinor INTEGER NOT NULL DEFAULT 0")
            db.execSQL("ALTER TABLE work_records ADD COLUMN personalExpensesMinor INTEGER NOT NULL DEFAULT 0")
            db.execSQL("ALTER TABLE work_records ADD COLUMN goingExpenseMinor INTEGER NOT NULL DEFAULT 0")
            db.execSQL("ALTER TABLE work_records ADD COLUMN returningExpenseMinor INTEGER NOT NULL DEFAULT 0")
        }
    }

    val ALL_MIGRATIONS: Array<Migration> = arrayOf(MIGRATION_1_2)
}

@Database(
    entities = [
        WorkRecordEntity::class,
        PaymentRecordEntity::class,
    ],
    version = 2,
    exportSchema = false,
)
abstract class ShiftLogDatabase : RoomDatabase() {
    abstract fun shiftLogDao(): ShiftLogDao

    companion object {
        private const val DB_NAME = "shiftlog_offline.db"

        @Volatile
        private var INSTANCE: ShiftLogDatabase? = null

        fun getInstance(context: Context): ShiftLogDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ShiftLogDatabase::class.java,
                    DB_NAME,
                )
                    .addMigrations(*ShiftLogMigrations.ALL_MIGRATIONS)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
