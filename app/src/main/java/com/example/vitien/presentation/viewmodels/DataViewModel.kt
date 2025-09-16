package com.example.vitien.presentation.viewmodels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.vitien.data.repository.DataRepositoryImpl
import com.example.vitien.domain.model.BudgetAlert
import com.example.vitien.domain.model.Budgets
import com.example.vitien.domain.model.CategoryStat
import com.example.vitien.domain.model.Transaction
import com.google.firebase.Timestamp

class DataViewModel : ViewModel() {

    private val repo = DataRepositoryImpl()

    var isSuccess by mutableStateOf<Boolean?>(null)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var userInfo by mutableStateOf<Map<String, Any>?>(null)
        private set

    fun fetchUserInfo() {
        if (userInfo != null) return // đã có thì thôi
        repo.getUserInfo { result ->
            result.onSuccess {
                userInfo = it
            }.onFailure {
                errorMessage = it.message
            }
        }
    }

    // ========================= EXPENSE STATS =========================
    private val _expenseStats = MutableLiveData<List<CategoryStat>>()
    val expenseStats: LiveData<List<CategoryStat>> get() = _expenseStats
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> get() = _isLoading


    fun fetchExpenseStats(year: Int, month: Int) {
        _isLoading.postValue(true)
        repo.getExpenseStatsByMonth(year, month) { result ->
            result.onSuccess { stats ->
                _expenseStats.postValue(stats)
                _isLoading.postValue(false)
            }.onFailure {
                errorMessage = it.message
                _isLoading.postValue(false)
            }
        }
    }

    fun fetchExpenseStatsThisWeek() {
        _isLoading.postValue(true)
        repo.getExpenseStatsThisWeek { result ->
            result.onSuccess { stats ->
                _expenseStats.postValue(stats)
                _isLoading.postValue(false)
            }.onFailure {
                errorMessage = it.message
                _isLoading.postValue(false)
            }
        }
    }





    // ========================= BALANCE =========================
    private val _monthlyBalance = MutableLiveData<Triple<Long, Long, Long>>()
    val monthlyBalance: LiveData<Triple<Long, Long, Long>> get() = _monthlyBalance

    fun fetchMonthlyBalance() {
        val uid = repo.auth.currentUser?.uid
        if (uid == null) {
            errorMessage = "User not logged in"
            return
        }

        val calendar = java.util.Calendar.getInstance()
        val year = calendar.get(java.util.Calendar.YEAR)
        val month = calendar.get(java.util.Calendar.MONTH)

        // Ngày đầu tháng
        calendar.set(year, month, 1, 0, 0, 0)
        val startTimestamp = Timestamp(calendar.time)

        // Ngày cuối tháng
        calendar.set(java.util.Calendar.DAY_OF_MONTH, calendar.getActualMaximum(java.util.Calendar.DAY_OF_MONTH))
        calendar.set(java.util.Calendar.HOUR_OF_DAY, 23)
        calendar.set(java.util.Calendar.MINUTE, 59)
        calendar.set(java.util.Calendar.SECOND, 59)
        val endTimestamp = Timestamp(calendar.time)

        repo.getTransactionsByDateRange(startTimestamp, endTimestamp) { result ->
            result.onSuccess { list ->
                var income = 0L
                var expense = 0L
                for (t in list) {
                    if (t.type == 1) income += t.amount
                    else expense += t.amount
                }
                val balance = income - expense
                _monthlyBalance.postValue(Triple(income, expense, balance))
            }.onFailure {
                errorMessage = it.message
            }
        }
    }

    // ========================= TRANSACTION =========================

    fun createTransaction(transaction: Transaction) {
        repo.createTraction(transaction) { result ->
            result.onSuccess {
                isSuccess = true
                errorMessage = null
            }.onFailure {
                isSuccess = false
                errorMessage = it.message
            }
        }
    }

    // Update transaction
    fun editTransaction(transaction: Transaction) {
        repo.updateTransaction(transaction) { result ->
            result.onSuccess {
                // cập nhật local LiveData
                val updatedList = _recentTransactions.value?.map {
                    if (it.id == transaction.id) transaction else it
                } ?: emptyList()
                _recentTransactions.postValue(updatedList)

                isSuccess = true
                errorMessage = null
            }.onFailure {
                isSuccess = false
                errorMessage = it.message
            }
        }
    }

    // Delete transaction
    fun deleteTransaction(id: String) {
        repo.deleteTransactionById(id) { result ->
            result.onSuccess {
                val updatedList = _recentTransactions.value?.filterNot { it.id == id } ?: emptyList()
                _recentTransactions.postValue(updatedList)

                isSuccess = true
                errorMessage = null
            }.onFailure {
                isSuccess = false
                errorMessage = it.message
            }
        }
    }

    // LiveData cho transactions
    private val _recentTransactions = MutableLiveData<List<Transaction>>()
    val recentTransactions: LiveData<List<Transaction>> get() = _recentTransactions

    // 🔎 Search transactions
    private val _searchResults = MutableLiveData<List<Transaction>>()
    val searchResults: LiveData<List<Transaction>> get() = _searchResults

    fun fetchRecentTransactions(limit: Long = 20, onDone: () -> Unit) {
        repo.getRecentTransactions(limit) { result ->
            result.onSuccess { list ->
                _recentTransactions.postValue(list)
                errorMessage = null
            }.onFailure {
                errorMessage = it.message
            }
            onDone()
        }
    }

    fun searchTransactions(keyword: String, onDone: () -> Unit) {
        repo.searchTransactions(keyword) { result ->
            result.onSuccess { list ->
                _searchResults.postValue(list)
                errorMessage = null
            }.onFailure {
                errorMessage = it.message
            }
            onDone()
        }
    }

    fun fetchTransactionsByDateRange(start: Timestamp, end: Timestamp, onDone: () -> Unit = {}) {
        repo.getTransactionsByDateRange(start, end) { result ->
            result.onSuccess { list ->
                _recentTransactions.postValue(list)
                errorMessage = null
            }.onFailure {
                errorMessage = it.message
            }
            onDone()
        }
    }

    // ========================= ALERTS =========================
    private val _budgetAlerts = MutableLiveData<List<BudgetAlert>>()
    val budgetAlerts: LiveData<List<BudgetAlert>> get() = _budgetAlerts

    fun fetchBudgetAlerts() {
        repo.checkBudgetAlerts { result ->
            result.onSuccess { alerts ->
                _budgetAlerts.postValue(alerts)
                errorMessage = null
            }.onFailure {
                errorMessage = it.message
            }
        }
    }




    // ========================= BUDGETS =========================

    private val _budgets = MutableLiveData<List<Budgets>>()
    val budgets: LiveData<List<Budgets>> get() = _budgets

    fun addBudgets(budget: Budgets) {
        repo.addBudgets(budget) { result ->
            result.onSuccess {
                isSuccess = true
                errorMessage = null
            }.onFailure {
                isSuccess = false
                errorMessage = it.message
            }
        }
    }

    fun fetchBudgets() {
        repo.getBudgets { result ->
            result.onSuccess { list ->
                _budgets.postValue(list)
                errorMessage = null
            }.onFailure {
                errorMessage = it.message
            }
        }
    }

    fun editBudget(budgetId: String, newAmount: Long, newCategoryId: String? = null) {
        repo.updateBudget(budgetId, newCategoryId, newAmount) { result ->
            result.onSuccess {
                val updatedList = _budgets.value?.map {
                    if (it.id == budgetId) {
                        it.copy(
                            amount = newAmount,
                            categoryId = newCategoryId ?: it.categoryId
                        )
                    } else it
                } ?: emptyList()
                _budgets.postValue(updatedList)
                isSuccess = true
                errorMessage = null
            }.onFailure {
                isSuccess = false
                errorMessage = it.message
            }
        }
    }

    fun deleteBudget(id: String) {
        repo.deleteBudgetById(id) { result ->
            result.onSuccess {
                fetchBudgets()
            }.onFailure {
                // xử lý lỗi
            }
        }
    }

    // Reset state
    fun resetState() {
        isSuccess = null
        errorMessage = null
    }
}
