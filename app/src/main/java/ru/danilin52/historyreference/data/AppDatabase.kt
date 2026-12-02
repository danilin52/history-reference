package ru.danilin52.historyreference.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

class Converters {
    @TypeConverter
    fun categoryToString(value: EventCategory): String = value.name

    @TypeConverter
    fun stringToCategory(value: String): EventCategory =
        runCatching { EventCategory.valueOf(value) }.getOrDefault(EventCategory.OTHER)

    @TypeConverter
    fun roleToString(value: EventPersonRole): String = value.name

    @TypeConverter
    fun stringToRole(value: String): EventPersonRole =
        runCatching { EventPersonRole.valueOf(value) }.getOrDefault(EventPersonRole.PARTICIPANT)
}

@Database(
    entities = [HistoricalEvent::class, Person::class, EventPerson::class],
    version = 2,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun historyDao(): HistoryDao

    companion object {
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    "ALTER TABLE historical_events ADD COLUMN photoPath TEXT"
                )
                database.execSQL(
                    "ALTER TABLE persons ADD COLUMN photoPath TEXT"
                )
            }
        }

        fun create(context: Context): AppDatabase =
            Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "history.db"
            )
                .addMigrations(MIGRATION_1_2)
                .build()
    }
}