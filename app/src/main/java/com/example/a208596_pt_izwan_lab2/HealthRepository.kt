package com.example.a208596_pt_izwan_lab2

import kotlinx.coroutines.flow.Flow

class HealthRepository(
    private val dao: HealthDao
) {

    val allRecords: Flow<List<HealthRecord>> =
        dao.getAllRecords()

    suspend fun insert(record: HealthRecord) {
        dao.insertRecord(record)
    }
}