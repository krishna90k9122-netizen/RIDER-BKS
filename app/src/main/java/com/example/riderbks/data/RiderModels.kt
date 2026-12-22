package com.example.riderbks.data

enum class OrderStatus(val apiValue: String, val label: String) {
    BOOKING_CONFIRMED("BOOKING_CONFIRMED", "New Offer"),
    RIDER_ASSIGNED("RIDER_ASSIGNED", "Arriving at Pickup"),
    RIDER_REACHED_PICKUP("RIDER_REACHED_PICKUP", "At Pickup Location"),
    PARCEL_PICKED_UP("PARCEL_PICKED_UP", "Parcel Picked Up"),
    IN_TRANSIT("IN_TRANSIT", "On the Way to Drop"),
    NEAR_DESTINATION("NEAR_DESTINATION", "Near Drop Location"),
    DELIVERED("DELIVERED", "Delivered");

    fun nextCtaLabel(): String = when (this) {
        BOOKING_CONFIRMED -> "Accept Order"
        RIDER_ASSIGNED -> "Reached Pickup"
        RIDER_REACHED_PICKUP -> "Confirm Parcel Picked Up"
        PARCEL_PICKED_UP -> "Start Transit to Drop"
        IN_TRANSIT -> "Near Drop Location"
        NEAR_DESTINATION -> "Verify PIN & Complete Delivery"
        DELIVERED -> "Completed"
    }

    fun nextStatus(): OrderStatus? = when (this) {
        RIDER_ASSIGNED -> RIDER_REACHED_PICKUP
        RIDER_REACHED_PICKUP -> PARCEL_PICKED_UP
        PARCEL_PICKED_UP -> IN_TRANSIT
        IN_TRANSIT -> NEAR_DESTINATION
        NEAR_DESTINATION -> DELIVERED
        else -> null
    }

    companion object {
        fun fromApi(value: String): OrderStatus =
            entries.firstOrNull { it.apiValue.equals(value, ignoreCase = true) }
                ?: BOOKING_CONFIRMED
    }
}

enum class KycStatus(val label: String) {
    NOT_SUBMITTED("Not Submitted"),
    PENDING("Verification Pending"),
    VERIFIED("Verified"),
    REJECTED("Rejected")
}

enum class ServiceType(val apiValue: String, val displayName: String) {
    BIKE_DELIVERY("BIKE_DELIVERY", "Bike Delivery"),
    AUTO_DELIVERY("AUTO_DELIVERY", "Auto Delivery")
}

enum class EarningsRange(val apiValue: String, val label: String) {
    TODAY("today", "Today"),
    WEEK("week", "This Week"),
    MONTH("month", "This Month")
}

enum class TransactionKind {
    BONUS,
    ORDER_PAYMENT,
    INCENTIVE,
    COMMISSION,
    COD_COLLECTED,
    PAYOUT
}

data class RiderProfile(
    val id: String = "",
    val riderCode: String = "",
    val name: String = "Rider",
    val phone: String = "",
    val email: String = "",
    val serviceType: ServiceType = ServiceType.BIKE_DELIVERY,
    val vehiclePlate: String = "",
    val vehicleModel: String = "",
    val dlNumber: String = "",
    val rcNumber: String = "",
    val aadhaarLast4: String = "",
    val kycStatus: KycStatus = KycStatus.PENDING,
    val isVerified: Boolean = false,
    val rating: Double = 0.0,
    val totalTrips: Int = 0,
    val walletBalance: Double = 0.0,
    val cashInHand: Double = 0.0,
    val bankAccountMasked: String = "Not added",
    val bankIfsc: String = ""
)

data class DeliveryOrder(
    val id: String,
    val orderCode: String,
    val status: OrderStatus,
    val serviceType: ServiceType = ServiceType.BIKE_DELIVERY,
    val pickupArea: String,
    val pickupAddress: String,
    val pickupLat: Double,
    val pickupLng: Double,
    val dropArea: String,
    val dropAddress: String,
    val dropLat: Double,
    val dropLng: Double,
    val distanceToPickupKm: Double,
    val tripDistanceKm: Double,
    val etaMinutes: Int,
    val parcelWeightKg: Double,
    val parcelNote: String,
    val fareAmount: Double,
    val platformCommission: Double,
    val riderEarning: Double,
    val paymentMethod: String, // CASH | ONLINE | WALLET
    val riderPayableAmount: Double, // Remaining COD cash to collect
    val customerName: String,
    val customerPhone: String,
    val offerExpiresInSec: Int = 30
)

data class ChatMessage(
    val id: String,
    val fromRider: Boolean,
    val text: String,
    val timestamp: String
)

data class RiderTransaction(
    val id: String,
    val title: String,
    val subtitle: String,
    val amount: Double,
    val isCredit: Boolean,
    val kind: TransactionKind
)

data class EarningsSnapshot(
    val range: EarningsRange = EarningsRange.TODAY,
    val totalEarnings: Double = 0.0,
    val trendPercent: Int = 0,
    val completedOrders: Int = 0,
    val avgPerOrder: Double = 0.0,
    val cashInHand: Double = 0.0,
    val chartBars: List<Float> = listOf(0.25f, 0.35f, 0.45f, 0.55f, 0.65f),
    val transactions: List<RiderTransaction> = emptyList()
)

data class RiderNotificationItem(
    val id: String,
    val title: String,
    val message: String,
    val timeAgo: String,
    val unread: Boolean = true
)

data class SupportTicket(
    val id: String,
    val subject: String,
    val category: String,
    val status: String,
    val createdAt: String
)

data class RiderUiState(
    val isLoading: Boolean = false,
    val isConnected: Boolean = true,
    val isLoggedIn: Boolean = false,
    val isOnline: Boolean = false,
    val darkModeEnabled: Boolean = true,
    val notificationsEnabled: Boolean = true,
    val languageLabel: String = "Hindi / English",
    val apiBaseUrl: String = "",
    val profile: RiderProfile = RiderProfile(),
    val deliveredToday: Int = 0,
    val inProgressCount: Int = 0,
    val availableOffers: List<DeliveryOrder> = emptyList(),
    val incomingOffer: DeliveryOrder? = null,
    val offerCountdownSec: Int = 30,
    val activeOrder: DeliveryOrder? = null,
    val completedOrdersList: List<DeliveryOrder> = emptyList(),
    val chatMessages: List<ChatMessage> = emptyList(),
    val selectedEarningsRange: EarningsRange = EarningsRange.TODAY,
    val earnings: EarningsSnapshot = EarningsSnapshot(),
    val notifications: List<RiderNotificationItem> = emptyList(),
    val supportTickets: List<SupportTicket> = emptyList(),
    val authEmail: String = "",
    val otpSent: Boolean = false,
    val pinError: String? = null,
    val statusBannerMessage: String? = null,
    val showPinSuccessModal: Boolean = false,
    val lastCompletedEarning: Double = 0.0,
    // Default Jamshedpur map center until live GPS fix arrives
    val riderLat: Double = 22.8046,
    val riderLng: Double = 86.2029
) {
    val unreadNotificationCount: Int get() = notifications.count { it.unread }
}
