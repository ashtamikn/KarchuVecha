package com.example.karchuvecha.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.karchuvecha.data.model.CategoryWithTotal
import com.example.karchuvecha.data.model.Expense
import kotlinx.coroutines.flow.Flow

@Dao
interface ExpenseDao {
    @Query("SELECT * FROM expenses ORDER BY timestamp DESC")
    fun getAllExpenses(): Flow<List<Expense>>

    @Query("SELECT * FROM expenses WHERE id = :id")
    suspend fun getExpenseById(id: Long): Expense?

    @Update
    suspend fun updateExpense(expense: Expense)

    @Query("""
        SELECT 
            c.id as categoryId,
            c.name as categoryName,
            c.icon as categoryIcon,
            COALESCE(SUM(e.amount), 0) as totalAmount
        FROM categories c
        LEFT JOIN expenses e ON c.id = e.categoryId
        GROUP BY c.id
        ORDER BY totalAmount DESC
    """)
    fun getCategoryTotals(): Flow<List<CategoryWithTotal>>

    @Query("SELECT COALESCE(SUM(amount), 0) FROM expenses")
    fun getTotalSpending(): Flow<Double>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpense(expense: Expense): Long

    @Delete
    suspend fun deleteExpense(expense: Expense)
}
