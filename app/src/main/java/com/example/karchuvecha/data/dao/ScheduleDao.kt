package com.example.karchuvecha.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.karchuvecha.data.model.DailyCompletion
import com.example.karchuvecha.data.model.ScheduleItem
import kotlinx.coroutines.flow.Flow

@Dao
interface ScheduleDao {
    @Query("SELECT * FROM schedule_items ORDER BY time ASC, name ASC")
    fun getAllScheduleItems(): Flow<List<ScheduleItem>>

    @Query("SELECT * FROM schedule_items WHERE isActive = 1 ORDER BY time ASC, name ASC")
    fun getActiveScheduleItems(): Flow<List<ScheduleItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScheduleItem(item: ScheduleItem): Long

    @Update
    suspend fun updateScheduleItem(item: ScheduleItem)

    @Delete
    suspend fun deleteScheduleItem(item: ScheduleItem)

    @Query("SELECT * FROM daily_completions WHERE date = :date")
    fun getCompletionsForDate(date: String): Flow<List<DailyCompletion>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCompletion(completion: DailyCompletion)

    @Query("UPDATE daily_completions SET isCompleted = :isCompleted WHERE scheduleItemId = :scheduleItemId AND date = :date")
    suspend fun updateCompletion(scheduleItemId: Long, date: String, isCompleted: Boolean)

    @Query("SELECT * FROM daily_completions WHERE scheduleItemId = :scheduleItemId AND date = :date LIMIT 1")
    suspend fun getCompletion(scheduleItemId: Long, date: String): DailyCompletion?

    @Query("SELECT * FROM daily_completions WHERE date IN (:dates) AND isCompleted = 1")
    suspend fun getCompletionsForDates(dates: List<String>): List<DailyCompletion>
}
