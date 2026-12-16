package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SavedRecordDao {
    @Query("SELECT * FROM saved_records ORDER BY createdAtMillis DESC")
    fun getAllRecords(): Flow<List<SavedRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecord(record: SavedRecordEntity)

    @Query("DELETE FROM saved_records WHERE id = :id")
    suspend fun deleteRecordById(id: Long)
}
