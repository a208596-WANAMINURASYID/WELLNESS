package com.example.a208596_pt_izwan_lab2

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface HealthDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecord(record: HealthRecord)

    @Query("SELECT * FROM health_records")
    fun getAllRecords(): Flow<List<HealthRecord>>
}
