package com.example.a208596_pt_izwan_lab2

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "health_records")
data class HealthRecord(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val symptom: String
)