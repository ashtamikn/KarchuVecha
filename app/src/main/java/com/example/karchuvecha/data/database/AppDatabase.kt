package com.example.karchuvecha.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.karchuvecha.data.dao.CategoryDao
import com.example.karchuvecha.data.dao.ExpenseDao
import com.example.karchuvecha.data.dao.ScheduleDao
import com.example.karchuvecha.data.model.Category
import com.example.karchuvecha.data.model.DailyCompletion
import com.example.karchuvecha.data.model.Expense
import com.example.karchuvecha.data.model.ScheduleItem

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS schedule_items (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                name TEXT NOT NULL,
                time TEXT NOT NULL DEFAULT '',
                isActive INTEGER NOT NULL DEFAULT 1
            )
        """)
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS daily_completions (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                scheduleItemId INTEGER NOT NULL,
                date TEXT NOT NULL,
                isCompleted INTEGER NOT NULL DEFAULT 0,
                FOREIGN KEY (scheduleItemId) REFERENCES schedule_items(id) ON DELETE CASCADE
            )
        """)
        db.execSQL("CREATE INDEX IF NOT EXISTS index_daily_completions_scheduleItemId ON daily_completions(scheduleItemId)")
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_daily_completions_scheduleItemId_date ON daily_completions(scheduleItemId, date)")
    }
}

@Database(
    entities = [Category::class, Expense::class, ScheduleItem::class, DailyCompletion::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun categoryDao(): CategoryDao
    abstract fun expenseDao(): ExpenseDao
    abstract fun scheduleDao(): ScheduleDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "karchuvecha_database"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
