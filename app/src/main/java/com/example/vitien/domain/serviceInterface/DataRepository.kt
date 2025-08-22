package com.example.vitien.domain.serviceInterface

import com.example.vitien.domain.model.BudgetAlert
import com.example.vitien.domain.model.Budgets
import com.example.vitien.domain.model.CategoryStat
import com.example.vitien.domain.model.Transaction

interface DataRepository {

    // transactions
    fun createTraction(transaction: Transaction, callback: (Result<Unit>) -> Unit)
    fun getRecentTransactions(limit: Long = 20, callback: (Result<List<Transaction>>) -> Unit)
    fun updateTransaction(transaction: Transaction, callback: (Result<Unit>) -> Unit)
    fun searchTransactions(keyword: String, callback: (Result<List<Transaction>>) -> Unit)
    fun getTransactionsByDateRange(startDate: com.google.firebase.Timestamp, endDate: com.google.firebase.Timestamp, callback: (Result<List<Transaction>>) -> Unit)
    fun getMonthlyBalance(callback: (Result<Triple<Long, Long, Long>>) -> Unit)
    fun checkBudgetAlerts(callback: (Result<List<BudgetAlert>>) -> Unit)
    fun getExpenseStatsByMonth(year: Int, month: Int, callback: (Result<List<CategoryStat>>) -> Unit)
    fun getExpenseStatsThisWeek(callback: (Result<List<CategoryStat>>) -> Unit)
    // user
    fun getUserInfo(callback: (Result<Map<String, Any>>) -> Unit)

    // budget
    fun addBudgets(budget: Budgets, callback: (Result<Unit>) -> Unit)
    fun getBudgets(callback: (Result<List<Budgets>>) -> Unit)
    fun updateBudget(budgetId: String, newCategoryId: String?, newAmount: Long?, callback: (Result<Unit>) -> Unit)
    fun deleteBudgetById(budgetId: String, callback: (Result<Unit>) -> Unit)
    fun deleteTransactionById(transactionId: String, callback: (Result<Unit>) -> Unit)
}
