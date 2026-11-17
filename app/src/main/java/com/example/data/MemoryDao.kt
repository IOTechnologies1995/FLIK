package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MemoryDao {
    @Query("SELECT * FROM memories ORDER BY sortOrder DESC, capturedAtMillis DESC")
    fun observeAllMemories(): Flow<List<MemoryItem>>

    @Query("SELECT COUNT(*) FROM memories")
    suspend fun getCount(): Int

    @Query("SELECT uriString FROM memories WHERE uriString IS NOT NULL")
    suspend fun getAllUriStrings(): List<String>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<MemoryItem>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: MemoryItem)

    @Query("UPDATE memories SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun updateFavorite(id: String, isFavorite: Boolean)

    @Query("UPDATE memories SET title = :title WHERE id = :id")
    suspend fun updateTitle(id: String, title: String)

    @Query("DELETE FROM memories WHERE id = :id")
    suspend fun deleteById(id: String)
}
