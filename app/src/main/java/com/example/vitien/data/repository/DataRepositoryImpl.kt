package com.example.vitien.data.repository

import android.util.Log
import com.example.vitien.domain.model.AlertStatus
import com.example.vitien.domain.model.BudgetAlert
import com.example.vitien.domain.model.Budgets
import com.example.vitien.domain.model.CategoryStat
import com.example.vitien.domain.model.Transaction
import com.example.vitien.domain.serviceInterface.DataRepository
import com.example.vitien.utils.getCategoryColorById
import com.example.vitien.utils.getCategoryNameById
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Calendar

class DataRepositoryImpl : DataRepository {

    val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()



    // transactions

    override fun createTraction(
        transaction: Transaction,
        callback: (Result<Unit>) -> Unit
    ) {
        val uid = auth.currentUser?.uid
        if (uid == null) {
            callback(Result.failure(Exception("User not logged in")))
            return
        }

        // Dữ liệu để lưu vào Firestore
        val transactionData = hashMapOf(
            "uid" to uid,
            "name" to transaction.name,
            "type" to transaction.type,
            "amount" to transaction.amount,
            "categoryId" to transaction.categoryId,
            "note" to transaction.note,
            "date" to transaction.date, // Ngày giao dịch
            "createdAt" to FieldValue.serverTimestamp() // Ngày tạo
        )

        firestore.collection("Transactions")
            .add(transactionData)
            .addOnSuccessListener {
                callback(Result.success(Unit))
            }
            .addOnFailureListener { e ->
                callback(Result.failure(e))
            }
    }

    override fun deleteTransactionById(transactionId: String, callback: (Result<Unit>) -> Unit) {
        val uid = auth.currentUser?.uid
        if (uid == null) {
            callback(Result.failure(Exception("User not logged in")))
            return
        }

        firestore.collection("Transactions")
            .document(transactionId)
            .delete()
            .addOnSuccessListener {
                callback(Result.success(Unit))
            }
            .addOnFailureListener { e ->
                callback(Result.failure(e))
            }
    }

    override fun updateTransaction(
        transaction: Transaction,
        callback: (Result<Unit>) -> Unit
    ) {
        val uid = auth.currentUser?.uid
        if (uid == null) {
            callback(Result.failure(Exception("User not logged in")))
            return
        }

        if (transaction.id.isEmpty()) {
            callback(Result.failure(Exception("Transaction ID is missing")))
            return
        }

        val updateData = hashMapOf(
            "uid" to uid,
            "name" to transaction.name,
            "type" to transaction.type,
            "amount" to transaction.amount,
            "categoryId" to transaction.categoryId,
            "note" to transaction.note,
            "date" to (transaction.date ?: FieldValue.serverTimestamp()),
            "updatedAt" to FieldValue.serverTimestamp()
        )

        firestore.collection("Transactions")
            .document(transaction.id)   // 👈 dùng id trong transaction
            .update(updateData)
            .addOnSuccessListener { callback(Result.success(Unit)) }
            .addOnFailureListener { e -> callback(Result.failure(e)) }
    }



    override fun getRecentTransactions(
        limit: Long ,
        callback: (Result<List<Transaction>>) -> Unit
    ) {
        val uid = auth.currentUser?.uid
        if (uid == null) {
            callback(Result.failure(Exception("User not logged in")))
            return
        }

        firestore.collection("Transactions")
            .whereEqualTo("uid", uid)
            .orderBy("date", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .limit(limit)
            .get()
            .addOnSuccessListener { result ->
                val transactionList = result.documents.mapNotNull { doc ->
                    doc.toObject(Transaction::class.java)?.copy(id = doc.id)
                }
                for (doc in result.documents) {
                    println("Transaction raw: ${doc.data}")
                }
                callback(Result.success(transactionList))
            }
            .addOnFailureListener { e ->
                callback(Result.failure(e))
            }
    }

    override fun searchTransactions(
        keyword: String,
        callback: (Result<List<Transaction>>) -> Unit
    ) {
        val uid = auth.currentUser?.uid
        if (uid == null) {
            callback(Result.failure(Exception("User not logged in")))
            return
        }

        // Nếu keyword rỗng thì trả về hết
        if (keyword.isBlank()) {
            getRecentTransactions(50, callback) // ví dụ lấy 50 giao dịch gần nhất
            return
        }

        firestore.collection("Transactions")
            .whereEqualTo("uid", uid)
            .orderBy("name")
            .startAt(keyword)
            .endAt(keyword + "\uf8ff") // hack để tìm prefix
            .get()
            .addOnSuccessListener { result ->
                val transactionList = result.documents.mapNotNull { doc ->
                    doc.toObject(Transaction::class.java)?.copy(id = doc.id)
                }
                callback(Result.success(transactionList))
            }
            .addOnFailureListener { e ->
                callback(Result.failure(e))
            }
    }

    override fun getTransactionsByDateRange(
        startDate: Timestamp,
        endDate: Timestamp,
        callback: (Result<List<Transaction>>) -> Unit
    ) {
        val uid = auth.currentUser?.uid
        if (uid == null) {
            callback(Result.failure(Exception("User not logged in")))
            return
        }

        firestore.collection("Transactions")
            .whereEqualTo("uid", uid)
            .whereGreaterThanOrEqualTo("date", startDate)
            .whereLessThanOrEqualTo("date", endDate)
            .orderBy("date", com.google.firebase.firestore.Query.Direction.ASCENDING)
            .get()
            .addOnSuccessListener { result ->
                val transactionList = result.documents.mapNotNull { doc ->
                    doc.toObject(Transaction::class.java)?.copy(id = doc.id)
                }
                for (doc in result.documents) {
                    println("Transaction raw: ${doc.data}")
                }
                callback(Result.success(transactionList))
            }
            .addOnFailureListener { e ->
                callback(Result.failure(e))
            }
    }

    override fun getMonthlyBalance(
        callback: (Result<Triple<Long, Long, Long>>) -> Unit
    ) {
        val uid = auth.currentUser?.uid
        if (uid == null) {
            callback(Result.failure(Exception("User not logged in")))
            return
        }

        val calendar = Calendar.getInstance() // lấy thời gian hiện tại
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH) // 0-based (0 = Jan)

        // Ngày đầu tháng
        calendar.set(year, month, 1, 0, 0, 0)
        val startTimestamp = Timestamp(calendar.time)

        // Ngày cuối tháng
        calendar.set(Calendar.DAY_OF_MONTH, calendar.getActualMaximum(Calendar.DAY_OF_MONTH))
        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        calendar.set(Calendar.SECOND, 59)
        val endTimestamp = Timestamp(calendar.time)

        firestore.collection("Transactions")
            .whereEqualTo("uid", uid)
            .whereGreaterThanOrEqualTo("date", startTimestamp)
            .whereLessThanOrEqualTo("date", endTimestamp)
            .get()
            .addOnSuccessListener { result ->
                var income = 0L
                var expense = 0L
                for (doc in result.documents) {
                    val transaction = doc.toObject(Transaction::class.java)
                    if (transaction != null) {
                        if (transaction.type == 1) income += transaction.amount
                        else expense += transaction.amount
                    }
                }
                val balance = income - expense
                callback(Result.success(Triple(income, expense, balance)))
            }
            .addOnFailureListener { e ->
                callback(Result.failure(e))
            }
    }

    override fun checkBudgetAlerts(callback: (Result<List<BudgetAlert>>) -> Unit) {
        val uid = auth.currentUser?.uid
        if (uid == null) {
            callback(Result.failure(Exception("User not logged in")))
            return
        }

        // Lấy hết budgets trước
        getBudgets { budgetResult ->
            budgetResult.onSuccess { budgets ->
                if (budgets.isEmpty()) {
                    callback(Result.success(emptyList()))
                    return@onSuccess
                }

                // Lấy tất cả giao dịch trong tháng hiện tại
                val calendar = Calendar.getInstance()
                val year = calendar.get(Calendar.YEAR)
                val month = calendar.get(Calendar.MONTH)

                calendar.set(year, month, 1, 0, 0, 0)
                val startTimestamp = Timestamp(calendar.time)

                calendar.set(Calendar.DAY_OF_MONTH, calendar.getActualMaximum(Calendar.DAY_OF_MONTH))
                calendar.set(Calendar.HOUR_OF_DAY, 23)
                calendar.set(Calendar.MINUTE, 59)
                calendar.set(Calendar.SECOND, 59)
                val endTimestamp = Timestamp(calendar.time)

                firestore.collection("Transactions")
                    .whereEqualTo("uid", uid)
                    .whereGreaterThanOrEqualTo("date", startTimestamp)
                    .whereLessThanOrEqualTo("date", endTimestamp)
                    .get()
                    .addOnSuccessListener { result ->
                        val transactions = result.documents.mapNotNull { doc ->
                            doc.toObject(Transaction::class.java)?.copy(id = doc.id)
                        }

                        val alerts = mutableListOf<BudgetAlert>()

                        for (budget in budgets) {
                            val spent = transactions
                                .filter { it.type == 0 && it.categoryId == budget.categoryId }
                                .sumOf { it.amount }

                            val status = when {
                                spent >= budget.amount -> AlertStatus.OVER_LIMIT
                                spent >= budget.amount * 0.8 -> AlertStatus.NEAR_LIMIT
                                spent >= budget.amount * 0.5 -> AlertStatus.OVER_HALF
                                else -> AlertStatus.OK
                            }

                            alerts.add(
                                BudgetAlert(
                                    categoryId = budget.categoryId,
                                    spent = spent.toLong(),
                                    limit = budget.amount,
                                    status = status
                                )
                            )
                        }


                        callback(Result.success(alerts))
                    }
                    .addOnFailureListener { e ->
                        callback(Result.failure(e))
                    }
            }.onFailure {
                callback(Result.failure(it))
            }
        }
    }

    override fun getExpenseStatsThisWeek(
        callback: (Result<List<CategoryStat>>) -> Unit
    ) {
        val uid = auth.currentUser?.uid
        if (uid == null) {
            Log.e("Firestore", "User not logged in")
            callback(Result.failure(Exception("User not logged in")))
            return
        }

        val calendar = Calendar.getInstance()

        // set về đầu tuần (thứ 2)
        calendar.firstDayOfWeek = Calendar.MONDAY
        calendar.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val start = Timestamp(calendar.time)

        // set về cuối tuần (chủ nhật)
        calendar.set(Calendar.DAY_OF_WEEK, Calendar.SUNDAY)
        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        calendar.set(Calendar.SECOND, 59)
        calendar.set(Calendar.MILLISECOND, 999)
        val end = Timestamp(calendar.time)

        firestore.collection("Transactions")
            .whereEqualTo("uid", uid)
            .whereEqualTo("type", 0) // 0 = expense
            .whereGreaterThanOrEqualTo("date", start)
            .whereLessThanOrEqualTo("date", end)
            .get()
            .addOnSuccessListener { txResult ->
                val transactions = txResult.documents.mapNotNull { doc ->
                    doc.toObject(Transaction::class.java)?.copy(id = doc.id)
                }

                for (doc in txResult.documents) {
                    Log.d("Firestore", "cua tuan nay chart")
                    Log.d("Firestore", "Transaction raw: ${doc.data}")
                }

                val stats = transactions.groupBy { it.categoryId }.map { (catId, txs) ->
                    CategoryStat(
                        name = getCategoryNameById(catId),
                        value = txs.sumOf { it.amount.toDouble() }.toFloat(),
                        color = getCategoryColorById(catId)
                    )
                }

                Log.d("Firestore", "Category Stats (this week): $stats")
                callback(Result.success(stats))
            }
            .addOnFailureListener { e ->
                Log.e("Firestore", "Error getting transactions", e)
                callback(Result.failure(e))
            }
    }


    override fun getExpenseStatsByMonth(
        year: Int,
        month: Int,
        callback: (Result<List<CategoryStat>>) -> Unit
    ) {
        val uid = auth.currentUser?.uid
        if (uid == null) {
            Log.e("Firestore", "User not logged in")
            callback(Result.failure(Exception("User not logged in")))
            return
        }

        val calendar = Calendar.getInstance()
        calendar.set(year, month, 1, 0, 0, 0)
        val start = Timestamp(calendar.time)

        calendar.set(Calendar.DAY_OF_MONTH, calendar.getActualMaximum(Calendar.DAY_OF_MONTH))
        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        calendar.set(Calendar.SECOND, 59)
        val end = Timestamp(calendar.time)

        firestore.collection("Transactions")
            .whereEqualTo("uid", uid)
            .whereEqualTo("type", 0)
            .whereGreaterThanOrEqualTo("date", start)
            .whereLessThanOrEqualTo("date", end)
            .get()
            .addOnSuccessListener { txResult ->
                val transactions = txResult.documents.mapNotNull { doc ->
                    doc.toObject(Transaction::class.java)?.copy(id = doc.id)
                }

                for (doc in txResult.documents) {
                    Log.d("Firestore", "Transaction raw: ${doc.data}")
                }

                val stats = transactions.groupBy { it.categoryId }.map { (catId, txs) ->
                    CategoryStat(
                        name = getCategoryNameById(catId),
                        value = txs.sumOf { it.amount.toDouble() }.toFloat(),
                        color = getCategoryColorById(catId)
                    )
                }

                Log.d("Firestore", "Category Stats: $stats")

                callback(Result.success(stats))
            }
            .addOnFailureListener { e ->
                Log.e("Firestore", "Error getting transactions", e)
                callback(Result.failure(e))
            }
    }









    // user
    override fun getUserInfo(callback: (Result<Map<String, Any>>) -> Unit) {
        val uid = auth.currentUser?.uid
        if (uid == null) {
            callback(Result.failure(Exception("User not logged in")))
            return
        }

        firestore.collection("users") // Tên collection của bạn
            .document(uid)
            .get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    callback(Result.success(document.data ?: emptyMap()))
                } else {
                    callback(Result.failure(Exception("User not found")))
                }
            }
            .addOnFailureListener { e ->
                callback(Result.failure(e))
            }
    }

    // budgets

    override fun addBudgets(budget: Budgets, callback: (Result<Unit>) -> Unit) {
        val uid = auth.currentUser?.uid
        if (uid == null) {
            callback(Result.failure(Exception("User not logged in")))
            return
        }

        val budgetData = hashMapOf(
            "uid" to uid,
            "categoryId" to budget.categoryId,
            "amount" to budget.amount,
            "period" to budget.period,
            "createdAt" to FieldValue.serverTimestamp()
        )

        firestore.collection("Budgets")
            .add(budgetData)
            .addOnSuccessListener {
                callback(Result.success(Unit))
            }
            .addOnFailureListener { e ->
                callback(Result.failure(e))
            }
    }

    override fun getBudgets(callback: (Result<List<Budgets>>) -> Unit) {
        val uid = auth.currentUser?.uid
        if (uid == null) {
            callback(Result.failure(Exception("User not logged in")))
            return
        }

        firestore.collection("Budgets")
            .whereEqualTo("uid", uid)
            .get()
            .addOnSuccessListener { result ->
                val budgetsList = result.documents.mapNotNull { doc ->
                    doc.toObject(Budgets::class.java)?.copy(id = doc.id)
                }
                callback(Result.success(budgetsList))
            }
            .addOnFailureListener { e ->
                callback(Result.failure(e))
            }
    }

    override fun updateBudget(
        budgetId: String,
        newCategoryId: String? ,
        newAmount: Long?,
        callback: (Result<Unit>) -> Unit
    ) {
        val uid = auth.currentUser?.uid
        if (uid == null) {
            callback(Result.failure(Exception("User not logged in")))
            return
        }

        val updateData = mutableMapOf<String, Any>()
        newAmount?.let { updateData["amount"] = it }
        newCategoryId?.let { updateData["categoryId"] = it }

        firestore.collection("Budgets")
            .document(budgetId)
            .update(updateData)
            .addOnSuccessListener { callback(Result.success(Unit)) }
            .addOnFailureListener { e -> callback(Result.failure(e)) }
    }


    override fun deleteBudgetById(budgetId: String, callback: (Result<Unit>) -> Unit) {
        val uid = auth.currentUser?.uid
        if (uid == null) {
            callback(Result.failure(Exception("User not logged in")))
            return
        }

        firestore.collection("Budgets")
            .document(budgetId)
            .delete()
            .addOnSuccessListener {
                callback(Result.success(Unit))
            }
            .addOnFailureListener { e ->
                callback(Result.failure(e))
            }
    }





}
