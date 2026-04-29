package com.splitease.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.splitease.data.local.entities.ExpenseEntity
import com.splitease.data.local.entities.ExpenseSplitEntity

@Dao
interface ExpenseDao {

    @Query("SELECT * FROM expenses WHERE group_id = :groupId ORDER BY date DESC")
    fun getExpensesByGroup(groupId: Int): LiveData<List<ExpenseEntity>>

    @Query("SELECT * FROM expenses WHERE id = :expenseId")
    suspend fun getExpenseById(expenseId: Int): ExpenseEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpenses(expenses: List<ExpenseEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpense(expense: ExpenseEntity)

    @Query("DELETE FROM expenses WHERE group_id = :groupId")
    suspend fun deleteByGroup(groupId: Int)

    @Query("DELETE FROM expenses")
    suspend fun deleteAll()

    // Splits
    @Query("SELECT * FROM expense_splits WHERE expense_id = :expenseId")
    fun getSplitsByExpense(expenseId: Int): LiveData<List<ExpenseSplitEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSplits(splits: List<ExpenseSplitEntity>)

    @Query("DELETE FROM expense_splits WHERE expense_id = :expenseId")
    suspend fun deleteSplitsByExpense(expenseId: Int)
}
