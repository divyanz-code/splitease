package com.splitease.viewmodel

import android.app.Application
import androidx.lifecycle.*
import com.splitease.SplitEaseApp
import com.splitease.data.local.entities.ExpenseEntity
import com.splitease.data.remote.dto.*
import com.splitease.data.repository.ExpenseRepository
import kotlinx.coroutines.launch

class ExpenseViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ExpenseRepository

    init {
        val db = (application as SplitEaseApp).database
        repository = ExpenseRepository(db.expenseDao())
    }

    private val _currentGroupId = MutableLiveData<Int>()

    val localExpenses: LiveData<List<ExpenseEntity>> = _currentGroupId.switchMap { groupId ->
        repository.getLocalExpenses(groupId)
    }

    private val _refreshResult = MutableLiveData<Result<List<ExpenseDto>>>()
    val refreshResult: LiveData<Result<List<ExpenseDto>>> = _refreshResult

    private val _addResult = MutableLiveData<Result<ExpenseDto>>()
    val addResult: LiveData<Result<ExpenseDto>> = _addResult

    private val _balances = MutableLiveData<Result<GroupBalanceResponse>>()
    val balances: LiveData<Result<GroupBalanceResponse>> = _balances

    private val _overallBalances = MutableLiveData<Result<OverallBalanceResponse>>()
    val overallBalances: LiveData<Result<OverallBalanceResponse>> = _overallBalances

    private val _history = MutableLiveData<Result<List<HistoryItemDto>>>()
    val history: LiveData<Result<List<HistoryItemDto>>> = _history

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    fun setGroupId(groupId: Int) {
        _currentGroupId.value = groupId
    }

    fun refreshExpenses(groupId: Int) {
        _isLoading.value = true
        viewModelScope.launch {
            val result = repository.refreshExpenses(groupId)
            _refreshResult.value = result
            _isLoading.value = false
        }
    }

    fun addExpense(groupId: Int, request: CreateExpenseRequest) {
        _isLoading.value = true
        viewModelScope.launch {
            val result = repository.addExpense(groupId, request)
            _addResult.value = result
            _isLoading.value = false
        }
    }

    fun deleteExpense(expenseId: Int, callback: (Result<String>) -> Unit) {
        viewModelScope.launch {
            val result = repository.deleteExpense(expenseId)
            callback(result)
        }
    }

    fun loadGroupBalances(groupId: Int) {
        _isLoading.value = true
        viewModelScope.launch {
            val result = repository.getGroupBalances(groupId)
            _balances.value = result
            _isLoading.value = false
        }
    }

    fun loadOverallBalances() {
        _isLoading.value = true
        viewModelScope.launch {
            val result = repository.getOverallBalances()
            _overallBalances.value = result
            _isLoading.value = false
        }
    }

    fun loadHistory(groupId: Int) {
        viewModelScope.launch {
            val result = repository.getHistory(groupId)
            _history.value = result
        }
    }

    fun settleUp(request: CreateSettlementRequest, callback: (Result<SettlementDto>) -> Unit) {
        viewModelScope.launch {
            val result = repository.createSettlement(request)
            callback(result)
        }
    }
}
