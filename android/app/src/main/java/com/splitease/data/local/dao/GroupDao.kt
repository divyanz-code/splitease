package com.splitease.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.splitease.data.local.entities.GroupEntity

@Dao
interface GroupDao {

    @Query("SELECT * FROM groups WHERE is_active = 1 ORDER BY created_at DESC")
    fun getAllGroups(): LiveData<List<GroupEntity>>

    @Query("SELECT * FROM groups WHERE id = :groupId")
    suspend fun getGroupById(groupId: Int): GroupEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGroups(groups: List<GroupEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGroup(group: GroupEntity)

    @Delete
    suspend fun deleteGroup(group: GroupEntity)

    @Query("DELETE FROM groups")
    suspend fun deleteAll()
}
