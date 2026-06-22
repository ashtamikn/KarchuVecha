package com.example.karchuvecha.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "daily_completions",
    foreignKeys = [
        ForeignKey(
            entity = ScheduleItem::class,
            parentColumns = ["id"],
            childColumns = ["scheduleItemId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("scheduleItemId"), Index(value = ["scheduleItemId", "date"], unique = true)]
)
data class DailyCompletion(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val scheduleItemId: Long,
    val date: String,
    val isCompleted: Boolean = false
)