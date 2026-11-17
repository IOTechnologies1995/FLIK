package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters

class FlikTypeConverters {
    @TypeConverter
    fun fromMediaType(value: MediaType): String = value.name

    @TypeConverter
    fun toMediaType(value: String): MediaType = MediaType.valueOf(value)

    @TypeConverter
    fun fromMemorySource(value: MemorySource): String = value.name

    @TypeConverter
    fun toMemorySource(value: String): MemorySource = MemorySource.valueOf(value)
}

@Database(entities = [MemoryItem::class], version = 1, exportSchema = false)
@TypeConverters(FlikTypeConverters::class)
abstract class FlikDatabase : RoomDatabase() {
    abstract fun memoryDao(): MemoryDao

    companion object {
        @Volatile
        private var instance: FlikDatabase? = null

        fun getInstance(context: Context): FlikDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    FlikDatabase::class.java,
                    "flik_memories.db",
                ).build().also { instance = it }
            }
        }
    }
}
