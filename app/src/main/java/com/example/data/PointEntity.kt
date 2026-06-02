package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "points")
data class PointEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val projectName: String,
    val pointNumber: Int,
    val reading: Double,
    val elevation: Double,
    val instrumentLevel: Double,
    val note: String,
    val pointType: String // "back-point", "middle-point", "front-point"
)
