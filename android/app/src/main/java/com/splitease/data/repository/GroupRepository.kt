package com.splitease.data.repository

import androidx.lifecycle.LiveData
import com.splitease.data.local.dao.GroupDao
import com.splitease.data.local.entities.GroupEntity
import com.splitease.data.remote.api.RetrofitClient
import com.splitease.data.remote.dto.*

/**
 * Repository for group operations with offline-first support.
 */
class GroupRepository(private val groupDao: GroupDao) {

    private val api = RetrofitClient.apiService

    /** Get groups from local cache as LiveData */
    fun getLocalGroups(): LiveData<List<GroupEntity>> = groupDao.getAllGroups()

    /** Fetch groups from server and cache locally */
    suspend fun refreshGroups(): Result<List<GroupDto>> {
        return try {
            val response = api.getGroups()
            if (response.isSuccessful && response.body() != null) {
                val groups = response.body()!!.groups
                // Cache in Room
                val entities = groups.map { it.toEntity() }
                groupDao.deleteAll()
                groupDao.insertGroups(entities)
                Result.success(groups)
            } else {
                Result.failure(Exception("Failed to fetch groups"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createGroup(name: String, description: String?, category: String,
                            memberIds: List<Int>?): Result<GroupDto> {
        return try {
            val response = api.createGroup(
                CreateGroupRequest(name, description, category, memberIds)
            )
            if (response.isSuccessful && response.body() != null) {
                val group = response.body()!!.group
                groupDao.insertGroup(group.toEntity())
                Result.success(group)
            } else {
                val error = response.errorBody()?.string() ?: "Failed to create group"
                Result.failure(Exception(error))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getGroupDetail(groupId: Int): Result<GroupDto> {
        return try {
            val response = api.getGroup(groupId)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.group)
            } else {
                Result.failure(Exception("Failed to fetch group"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun addMember(groupId: Int, username: String): Result<String> {
        return try {
            val response = api.addMember(groupId, AddMemberRequest(username = username))
            if (response.isSuccessful) {
                Result.success("Member added")
            } else {
                val error = response.errorBody()?.string() ?: "Failed to add member"
                Result.failure(Exception(error))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteGroup(groupId: Int): Result<String> {
        return try {
            val response = api.deleteGroup(groupId)
            if (response.isSuccessful) {
                Result.success("Group deleted")
            } else {
                Result.failure(Exception("Failed to delete group"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun GroupDto.toEntity() = GroupEntity(
        id = id, name = name, description = description,
        category = category, imageUrl = imageUrl, createdBy = createdBy,
        createdAt = createdAt, memberCount = memberCount, isActive = isActive
    )
}
