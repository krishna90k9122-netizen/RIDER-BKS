package com.example.riderbks.network

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Complete REST contract for BKS Rider backend (/api/rider/ endpoints).
 * Security: Customer JWTs are rejected by requireRiderAuth middleware.
 * Security: deliveryPin is NEVER returned by any GET /api/rider/orders/ endpoint.
 */
interface RiderApiService {

    @POST("api/rider/auth/send-otp")
    suspend fun sendOtp(@Body body: SendOtpRequest): Response<SendOtpResponse>

    @POST("api/rider/auth/verify-otp")
    suspend fun verifyOtp(@Body body: VerifyOtpRequest): Response<VerifyOtpResponse>

    @GET("api/rider/profile")
    suspend fun getProfile(): Response<RiderProfileResponse>

    @POST("api/rider/kyc")
    suspend fun submitKyc(@Body body: KycSubmitRequest): Response<KycSubmitResponse>

    @POST("api/rider/kyc/upload")
    suspend fun uploadKycDocument(@Body body: KycUploadRequest): Response<KycUploadResponse>

    @PATCH("api/rider/availability")
    suspend fun updateAvailability(@Body body: AvailabilityRequest): Response<AvailabilityResponse>

    @POST("api/rider/fcm-token")
    suspend fun registerFcmToken(@Body body: FcmTokenRequest): Response<GenericSuccessResponse>

    @POST("api/rider/location")
    suspend fun pushLocation(@Body body: LocationUpdateRequest): Response<GenericSuccessResponse>

    @GET("api/rider/orders/offers")
    suspend fun getOrderOffers(): Response<OrderOffersResponse>

    @GET("api/rider/orders/active")
    suspend fun getActiveOrder(): Response<ActiveOrderResponse>

    @GET("api/rider/orders/history")
    suspend fun getOrderHistory(): Response<OrderHistoryResponse>

    @POST("api/rider/orders/{orderCode}/accept")
    suspend fun acceptOrder(@Path("orderCode") orderCode: String): Response<AcceptOrderResponse>

    @POST("api/rider/orders/{orderCode}/reject")
    suspend fun rejectOrder(
        @Path("orderCode") orderCode: String,
        @Body body: RejectOrderRequest = RejectOrderRequest()
    ): Response<GenericSuccessResponse>

    @PATCH("api/rider/orders/{orderCode}/status")
    suspend fun updateOrderStatus(
        @Path("orderCode") orderCode: String,
        @Body body: UpdateOrderStatusRequest
    ): Response<UpdateOrderStatusResponse>

    @GET("api/rider/orders/{orderCode}/messages")
    suspend fun getOrderMessages(
        @Path("orderCode") orderCode: String
    ): Response<OrderMessagesResponse>

    @POST("api/rider/orders/{orderCode}/messages")
    suspend fun sendOrderMessage(
        @Path("orderCode") orderCode: String,
        @Body body: SendMessageRequest
    ): Response<OrderMessagesResponse>

    @GET("api/rider/earnings")
    suspend fun getEarnings(
        @Query("range") range: String = "today"
    ): Response<EarningsSummaryResponse>

    @POST("api/rider/earnings/payout")
    suspend fun requestPayout(@Body body: MoneyActionRequest): Response<MoneyActionResponse>

    @POST("api/rider/earnings/settle-cod")
    suspend fun settleCod(@Body body: MoneyActionRequest): Response<MoneyActionResponse>

    @GET("api/rider/notifications")
    suspend fun getNotifications(): Response<RiderNotificationsResponse>

    @POST("api/rider/notifications/read-all")
    suspend fun markAllNotificationsRead(): Response<GenericSuccessResponse>

    @GET("api/rider/support/tickets")
    suspend fun getSupportTickets(): Response<RiderSupportTicketsResponse>

    @POST("api/rider/support/tickets")
    suspend fun createSupportTicket(@Body body: CreateSupportTicketRequest): Response<CreateSupportTicketResponse>
}
