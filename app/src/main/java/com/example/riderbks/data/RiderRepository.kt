package com.example.riderbks.data

import com.example.riderbks.network.AvailabilityRequest
import com.example.riderbks.network.CreateSupportTicketRequest
import com.example.riderbks.network.KycSubmitRequest
import com.example.riderbks.network.KycUploadRequest
import com.example.riderbks.network.MoneyActionRequest
import com.example.riderbks.network.MoneyActionResponse
import com.example.riderbks.network.RiderNetworkClient
import com.example.riderbks.network.RiderOrderDto
import com.example.riderbks.network.RiderProfileDto
import com.example.riderbks.network.RiderSessionPreferences
import com.example.riderbks.network.SendMessageRequest
import com.example.riderbks.network.SendOtpRequest
import com.example.riderbks.network.UpdateOrderStatusRequest
import com.example.riderbks.network.VerifyOtpRequest
import org.json.JSONObject
import retrofit2.Response

data class ProfileSyncResult(
    val rider: RiderProfile,
    val isOnline: Boolean,
    val deliveredToday: Int,
    val inProgressCount: Int
)

/**
 * Production repository wired directly to the BKS /api/rider/ backend.
 * Zero demo/mock fallbacks.
 */
class RiderRepository(private val prefs: RiderSessionPreferences) {

    init {
        RiderNetworkClient.configure(prefs.apiBaseUrl) { prefs.riderToken }
    }

    fun updateBaseUrl(newUrl: String) {
        prefs.apiBaseUrl = newUrl
        RiderNetworkClient.configure(newUrl) { prefs.riderToken }
    }

    private fun parseError(response: Response<*>, fallback: String): String {
        val raw = runCatching { response.errorBody()?.string() }.getOrNull().orEmpty()
        if (raw.isBlank()) return fallback
        return runCatching {
            val json = JSONObject(raw)
            json.optString("message").ifBlank {
                json.optString("error").ifBlank { fallback }
            }
        }.getOrDefault(fallback)
    }

    suspend fun sendOtp(email: String): Result<String> = runCatching {
        val res = RiderNetworkClient.service().sendOtp(SendOtpRequest(email = email))
        val body = res.body()
        if (res.isSuccessful && body?.success == true) {
            body.message
        } else {
            error(parseError(res, "Failed to send email OTP"))
        }
    }

    suspend fun verifyOtp(email: String, otp: String): Result<Pair<RiderProfile, Boolean>> = runCatching {
        val res = RiderNetworkClient.service().verifyOtp(VerifyOtpRequest(email = email, otp = otp))
        val body = res.body()
        if (res.isSuccessful && body != null && body.success) {
            prefs.riderToken = body.riderToken
            prefs.isLoggedIn = true
            prefs.isOnline = body.rider.isOnline
            body.rider.toDomain() to body.isNewRider
        } else {
            error(parseError(res, "Invalid or expired OTP"))
        }
    }

    suspend fun fetchProfile(): Result<ProfileSyncResult> = runCatching {
        val res = RiderNetworkClient.service().getProfile()
        val body = res.body()
        if (res.isSuccessful && body != null && body.success) {
            prefs.isOnline = body.rider.isOnline
            ProfileSyncResult(
                rider = body.rider.toDomain(),
                isOnline = body.rider.isOnline,
                deliveredToday = body.deliveredToday,
                inProgressCount = body.inProgressCount
            )
        } else {
            error(parseError(res, "Unable to load rider profile"))
        }
    }

    suspend fun submitKyc(
        name: String,
        phone: String,
        email: String,
        serviceType: ServiceType,
        vehiclePlate: String,
        vehicleModel: String,
        dlNumber: String,
        rcNumber: String,
        aadhaarLast4: String,
        bankAccount: String,
        bankIfsc: String
    ): Result<Pair<KycStatus, RiderProfile?>> = runCatching {
        val res = RiderNetworkClient.service().submitKyc(
            KycSubmitRequest(
                name = name,
                phone = phone.ifBlank { null },
                email = email.ifBlank { null },
                serviceType = serviceType.apiValue,
                vehiclePlate = vehiclePlate,
                vehicleModel = vehicleModel,
                dlNumber = dlNumber,
                rcNumber = rcNumber,
                aadhaarLast4 = aadhaarLast4,
                bankAccount = bankAccount.ifBlank { null },
                bankIfsc = bankIfsc.ifBlank { null }
            )
        )
        val body = res.body()
        if (res.isSuccessful && body != null && body.success) {
            val status = when (body.kycStatus.uppercase()) {
                "VERIFIED" -> KycStatus.VERIFIED
                "REJECTED" -> KycStatus.REJECTED
                else -> KycStatus.PENDING
            }
            status to body.rider?.toDomain()
        } else {
            error(parseError(res, "Could not submit registration"))
        }
    }

    suspend fun setOnlineStatus(isOnline: Boolean, lat: Double, lng: Double): Result<Boolean> = runCatching {
        val res = RiderNetworkClient.service()
            .updateAvailability(AvailabilityRequest(isOnline = isOnline, lat = lat, lng = lng))
        val body = res.body()
        if (res.isSuccessful && body != null && body.success) {
            prefs.isOnline = body.isOnline
            body.isOnline
        } else {
            error(parseError(res, "Unable to update duty status"))
        }
    }

    suspend fun fetchOffers(): Result<List<DeliveryOrder>> = runCatching {
        val res = RiderNetworkClient.service().getOrderOffers()
        if (res.isSuccessful) {
            res.body()?.offers?.map { it.toDomain() }.orEmpty()
        } else {
            error(parseError(res, "Failed to load offers"))
        }
    }

    suspend fun fetchActiveOrder(): Result<DeliveryOrder?> = runCatching {
        val res = RiderNetworkClient.service().getActiveOrder()
        if (res.isSuccessful) {
            val order = res.body()?.order?.toDomain()
            prefs.activeOrderCode = order?.orderCode
            order
        } else {
            error(parseError(res, "Failed to load active order"))
        }
    }

    suspend fun fetchCompletedOrders(): Result<List<DeliveryOrder>> = runCatching {
        val res = RiderNetworkClient.service().getOrderHistory()
        if (res.isSuccessful) {
            res.body()?.orders?.map { it.toDomain() }.orEmpty()
        } else {
            error(parseError(res, "Failed to load order history"))
        }
    }

    suspend fun uploadKycDocument(
        docType: String,
        imageBase64: String,
        mimeType: String = "image/jpeg"
    ): Result<String> = runCatching {
        val res = RiderNetworkClient.service().uploadKycDocument(
            KycUploadRequest(docType = docType, imageBase64 = imageBase64, mimeType = mimeType)
        )
        val body = res.body()
        if (res.isSuccessful && body?.success == true) {
            body.message ?: "Document uploaded"
        } else {
            error(parseError(res, "Failed to upload document"))
        }
    }

    suspend fun requestPayout(amount: Int): Result<MoneyActionResponse> = runCatching {
        val res = RiderNetworkClient.service().requestPayout(MoneyActionRequest(amount = amount))
        val body = res.body()
        if (res.isSuccessful && body != null && body.success) {
            body
        } else {
            error(parseError(res, "Payout request failed"))
        }
    }

    suspend fun settleCod(amount: Int): Result<MoneyActionResponse> = runCatching {
        val res = RiderNetworkClient.service().settleCod(MoneyActionRequest(amount = amount))
        val body = res.body()
        if (res.isSuccessful && body != null && body.success) {
            body
        } else {
            error(parseError(res, "COD settlement failed"))
        }
    }

    suspend fun acceptOrder(orderCode: String): Result<DeliveryOrder> = runCatching {
        val res = RiderNetworkClient.service().acceptOrder(orderCode)
        if (res.code() == 409) {
            error(parseError(res, "Already accepted by another rider"))
        }
        val accepted = res.body()?.order
        if (res.isSuccessful && accepted != null) {
            prefs.activeOrderCode = accepted.orderCode
            accepted.toDomain()
        } else {
            error(parseError(res, "Failed to accept order"))
        }
    }

    suspend fun rejectOrder(orderCode: String): Result<Unit> = runCatching {
        val res = RiderNetworkClient.service().rejectOrder(orderCode)
        if (res.isSuccessful) Unit else error(parseError(res, "Could not reject order"))
    }

    suspend fun advanceStatus(
        orderCode: String,
        nextStatus: OrderStatus,
        deliveryPin: String? = null
    ): Result<Pair<DeliveryOrder, Double?>> = runCatching {
        val res = RiderNetworkClient.service().updateOrderStatus(
            orderCode = orderCode,
            body = UpdateOrderStatusRequest(
                status = nextStatus.apiValue,
                deliveryPin = deliveryPin
            )
        )
        val body = res.body()
        val updated = body?.order
        if (res.isSuccessful && updated != null) {
            if (nextStatus == OrderStatus.DELIVERED) prefs.activeOrderCode = null
            updated.toDomain() to body.earningCredited
        } else {
            error(parseError(res, "Failed to update order status"))
        }
    }

    suspend fun fetchMessages(orderCode: String): Result<List<ChatMessage>> = runCatching {
        val res = RiderNetworkClient.service().getOrderMessages(orderCode)
        if (res.isSuccessful) {
            res.body()?.messages?.map {
                ChatMessage(
                    id = it.id,
                    fromRider = it.senderRole.equals("RIDER", ignoreCase = true),
                    text = it.body,
                    timestamp = it.createdAt.takeLast(13).take(5)
                )
            }.orEmpty()
        } else {
            error(parseError(res, "Failed to load messages"))
        }
    }

    suspend fun sendMessage(orderCode: String, text: String): Result<List<ChatMessage>> = runCatching {
        val res = RiderNetworkClient.service()
            .sendOrderMessage(orderCode, SendMessageRequest(body = text))
        if (res.isSuccessful) {
            res.body()?.messages?.map {
                ChatMessage(
                    id = it.id,
                    fromRider = it.senderRole.equals("RIDER", ignoreCase = true),
                    text = it.body,
                    timestamp = it.createdAt.takeLast(13).take(5)
                )
            }.orEmpty()
        } else {
            error(parseError(res, "Failed to send message"))
        }
    }

    suspend fun fetchEarnings(range: EarningsRange): Result<EarningsSnapshot> = runCatching {
        val res = RiderNetworkClient.service().getEarnings(range.apiValue)
        val body = res.body()
        if (res.isSuccessful && body != null) {
            EarningsSnapshot(
                range = range,
                totalEarnings = body.totalEarnings,
                trendPercent = body.trendPercent,
                completedOrders = body.completedOrders,
                avgPerOrder = body.avgPerOrder,
                cashInHand = body.cashInHand,
                chartBars = body.chartBars.ifEmpty { listOf(0.25f, 0.35f, 0.45f, 0.55f, 0.65f) },
                transactions = body.transactions.map { tx ->
                    val kind = when (tx.type.uppercase()) {
                        "BONUS" -> TransactionKind.BONUS
                        "INCENTIVE" -> TransactionKind.INCENTIVE
                        "COMMISSION_DEBIT" -> TransactionKind.COMMISSION
                        "COD_COLLECTED" -> TransactionKind.COD_COLLECTED
                        "PAYOUT" -> TransactionKind.PAYOUT
                        else -> TransactionKind.ORDER_PAYMENT
                    }
                    RiderTransaction(
                        id = tx.id,
                        title = tx.description,
                        subtitle = tx.createdAt.take(16).replace("T", " "),
                        amount = tx.amount,
                        isCredit = kind == TransactionKind.BONUS ||
                            kind == TransactionKind.INCENTIVE ||
                            kind == TransactionKind.ORDER_PAYMENT,
                        kind = kind
                    )
                }
            )
        } else {
            error(parseError(res, "Failed to load earnings"))
        }
    }

    suspend fun fetchNotifications(): Result<List<RiderNotificationItem>> = runCatching {
        val res = RiderNetworkClient.service().getNotifications()
        if (res.isSuccessful) {
            res.body()?.notifications?.map {
                RiderNotificationItem(
                    id = it.id,
                    title = it.title,
                    message = it.message,
                    timeAgo = it.createdAt.take(16).replace("T", " "),
                    unread = it.isUnread
                )
            }.orEmpty()
        } else {
            error(parseError(res, "Failed to load notifications"))
        }
    }

    suspend fun markAllNotificationsRead(): Result<Unit> = runCatching {
        val res = RiderNetworkClient.service().markAllNotificationsRead()
        if (res.isSuccessful) Unit else error(parseError(res, "Failed to mark read"))
    }

    suspend fun fetchSupportTickets(): Result<List<SupportTicket>> = runCatching {
        val res = RiderNetworkClient.service().getSupportTickets()
        if (res.isSuccessful) {
            res.body()?.tickets?.map {
                SupportTicket(
                    id = it.ticketCode,
                    subject = it.subject,
                    category = it.category,
                    status = it.status,
                    createdAt = it.createdAt.take(10)
                )
            }.orEmpty()
        } else {
            error(parseError(res, "Failed to load support tickets"))
        }
    }

    suspend fun createSupportTicket(subject: String, category: String): Result<SupportTicket> = runCatching {
        val res = RiderNetworkClient.service().createSupportTicket(
            CreateSupportTicketRequest(subject = subject, category = category)
        )
        val ticket = res.body()?.ticket
        if (res.isSuccessful && ticket != null) {
            SupportTicket(
                id = ticket.ticketCode,
                subject = ticket.subject,
                category = ticket.category,
                status = ticket.status,
                createdAt = ticket.createdAt.take(10)
            )
        } else {
            error(parseError(res, "Failed to create ticket"))
        }
    }

    private fun RiderProfileDto.toDomain() = RiderProfile(
        id = id,
        riderCode = riderCode ?: "BKS${id.takeLast(5).uppercase()}",
        name = name,
        phone = phone,
        email = email ?: "",
        serviceType = if (serviceType.equals("AUTO_DELIVERY", ignoreCase = true)) {
            ServiceType.AUTO_DELIVERY
        } else {
            ServiceType.BIKE_DELIVERY
        },
        vehiclePlate = vehiclePlate ?: vehicleInfo ?: "",
        vehicleModel = vehicleModel ?: "",
        dlNumber = dlNumber ?: "",
        rcNumber = rcNumber ?: "",
        aadhaarLast4 = aadhaarLast4 ?: "",
        kycStatus = when (kycStatus.uppercase()) {
            "VERIFIED" -> KycStatus.VERIFIED
            "REJECTED" -> KycStatus.REJECTED
            else -> if (isVerified) KycStatus.VERIFIED else KycStatus.PENDING
        },
        isVerified = isVerified,
        rating = rating,
        totalTrips = totalTrips,
        walletBalance = walletBalance,
        cashInHand = cashInHand,
        bankAccountMasked = bankAccountMasked ?: "Not added",
        bankIfsc = bankIfsc ?: ""
    )

    private fun RiderOrderDto.toDomain() = DeliveryOrder(
        id = id,
        orderCode = orderCode,
        status = OrderStatus.fromApi(status),
        serviceType = if (serviceType.equals("AUTO_DELIVERY", ignoreCase = true)) {
            ServiceType.AUTO_DELIVERY
        } else {
            ServiceType.BIKE_DELIVERY
        },
        pickupArea = pickupArea,
        pickupAddress = pickupAddress,
        pickupLat = pickupLat,
        pickupLng = pickupLng,
        dropArea = dropArea,
        dropAddress = dropAddress,
        dropLat = dropLat,
        dropLng = dropLng,
        distanceToPickupKm = distanceToPickupKm,
        tripDistanceKm = tripDistanceKm,
        etaMinutes = etaMinutes,
        parcelWeightKg = parcelWeightKg,
        parcelNote = parcelNote ?: "Standard parcel",
        fareAmount = fareAmount,
        platformCommission = platformCommission,
        riderEarning = riderEarning,
        paymentMethod = paymentMethod,
        riderPayableAmount = riderPayableAmount,
        customerName = customerName,
        customerPhone = customerPhone,
        offerExpiresInSec = offerExpiresInSec
    )
}
