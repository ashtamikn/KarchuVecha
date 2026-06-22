package com.example.karchuvecha.data.repository

import com.example.karchuvecha.data.dao.CategoryDao
import com.example.karchuvecha.data.dao.ExpenseDao
import com.example.karchuvecha.data.dao.ScheduleDao
import com.example.karchuvecha.data.model.Category
import com.example.karchuvecha.data.model.CategoryWithTotal
import com.example.karchuvecha.data.model.DailyCompletion
import com.example.karchuvecha.data.model.Expense
import com.example.karchuvecha.data.model.ScheduleItem
import kotlinx.coroutines.flow.Flow

class ExpenseRepository(
    private val categoryDao: CategoryDao,
    private val expenseDao: ExpenseDao,
    private val scheduleDao: ScheduleDao
) {
    val allCategories: Flow<List<Category>> = categoryDao.getAllCategories()
    val allExpenses: Flow<List<Expense>> = expenseDao.getAllExpenses()
    val categoryTotals: Flow<List<CategoryWithTotal>> = expenseDao.getCategoryTotals()
    val totalSpending: Flow<Double> = expenseDao.getTotalSpending()

    val allScheduleItems: Flow<List<ScheduleItem>> = scheduleDao.getAllScheduleItems()
    val activeScheduleItems: Flow<List<ScheduleItem>> = scheduleDao.getActiveScheduleItems()

    suspend fun insertCategory(category: Category): Long {
        return categoryDao.insertCategory(category)
    }

    suspend fun deleteCategory(category: Category) {
        categoryDao.deleteCategory(category)
    }

    suspend fun insertExpense(expense: Expense): Long {
        return expenseDao.insertExpense(expense)
    }

    suspend fun deleteExpense(expense: Expense) {
        expenseDao.deleteExpense(expense)
    }

    suspend fun updateExpense(expense: Expense) {
        expenseDao.updateExpense(expense)
    }

    suspend fun insertScheduleItem(item: ScheduleItem): Long {
        return scheduleDao.insertScheduleItem(item)
    }

    suspend fun updateScheduleItem(item: ScheduleItem) {
        scheduleDao.updateScheduleItem(item)
    }

    suspend fun deleteScheduleItem(item: ScheduleItem) {
        scheduleDao.deleteScheduleItem(item)
    }

    fun getCompletionsForDate(date: String): Flow<List<DailyCompletion>> {
        return scheduleDao.getCompletionsForDate(date)
    }

    suspend fun getCompletionsForDates(dates: List<String>): List<DailyCompletion> {
        return scheduleDao.getCompletionsForDates(dates)
    }

    suspend fun toggleCompletion(scheduleItemId: Long, date: String, isCompleted: Boolean) {
        val existing = scheduleDao.getCompletion(scheduleItemId, date)
        if (existing != null) {
            scheduleDao.updateCompletion(scheduleItemId, date, isCompleted)
        } else {
            scheduleDao.insertCompletion(
                DailyCompletion(
                    scheduleItemId = scheduleItemId,
                    date = date,
                    isCompleted = isCompleted
                )
            )
        }
    }

    suspend fun initializeDefaultCategories() {
        val count = categoryDao.getCategoryCount()
        if (count == 0) {
            val defaultCategories = listOf(
                Category(name = "Food & Dining", icon = "restaurant", isDefault = true),
                Category(name = "Transportation", icon = "directions_car", isDefault = true),
                Category(name = "Shopping", icon = "shopping_bag", isDefault = true),
                Category(name = "Entertainment", icon = "movie", isDefault = true),
                Category(name = "Bills & Utilities", icon = "receipt", isDefault = true),
                Category(name = "Health", icon = "medical_services", isDefault = true),
                Category(name = "Education", icon = "school", isDefault = true),
                Category(name = "Travel", icon = "flight", isDefault = true),
                Category(name = "Groceries", icon = "shopping_cart", isDefault = true),
                Category(name = "Other", icon = "more_horiz", isDefault = true)
            )
            categoryDao.insertCategories(defaultCategories)
        }
    }
}
