package com.splitease.data.local.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: Int,
    val username: String,
    val email: String,
    @ColumnInfo(name = "display_name") val displayName: String?,
    @ColumnInfo(name = "avatar_url") val avatarUrl: String?,
    @ColumnInfo(name = "created_at") val createdAt: String?
)

@Entity(tableName = "groups")
data class GroupEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val description: String?,
    val category: String,
    @ColumnInfo(name = "image_url") val imageUrl: String?,
    @ColumnInfo(name = "created_by") val createdBy: Int,
    @ColumnInfo(name = "created_at") val createdAt: String?,
    @ColumnInfo(name = "member_count") val memberCount: Int,
    @ColumnInfo(name = "is_active") val isActive: Boolean = true
)

@Entity(tableName = "expenses")
data class ExpenseEntity(
    @PrimaryKey val id: Int,
    @ColumnInfo(name = "group_id") val groupId: Int,
    @ColumnInfo(name = "paid_by") val paidBy: Int,
    @ColumnInfo(name = "payer_name") val payerName: String?,
    val amount: Double,
    val description: String,
    val category: String,
    @ColumnInfo(name = "split_type") val splitType: String,
    val date: String?,
    val notes: String?,
    @ColumnInfo(name = "created_at") val createdAt: String?
)

@Entity(tableName = "expense_splits")
data class ExpenseSplitEntity(
    @PrimaryKey val id: Int,
    @ColumnInfo(name = "expense_id") val expenseId: Int,
    @ColumnInfo(name = "user_id") val userId: Int,
    val username: String?,
    @ColumnInfo(name = "display_name") val displayName: String?,
    @ColumnInfo(name = "amount_owed") val amountOwed: Double,
    @ColumnInfo(name = "is_settled") val isSettled: Boolean
)
