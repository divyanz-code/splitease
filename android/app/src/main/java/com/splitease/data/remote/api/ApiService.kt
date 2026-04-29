package com.splitease.data.remote.api

import com.splitease.data.remote.dto.*
import retrofit2.Response
import retrofit2.http.*

/**
 * Retrofit API service interface defining all backend endpoints.
 */
interface ApiService {

    // ==================== Auth ====================

    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<AuthResponse>

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>

    @GET("auth/profile")
    suspend fun getProfile(): Response<Map<String, UserDto>>

    @PUT("auth/profile")
    suspend fun updateProfile(@Body body: Map<String, String>): Response<Map<String, UserDto>>

    @GET("auth/search")
    suspend fun searchUsers(@Query("q") query: String): Response<UserSearchResponse>

    // ==================== Groups ====================

    @POST("groups")
    suspend fun createGroup(@Body request: CreateGroupRequest): Response<GroupResponse>

    @GET("groups")
    suspend fun getGroups(): Response<GroupListResponse>

    @GET("groups/{id}")
    suspend fun getGroup(@Path("id") groupId: Int): Response<GroupResponse>

    @PUT("groups/{id}")
    suspend fun updateGroup(
        @Path("id") groupId: Int,
        @Body body: Map<String, String>
    ): Response<GroupResponse>

    @DELETE("groups/{id}")
    suspend fun deleteGroup(@Path("id") groupId: Int): Response<MessageResponse>

    @POST("groups/{id}/members")
    suspend fun addMember(
        @Path("id") groupId: Int,
        @Body request: AddMemberRequest
    ): Response<Map<String, Any>>

    @DELETE("groups/{groupId}/members/{userId}")
    suspend fun removeMember(
        @Path("groupId") groupId: Int,
        @Path("userId") userId: Int
    ): Response<MessageResponse>

    // ==================== Expenses ====================

    @POST("groups/{groupId}/expenses")
    suspend fun addExpense(
        @Path("groupId") groupId: Int,
        @Body request: CreateExpenseRequest
    ): Response<ExpenseResponse>

    @GET("groups/{groupId}/expenses")
    suspend fun getExpenses(
        @Path("groupId") groupId: Int,
        @Query("page") page: Int = 1,
        @Query("per_page") perPage: Int = 20
    ): Response<ExpenseListResponse>

    @GET("expenses/{id}")
    suspend fun getExpense(@Path("id") expenseId: Int): Response<ExpenseResponse>

    @PUT("expenses/{id}")
    suspend fun updateExpense(
        @Path("id") expenseId: Int,
        @Body request: CreateExpenseRequest
    ): Response<ExpenseResponse>

    @DELETE("expenses/{id}")
    suspend fun deleteExpense(@Path("id") expenseId: Int): Response<MessageResponse>

    // ==================== Balances ====================

    @GET("groups/{groupId}/balances")
    suspend fun getGroupBalances(
        @Path("groupId") groupId: Int
    ): Response<GroupBalanceResponse>

    @GET("balances")
    suspend fun getOverallBalances(): Response<OverallBalanceResponse>

    // ==================== Settlements ====================

    @POST("settlements")
    suspend fun createSettlement(
        @Body request: CreateSettlementRequest
    ): Response<SettlementResponse>

    @GET("groups/{groupId}/settlements")
    suspend fun getSettlements(
        @Path("groupId") groupId: Int
    ): Response<SettlementListResponse>

    @GET("groups/{groupId}/history")
    suspend fun getHistory(
        @Path("groupId") groupId: Int
    ): Response<HistoryResponse>
}
