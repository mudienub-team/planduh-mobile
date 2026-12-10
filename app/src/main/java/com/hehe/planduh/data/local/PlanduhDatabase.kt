package com.hehe.planduh.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.hehe.planduh.data.local.converter.Converters
import com.hehe.planduh.data.local.dao.NoteDao
import com.hehe.planduh.data.local.dao.PeriodDao
import com.hehe.planduh.data.local.dao.ScheduleDao
import com.hehe.planduh.data.local.dao.SubjectDao
import com.hehe.planduh.data.local.dao.TaskDao
import com.hehe.planduh.data.local.dao.UserDao
import com.hehe.planduh.data.local.entity.NoteEntity
import com.hehe.planduh.data.local.entity.PeriodEntity
import com.hehe.planduh.data.local.entity.ScheduleEntity
import com.hehe.planduh.data.local.entity.SubjectEntity
import com.hehe.planduh.data.local.entity.TaskEntity
import com.hehe.planduh.data.local.entity.UserEntity

@Database(
    entities = [
        UserEntity::class,
        PeriodEntity::class,
        SubjectEntity::class,
        ScheduleEntity::class,
        TaskEntity::class,
        NoteEntity::class,
    ],
    version = 4,
    exportSchema = true,
)
@TypeConverters(Converters::class)
abstract class PlanduhDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun periodDao(): PeriodDao
    abstract fun subjectDao(): SubjectDao
    abstract fun scheduleDao(): ScheduleDao
    abstract fun taskDao(): TaskDao
    abstract fun noteDao(): NoteDao

    companion object {
        const val NAME = "planduh.db"
        /** Id of the first account of a fresh install. Only the debug DummySeeder relies on it. */
        const val DEFAULT_USER_ID = 1

        /** v2: a schedule can be limited to a date range (the "Rentang" option of the add form). */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE schedules ADD COLUMN start_date TEXT")
                db.execSQL("ALTER TABLE schedules ADD COLUMN end_date TEXT")
            }
        }

        /** v3: a task can have a work plan (plan_at) and two reminders (amount + unit each). */
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE tasks ADD COLUMN plan_at TEXT")
                db.execSQL("ALTER TABLE tasks ADD COLUMN deadline_reminder_amount INTEGER")
                db.execSQL("ALTER TABLE tasks ADD COLUMN deadline_reminder_unit TEXT")
                db.execSQL("ALTER TABLE tasks ADD COLUMN plan_reminder_amount INTEGER")
                db.execSQL("ALTER TABLE tasks ADD COLUMN plan_reminder_unit TEXT")
            }
        }

        /** v4: a schedule can have an alarm before it starts and/or when it ends. */
        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE schedules ADD COLUMN reminder_before_start INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE schedules ADD COLUMN reminder_at_end INTEGER NOT NULL DEFAULT 0")
            }
        }

        fun create(context: Context): PlanduhDatabase =
            Room.databaseBuilder(context.applicationContext, PlanduhDatabase::class.java, NAME)
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                .build()
    }
}
