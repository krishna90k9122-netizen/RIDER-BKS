package com.example.riderbks.data

import com.example.riderbks.network.AvailabilityRequest
import com.example.riderbks.network.KycSubmitRequest
import com.example.riderbks.network.RiderNetworkClient
import com.example.riderbks.network.RiderOrderDto
import com.example.riderbks.network.RiderProfileDto
import com.example.riderbks.network.RiderSessionPreferences
import com.example.riderbks.network.SendMessageRequest
import com.example.riderbks.network.SendOtpRequest
import com.example.riderbks.network.UpdateOrderStatusRequest
import com.example.riderbks.network.VerifyOtpRequest

/**
 * Clean repository bridging /api/rider/ Retrofit endpoints and Demo Mode simulation.
 * When the backend is unreachable or Demo Mode is enabled, the rider can still experience
 * every screen and flow smoothly without crashes or dead ends.
 */
class RiderRepository(private val prefs: RiderSessionPreferences) {

    init {
        RiderNetworkClient.configure(prefs.apiBaseUrl) { prefs.riderToken }
    }

    fun updateBaseUrl(newUrl: String) {
        prefs.apiBaseUrl = newUrl
        RiderNetworkClient.configure(newUrl) { prefs.riderToken }
    }

    suspend fun sendOtp(phone: String): Result<String> {
        if (prefs.demoMode) {
            return Result.success("Demo OTP ready: enter any 4 digits (e.g. 1234)")
        }
        return runCatching {
            val res = RiderNetworkClient.service().sendOtp(SendOtpRequest(phone = phone))
            if (res.isSuccessful && res.body()?.success == true) {
                res.body()?.message ?: "OTP sent to $phone"
            } else {
                error(res.errorBody()?.string()?.take(120) ?: "Failed to send OTP")
            }
        }
    }

    suspend fun verifyOtp(phone: String, otp: String): Result<Pair<RiderProfile, Boolean>> {
        if (prefs.demoMode) {
            prefs.riderToken = "demo-rider-jwt"
            prefs.isLoggedIn = true
            return Result.success(RiderProfile(phone = phone) to false)
        }
        return runCatching {
            val res = RiderNetworkClient.service().verifyOtp(VerifyOtpRequest(phone = phone, otp = otp))
            val body = res.body()
            if (res.isSuccessful && body != null && body.success) {
                prefs.riderToken = body.riderToken
                prefs.isLoggedIn = true
                body.rider.toDomain() to body.isNewRider
            } else {
                error(res.errorBody()?.string()?.take(120) ?: "Invalid OTP")
            }
        }
    }

    suspend fun submitKyc(
        name: String,
        serviceType: ServiceType,
        vehiclePlate: String,
        vehicleModel: String,
        dlNumber: String,
        rcNumber: String,
        aadhaarLast4: String
    ): Result<KycStatus> {
        if (prefs.demoMode) {
            return Result.success(KycStatus.PENDING)
        }
        return runCatching {
            val res = RiderNetworkClient.service().submitKyc(
                KycSubmitRequest(
                    name = name,
                    serviceType = serviceType.apiValue,
                    vehiclePlate = vehiclePlate,
                    vehicleModel = vehicleModel,
                    dlNumber = dlNumber,
                    rcNumber = rcNumber,
                    aadhaarLast4 = aadhaarLast4
                )
            )
            if (res.isSuccessful && res.body()?.success == true) {
                val status = res.body()?.kycStatus?.uppercase()
                if (status == "VERIFIED") KycStatus.VERIFIED else KycStatus.PENDING
            } else {
                error("Could not submit KYC")
            }
        }
    }

    suspend fun setOnlineStatus(isOnline: Boolean, lat: Double, lng: Double): Result<Boolean> {
        if (prefs.demoMode) {
            prefs.isOnline = isOnline
            return Result.success(isOnline)
        }
        return runCatching {
            val res = RiderNetworkClient.service()
                .updateAvailability(AvailabilityRequest(isOnline = isOnline, lat = lat, lng = lng))
            if (res.isSuccessful && res.body()?.success == true) {
                prefs.isOnline = res.body()!!.isOnline
                res.body()!!.isOnline
            } else {
                error(res.body()?.message ?: "Unable to update duty status")
            }
        }
    }

    suspend fun fetchOffers(): Result<List<DeliveryOrder>> {
        if (prefs.demoMode) {
            return Result.success(DemoDataFactory.sampleOffers())
        }
        return runCatching {
            val res = RiderNetworkClient.service().getOrderOffers()
            if (res.isSuccessful) {
                res.body()?.offers?.map { it.toDomain() }.orEmpty()
            } else {
                error("Failed to load offers")
            }
        }
    }

    suspend fun acceptOrder(order: DeliveryOrder): Result<DeliveryOrder> {
        if (prefs.demoMode) {
            prefs.activeOrderCode = order.orderCode
            return Result.success(order.copy(status = OrderStatus.RIDER_ASSIGNED))
        }
        return runCatching {
            val res = RiderNetworkClient.service().acceptOrder(order.orderCode)
            if (res.code() == 409) {
                error("Already accepted by another rider")
            }
            val accepted = res.body()?.order
            if (res.isSuccessful && accepted != null) {
                prefs.activeOrderCode = accepted.orderCode
                accepted.toDomain()
            } else {
                error(res.body()?.message ?: "Failed to accept order")
            }
        }
    }

    suspend fun rejectOrder(orderCode: String): Result<Unit> {
        if (prefs.demoMode) {
            return Result.success(Unit)
        }
        return runCatching {
            val res = RiderNetworkClient.service().rejectOrder(orderCode)
            if (res.isSuccessful) Unit else error("Could not reject order")
        }
    }

    suspend fun advanceStatus(
        order: DeliveryOrder,
        nextStatus: OrderStatus,
        deliveryPin: String? = null
    ): Result<DeliveryOrder> {
        if (prefs.demoMode) {
            if (nextStatus == OrderStatus.DELIVERED && deliveryPin != DemoDataFactory.DEMO_DELIVERY_PIN) {
                return Result.failure(IllegalArgumentException("Invalid 4-digit PIN (Demo PIN: ${DemoDataFactory.DEMO_DELIVERY_PIN})"))
            }
            if (nextStatus == OrderStatus.DELIVERED) {
                prefs.activeOrderCode = null
            }
            return Result.success(order.copy(status = nextStatus))
        }
        return runCatching {
            val res = RiderNetworkClient.service().updateOrderStatus(
                orderCode = order.orderCode,
                body = UpdateOrderStatusRequest(
                    status = nextStatus.apiValue,
                    deliveryPin = deliveryPin
                )
            )
            val updated = res.body()?.order
            if (res.isSuccessful && updated != null) {
                if (nextStatus == OrderStatus.DELIVERED) prefs.activeOrderCode = null
                updated.toDomain()
            } else {
                error(res.body()?.message ?: "Failed to update status")
            }
        }
    }

    suspend fun sendMessage(orderCode: String, text: String): Result<List<ChatMessage>> {
        if (prefs.demoMode) {
            return Result.success(emptyList())
        }
        return runCatching {
            val res = RiderNetworkClient.service()
                .sendOrderMessage(orderCode, SendMessageRequest(body = text))
            if (res.isSuccessful) {
                res.body()?.messages?.map {
                    ChatMessage(
                        id = it.id,
                        fromRider = it.senderRole.equals("RIDER", ignoreCase = true),
                        text = it.body,
                        timestamp = it.createdAt.takeLast(8).take(5)
                    )
                }.orEmpty()
            } else {
                error("Failed to send message")
            }
        }
    }

    suspend fun fetchEarnings(range: EarningsRange): Result<EarningsSnapshot> {
        if (prefs.demoMode) {
            return Result.success(DemoDataFactory.earningsFor(range))
        }
        return runCatching {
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
                    chartBars = body.chartBars.ifEmpty { listOf(0.3f, 0.5f, 0.65f, 0.8f, 0.9f) },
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
                            subtitle = tx.createdAt,
                            amount = tx.amount,
                            isCredit = kind == TransactionKind.BONUS ||
                                kind == TransactionKind.INCENTIVE ||
                                kind == TransactionKind.ORDER_PAYMENT,
                            kind = kind
                        )
                    }
                )
            } else {
                error("Failed to load earnings")
            }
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
        vehiclePlate = vehiclePlate ?: vehicleInfo ?: "JH05 DQ 4821",
        vehicleModel = vehicleModel ?: "Bike",
        dlNumber = dlNumber ?: "",
        rcNumber = rcNumber ?: "",
        aadhaarLast4 = aadhaarLast4 ?: "",
        kycStatus = when (kycStatus.uppercase()) {
            "VERIFIED" -> KycStatus.VERIFIED
            "REJECTED" -> KycStatus.REJECTED
            "PENDING" -> KycStatus.PENDING
            else -> if (isVerified) KycStatus.VERIFIED else KycStatus.PENDING
        },
        isVerified = isVerified,
        rating = rating,
        totalTrips = totalTrips,
        walletBalance = walletBalance,
        cashInHand = cashInHand,
        bankAccountMasked = bankAccountMasked ?: "Add Bank Account",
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
