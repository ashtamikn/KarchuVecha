package com.example.karchuvecha.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "schedule_items")
data class ScheduleItem(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val time: String = "",
    val isActive: Boolean = true
)