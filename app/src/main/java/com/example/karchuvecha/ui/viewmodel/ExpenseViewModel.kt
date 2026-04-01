package com.example.karchuvecha.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.karchuvecha.data.database.AppDatabase
import com.example.karchuvecha.data.model.Category
import com.example.karchuvecha.data.model.CategoryWithTotal
import com.example.karchuvecha.data.model.Expense
import com.example.karchuvecha.data.repository.ExpenseRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ExpenseViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: ExpenseRepository

    val categories: StateFlow<List<Category>>
    val expenses: StateFlow<List<Expense>>
    val categoryTotals: StateFlow<List<CategoryWithTotal>>
    val totalSpending: StateFlow<Double>

    private val _selectedCategory = MutableStateFlow<Category?>(null)
    val selectedCategory: StateFlow<Category?> = _selectedCategory.asStateFlow()

    init {
        val database = AppDatabase.getDatabase(application)
        repository = ExpenseRepository(
            database.categoryDao(),
            database.expenseDao()
        )

        categories = repository.allCategories
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        expenses = repository.allExpenses
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        categoryTotals = repository.categoryTotals
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        totalSpending = repository.totalSpending
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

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
}
