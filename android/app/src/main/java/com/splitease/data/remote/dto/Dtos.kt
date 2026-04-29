package com.splitease.data.remote.dto

import com.google.gson.annotations.SerializedName

// ==================== Auth DTOs ====================

data class LoginRequest(
    val email: String,
    val password: String
)

data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String,
    @SerializedName("display_name") val displayName: String?
)

data class AuthResponse(
    val message: String,
    val user: UserDto,
    @SerializedName("access_token") val accessToken: String,
    @SerializedName("refresh_token") val refreshToken: String
)

data class UserDto(
    val id: Int,
    val username: String,
    val email: String,
    @SerializedName("display_name") val displayName: String?,
    @SerializedName("avatar_url") val avatarUrl: String?,
    @SerializedName("created_at") val createdAt: String?
)

data class UserSearchResponse(
    val users: List<UserDto>
)

// ==================== Group DTOs ====================

data class CreateGroupRequest(
    val name: String,
    val description: String?,
    val category: String = "general",
    @SerializedName("member_ids") val memberIds: List<Int>? = null
)

data class GroupDto(
    val id: Int,
    val name: String,
    val description: String?,
    val category: String,
    @SerializedName("image_url") val imageUrl: String?,
    @SerializedName("created_by") val createdBy: Int,
    @SerializedName("created_at") val createdAt: String?,
    @SerializedName("member_count") val memberCount: Int,
    @SerializedName("is_active") val isActive: Boolean,
    val members: List<MemberDto>?
)

data class MemberDto(
    val id: Int,
    @SerializedName("group_id") val groupId: Int,
    @SerializedName("user_id") val userId: Int,
    val username: String?,
    @SerializedName("display_name") val displayName: String?,
    val role: String,
    @SerializedName("joined_at") val joinedAt: String?
)

data class GroupListResponse(
    val groups: List<GroupDto>
)

data class GroupResponse(
    val group: GroupDto,
    val message: String?
)

data class AddMemberRequest(
    @SerializedName("user_id") val userId: Int? = null,
    val username: String? = null,
    val email: String? = null
)

// ==================== Expense DTOs ====================

data class CreateExpenseRequest(
    val amount: Double,
    val description: String,
    val category: String = "general",
    @SerializedName("split_type") val splitType: String = "equal",
    @SerializedName("paid_by") val paidBy: Int? = null,
    @SerializedName("participant_ids") val participantIds: List<Int>? = null,
    @SerializedName("splits_data") val splitsData: Map<String, Double>? = null,
    val notes: String? = null
)

data class ExpenseDto(
    val id: Int,
    @SerializedName("group_id") val groupId: Int,
    @SerializedName("paid_by") val paidBy: Int,
    @SerializedName("payer_name") val payerName: String?,
    val amount: Double,
    val description: String,
    val category: String,
    @SerializedName("split_type") val splitType: String,
    val date: String?,
    val notes: String?,
    @SerializedName("created_at") val createdAt: String?,
    val splits: List<SplitDto>?
)

data class SplitDto(
    val id: Int,
    @SerializedName("expense_id") val expenseId: Int,
    @SerializedName("user_id") val userId: Int,
    val username: String?,
    @SerializedName("display_name") val displayName: String?,
    @SerializedName("amount_owed") val amountOwed: Double,
    @SerializedName("is_settled") val isSettled: Boolean
)

data class ExpenseListResponse(
    val expenses: List<ExpenseDto>,
    val total: Int,
    val page: Int,
    val pages: Int,
    @SerializedName("has_next") val hasNext: Boolean
)

data class ExpenseResponse(
    val expense: ExpenseDto,
    val message: String?
)

// ==================== Balance DTOs ====================

data class BalanceDto(
    @SerializedName("user_id") val userId: Int,
    val username: String,
    @SerializedName("display_name") val displayName: String,
    val balance: Double,
    val status: String
)

data class SimplifiedDebtDto(
    @SerializedName("from_user_id") val fromUserId: Int,
    @SerializedName("from_user_name") val fromUserName: String?,
    @SerializedName("to_user_id") val toUserId: Int,
    @SerializedName("to_user_name") val toUserName: String?,
    val amount: Double
)

data class GroupBalanceResponse(
    val balances: List<BalanceDto>,
    @SerializedName("simplified_debts") val simplifiedDebts: List<SimplifiedDebtDto>,
    @SerializedName("total_expenses") val totalExpenses: Double
)

data class GroupSummaryDto(
    @SerializedName("group_id") val groupId: Int,
    @SerializedName("group_name") val groupName: String,
    val balance: Double,
    val status: String
)

data class OverallBalanceResponse(
    @SerializedName("total_owed_to_you") val totalOwedToYou: Double,
    @SerializedName("total_you_owe") val totalYouOwe: Double,
    @SerializedName("net_balance") val netBalance: Double,
    @SerializedName("group_summaries") val groupSummaries: List<GroupSummaryDto>
)

// ==================== Settlement DTOs ====================

data class CreateSettlementRequest(
    @SerializedName("group_id") val groupId: Int,
    @SerializedName("to_user_id") val toUserId: Int,
    val amount: Double,
    val notes: String? = null
)

data class SettlementDto(
    val id: Int,
    @SerializedName("group_id") val groupId: Int,
    @SerializedName("from_user") val fromUser: UserRefDto?,
    @SerializedName("to_user") val toUser: UserRefDto?,
    val amount: Double,
    val notes: String?,
    @SerializedName("settled_at") val settledAt: String?
)

data class UserRefDto(
    val id: Int,
    val name: String
)

data class SettlementListResponse(
    val settlements: List<SettlementDto>
)

data class SettlementResponse(
    val settlement: SettlementDto,
    val message: String?
)

// ==================== History ====================

data class HistoryItemDto(
    val type: String,
    val id: Int,
    val description: String,
    val amount: Double,
    @SerializedName("payer_name") val payerName: String?,
    @SerializedName("from_user") val fromUser: String?,
    @SerializedName("to_user") val toUser: String?,
    val category: String?,
    val date: String?
)

data class HistoryResponse(
    val history: List<HistoryItemDto>
)

// ==================== Common ====================

data class ErrorResponse(
    val error: String
)

data class MessageResponse(
    val message: String
)
