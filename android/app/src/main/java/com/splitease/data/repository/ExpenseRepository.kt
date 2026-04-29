package com.splitease.data.repository

import androidx.lifecycle.LiveData
import com.splitease.data.local.dao.ExpenseDao
import com.splitease.data.local.entities.ExpenseEntity
import com.splitease.data.local.entities.ExpenseSplitEntity
import com.splitease.data.remote.api.RetrofitClient
import com.splitease.data.remote.dto.*

/**
 * Repository for expense operations with offline caching.
 */
class ExpenseRepository(private val expenseDao: ExpenseDao) {

    private val api = RetrofitClient.apiService

    fun getLocalExpenses(groupId: Int): LiveData<List<ExpenseEntity>> =
        expenseDao.getExpensesByGroup(groupId)

    suspend fun refreshExpenses(groupId: Int): Result<List<ExpenseDto>> {
        return try {
            val response = api.getExpenses(groupId)
            if (response.isSuccessful && response.body() != null) {
                val expenses = response.body()!!.expenses
                expenseDao.deleteByGroup(groupId)
                expenseDao.insertExpenses(expenses.map { it.toEntity() })
                // Cache splits too
                expenses.forEach { expense ->
                    expense.splits?.let { splits ->
                        expenseDao.insertSplits(splits.map { it.toEntity() })
                    }
                }
                Result.success(expenses)
            } else {
                Result.failure(Exception("Failed to fetch expenses"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun addExpense(groupId: Int, request: CreateExpenseRequest): Result<ExpenseDto> {
        return try {
            val response = api.addExpense(groupId, request)
            if (response.isSuccessful && response.body() != null) {
                val expense = response.body()!!.expense
                expenseDao.insertExpense(expense.toEntity())
                expense.splits?.let { splits ->
                    expenseDao.insertSplits(splits.map { it.toEntity() })
                }
                Result.success(expense)
            } else {
                val error = response.errorBody()?.string() ?: "Failed to add expense"
                Result.failure(Exception(error))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteExpense(expenseId: Int): Result<String> {
        return try {
            val response = api.deleteExpense(expenseId)
            if (response.isSuccessful) {
                Result.success("Expense deleted")
            } else {
                Result.failure(Exception("Failed to delete expense"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getGroupBalances(groupId: Int): Result<GroupBalanceResponse> {
        return try {
            val response = api.getGroupBalances(groupId)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Failed to fetch balances"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getOverallBalances(): Result<OverallBalanceResponse> {
        return try {
            val response = api.getOverallBalances()
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Failed to fetch balances"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createSettlement(request: CreateSettlementRequest): Result<SettlementDto> {
        return try {
            val response = api.createSettlement(request)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.settlement)
            } else {
                val error = response.errorBody()?.string() ?: "Failed to record settlement"
                Result.failure(Exception(error))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getHistory(groupId: Int): Result<List<HistoryItemDto>> {
        return try {
            val response = api.getHistory(groupId)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.history)
            } else {
                Result.failure(Exception("Failed to fetch history"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun ExpenseDto.toEntity() = ExpenseEntity(
        id = id, groupId = groupId, paidBy = paidBy, payerName = payerName,
        amount = amount, description = description, category = category,
        splitType = splitType, date = date, notes = notes, createdAt = createdAt
    )

    private fun SplitDto.toEntity() = ExpenseSplitEntity(
        id = id, expenseId = expenseId, userId = userId, username = username,
        displayName = displayName, amountOwed = amountOwed, isSettled = isSettled
    )
}
