package com.splitease.viewmodel

import android.app.Application
import androidx.lifecycle.*
import com.splitease.SplitEaseApp
import com.splitease.data.local.entities.GroupEntity
import com.splitease.data.remote.dto.GroupDto
import com.splitease.data.repository.GroupRepository
import kotlinx.coroutines.launch

class GroupViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: GroupRepository

    init {
        val db = (application as SplitEaseApp).database
        repository = GroupRepository(db.groupDao())
    }

    /** Local cached groups observed via LiveData */
    val localGroups: LiveData<List<GroupEntity>> = repository.getLocalGroups()

    private val _refreshResult = MutableLiveData<Result<List<GroupDto>>>()
    val refreshResult: LiveData<Result<List<GroupDto>>> = _refreshResult

    private val _createResult = MutableLiveData<Result<GroupDto>>()
    val createResult: LiveData<Result<GroupDto>> = _createResult

    private val _groupDetail = MutableLiveData<Result<GroupDto>>()
    val groupDetail: LiveData<Result<GroupDto>> = _groupDetail

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    fun refreshGroups() {
        _isLoading.value = true
        viewModelScope.launch {
            val result = repository.refreshGroups()
            _refreshResult.value = result
            _isLoading.value = false
        }
    }

    fun createGroup(name: String, description: String?, category: String,
                    memberIds: List<Int>? = null) {
        _isLoading.value = true
        viewModelScope.launch {
            val result = repository.createGroup(name, description, category, memberIds)
            _createResult.value = result
            _isLoading.value = false
        }
    }

    fun getGroupDetail(groupId: Int) {
        _isLoading.value = true
        viewModelScope.launch {
            val result = repository.getGroupDetail(groupId)
            _groupDetail.value = result
            _isLoading.value = false
        }
    }

    fun addMember(groupId: Int, username: String, callback: (Result<String>) -> Unit) {
        viewModelScope.launch {
            val result = repository.addMember(groupId, username)
            callback(result)
        }
    }

    fun deleteGroup(groupId: Int, callback: (Result<String>) -> Unit) {
        viewModelScope.launch {
            val result = repository.deleteGroup(groupId)
            callback(result)
        }
    }
}
