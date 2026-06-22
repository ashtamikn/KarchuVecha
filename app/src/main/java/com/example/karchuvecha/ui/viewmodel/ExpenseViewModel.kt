package com.example.karchuvecha.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.karchuvecha.data.database.AppDatabase
import com.example.karchuvecha.data.model.Category
import com.example.karchuvecha.data.model.CategoryWithTotal
import com.example.karchuvecha.data.model.DailyCompletion
import com.example.karchuvecha.data.model.Expense
import com.example.karchuvecha.data.model.ScheduleItem
import com.example.karchuvecha.data.repository.ExpenseRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalCoroutinesApi::class)
class ExpenseViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: ExpenseRepository

    val categories: StateFlow<List<Category>>
    val expenses: StateFlow<List<Expense>>
    val categoryTotals: StateFlow<List<CategoryWithTotal>>
    val totalSpending: StateFlow<Double>

    val scheduleItems: StateFlow<List<ScheduleItem>>
    val todayCompletions: StateFlow<List<DailyCompletion>>

    private val _selectedCategory = MutableStateFlow<Category?>(null)
    val selectedCategory: StateFlow<Category?> = _selectedCategory.asStateFlow()

    private val _selectedDate = MutableStateFlow(LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE))
    val selectedDate: StateFlow<String> = _selectedDate.asStateFlow()

    init {
        val database = AppDatabase.getDatabase(application)
        repository = ExpenseRepository(
            database.categoryDao(),
            database.expenseDao(),
            database.scheduleDao()
        )

        categories = repository.allCategories
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        expenses = repository.allExpenses
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        categoryTotals = repository.categoryTotals
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        totalSpending = repository.totalSpending
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

        scheduleItems = repository.allScheduleItems
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        todayCompletions = _selectedDate.flatMapLatest { date ->
            repository.getCompletionsForDate(date)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        viewModelScope.launch {
            repository.initializeDefaultCategories()
        }
    }

    fun selectCategory(category: Category?) {
        _selectedCategory.value = category
    }

    fun addExpense(amount: Double, description: String, categoryId: Long) {
        viewModelScope.launch {
            val expense = Expense(
                amount = amount,
                description = description,
                categoryId = categoryId
            )
            repository.insertExpense(expense)
        }
    }

    fun deleteExpense(expense: Expense) {
        viewModelScope.launch {
            repository.deleteExpense(expense)
        }
    }

    fun updateExpense(expense: Expense) {
        viewModelScope.launch {
            repository.updateExpense(expense)
        }
    }

    fun addCategory(name: String, icon: String = "category") {
        viewModelScope.launch {
            val category = Category(name = name, icon = icon, isDefault = false)
            repository.insertCategory(category)
        }
    }

    fun deleteCategory(category: Category) {
        viewModelScope.launch {
            repository.deleteCategory(category)
        }
    }

    fun addScheduleItem(name: String, time: String = "") {
        viewModelScope.launch {
            repository.insertScheduleItem(ScheduleItem(name = name, time = time))
        }
    }

    fun updateScheduleItem(item: ScheduleItem) {
        viewModelScope.launch {
            repository.updateScheduleItem(item)
        }
    }

    fun deleteScheduleItem(item: ScheduleItem) {
        viewModelScope.launch {
            repository.deleteScheduleItem(item)
        }
    }

    fun toggleCompletion(scheduleItemId: Long, isCompleted: Boolean) {
        viewModelScope.launch {
            repository.toggleCompletion(scheduleItemId, _selectedDate.value, isCompleted)
        }
    }

    fun setSelectedDate(date: String) {
        _selectedDate.value = date
    }

    suspend fun getWeeklyCompletions(weekStartDate: LocalDate): Map<String, Set<Long>> {
        val dates = (0L..6L).map { weekStartDate.plusDays(it).format(DateTimeFormatter.ISO_LOCAL_DATE) }
        val completions = repository.getCompletionsForDates(dates)
        return dates.associateWith { date ->
            completions.filter { it.date == date }.map { it.scheduleItemId }.toSet()
        }
    }
}
