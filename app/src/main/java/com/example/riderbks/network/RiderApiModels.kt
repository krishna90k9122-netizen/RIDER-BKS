package com.example.riderbks.network

import com.google.gson.annotations.SerializedName

// ---------- Auth & KYC ----------
data class SendOtpRequest(
    val phone: String,
    val email: String? = null
)

data class SendOtpResponse(
    val success: Boolean,
    val message: String,
    val expiresInSec: Int = 300
)

data class VerifyOtpRequest(
    val phone: String,
    val otp: String,
    val fcmToken: String? = null
)

data class VerifyOtpResponse(
    val success: Boolean,
    val riderToken: String,
    val rider: RiderProfileDto,
    val isNewRider: Boolean = false
)

data class KycSubmitRequest(
    val name: String,
    val serviceType: String, // "BIKE_DELIVERY" | "AUTO_DELIVERY"
    val vehiclePlate: String,
    val vehicleModel: String,
    val dlNumber: String,
    val rcNumber: String,
    val aadhaarLast4: String
)

data class KycSubmitResponse(
    val success: Boolean,
    val kycStatus: String,
    val message: String
)

// ---------- Profile ----------
data class RiderProfileDto(
    val id: String,
    val riderCode: String? = null,
    val name: String,
    val phone: String,
    val email: String? = null,
    val serviceType: String = "BIKE_DELIVERY",
    val vehicleInfo: String? = null,
    val vehiclePlate: String? = null,
    val vehicleModel: String? = null,
    val dlNumber: String? = null,
    val rcNumber: String? = null,
    val aadhaarLast4: String? = null,
    val kycStatus: String = "VERIFIED", // PENDING | VERIFIED | REJECTED
    val isVerified: Boolean = true,
    val isOnline: Boolean = false,
    val activeOrderId: String? = null,
    val rating: Double = 4.8,
    val totalTrips: Int = 0,
    val walletBalance: Double = 0.0,
    val cashInHand: Double = 0.0,
    val bankAccountMasked: String? = null,
    val bankIfsc: String? = null
)

// ---------- Availability / FCM / Location ----------
data class AvailabilityRequest(
    val isOnline: Boolean,
    val lat: Double? = null,
    val lng: Double? = null
)

data class AvailabilityResponse(
    val success: Boolean,
    val isOnline: Boolean,
    val message: String? = null
)

data class FcmTokenRequest(
    val fcmToken: String,
    val pushNotificationsEnabled: Boolean = true
)

data class LocationUpdateRequest(
    val lat: Double,
    val lng: Double,
    val heading: Float = 0f,
    val speedKmh: Float = 0f,
    val orderId: String? = null
)

// ---------- Orders (NO deliveryPin ever returned here!) ----------
data class RiderOrderDto(
    val id: String,
    val orderCode: String,
    val status: String,
    val serviceType: String = "BIKE_DELIVERY",
    val pickupArea: String,
    val pickupAddress: String,
    val pickupLat: Double,
    val pickupLng: Double,
    val dropArea: String,
    val dropAddress: String,
    val dropLat: Double,
    val dropLng: Double,
    val distanceToPickupKm: Double = 0.0,
    val tripDistanceKm: Double = 0.0,
    val etaMinutes: Int = 10,
    val parcelWeightKg: Double = 1.0,
    val parcelNote: String? = null,
    val fareAmount: Double = 0.0,
    val platformCommission: Double = 0.0,
    val riderEarning: Double = 0.0,
    val paymentMethod: String = "CASH", // CASH | ONLINE | WALLET
    val riderPayableAmount: Double = 0.0, // COD cash remaining to collect
    val customerName: String = "Customer",
    val customerPhone: String = "",
    val offerExpiresInSec: Int = 30,
    val createdAt: String? = null
)

data class OrderOffersResponse(
    val success: Boolean = true,
    val offers: List<RiderOrderDto> = emptyList()
)

data class ActiveOrderResponse(
    val success: Boolean = true,
    val order: RiderOrderDto? = null
)

data class AcceptOrderResponse(
    val success: Boolean,
    val order: RiderOrderDto? = null,
    val message: String? = null
)

data class RejectOrderRequest(
    val reason: String? = null
)

data class UpdateOrderStatusRequest(
    val status: String,
    val deliveryPin: String? = null // Required ONLY for DELIVERED transition
)

data class UpdateOrderStatusResponse(
    val success: Boolean,
    val order: RiderOrderDto? = null,
    val message: String? = null,
    val earningCredited: Double? = null
)

// ---------- Messages / Chat ----------
data class OrderMessageDto(
    val id: String,
    val senderRole: String, // "RIDER" | "USER" | "SYSTEM"
    val body: String,
    val createdAt: String
)

data class OrderMessagesResponse(
    val success: Boolean = true,
    val messages: List<OrderMessageDto> = emptyList()
)

data class SendMessageRequest(
    val body: String
)

// ---------- Earnings ----------
data class WalletTransactionDto(
    val id: String,
    val orderId: String? = null,
    val type: String, // TRIP_EARNING | COMMISSION_DEBIT | COD_COLLECTED | PAYOUT | BONUS | INCENTIVE
    val amount: Double,
    val balanceAfter: Double = 0.0,
    val description: String,
    val createdAt: String
)

data class EarningsSummaryResponse(
    val success: Boolean = true,
    val range: String = "today",
    val totalEarnings: Double = 0.0,
    val trendPercent: Int = 0,
    val completedOrders: Int = 0,
    val avgPerOrder: Double = 0.0,
    val cashInHand: Double = 0.0,
    val walletBalance: Double = 0.0,
    @SerializedName("chartBars")
    val chartBars: List<Float> = emptyList(),
    val transactions: List<WalletTransactionDto> = emptyList()
)

data class GenericSuccessResponse(
    val success: Boolean = true,
    val message: String? = null
)
