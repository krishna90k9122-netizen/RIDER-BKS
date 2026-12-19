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
    val id: String = "rider-1",
    val riderCode: String = "BKS12345",
    val name: String = "Krishna Gupta",
    val phone: String = "+91 90975 43210",
    val email: String = "krishna.bksrider@gmail.com",
    val serviceType: ServiceType = ServiceType.BIKE_DELIVERY,
    val vehiclePlate: String = "JH05 DQ 4821",
    val vehicleModel: String = "Hero Splendor Plus",
    val dlNumber: String = "JH05 2022 0014821",
    val rcNumber: String = "JH05RC998812",
    val aadhaarLast4: String = "4821",
    val kycStatus: KycStatus = KycStatus.VERIFIED,
    val isVerified: Boolean = true,
    val rating: Double = 4.8,
    val totalTrips: Int = 342,
    val walletBalance: Double = 3420.0,
    val cashInHand: Double = 240.0,
    val bankAccountMasked: String = "HDFC •••• 4592",
    val bankIfsc: String = "HDFC0001824"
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
    val paymentMethod: String, // CASH | ONLINE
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
    val range: EarningsRange,
    val totalEarnings: Double,
    val trendPercent: Int,
    val completedOrders: Int,
    val avgPerOrder: Double,
    val cashInHand: Double,
    val chartBars: List<Float>,
    val transactions: List<RiderTransaction>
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
    val isDemoMode: Boolean = true,
    val isLoggedIn: Boolean = false,
    val isOnline: Boolean = true,
    val darkModeEnabled: Boolean = true,
    val notificationsEnabled: Boolean = true,
    val languageLabel: String = "Hindi / English",
    val apiBaseUrl: String = "",
    val profile: RiderProfile = RiderProfile(),
    val deliveredToday: Int = 12,
    val inProgressCount: Int = 1,
    val availableOffers: List<DeliveryOrder> = emptyList(),
    val incomingOffer: DeliveryOrder? = null,
    val offerCountdownSec: Int = 30,
    val activeOrder: DeliveryOrder? = null,
    val completedOrdersList: List<DeliveryOrder> = emptyList(),
    val chatMessages: List<ChatMessage> = emptyList(),
    val selectedEarningsRange: EarningsRange = EarningsRange.TODAY,
    val earnings: EarningsSnapshot = DemoDataFactory.earningsFor(EarningsRange.TODAY),
    val notifications: List<RiderNotificationItem> = DemoDataFactory.sampleNotifications(),
    val supportTickets: List<SupportTicket> = DemoDataFactory.sampleTickets(),
    val authPhone: String = "",
    val otpSent: Boolean = false,
    val pinError: String? = null,
    val statusBannerMessage: String? = null,
    val showPinSuccessModal: Boolean = false,
    val lastCompletedEarning: Double = 0.0,
    // Demo rider position near Jamshedpur
    val riderLat: Double = 22.8046,
    val riderLng: Double = 86.2029
) {
    val unreadNotificationCount: Int get() = notifications.count { it.unread }
}

object DemoDataFactory {
    // Demo PIN used ONLY for local offline simulation (never returned by backend GET endpoints!)
    const val DEMO_DELIVERY_PIN = "4829"

    fun sampleOffers(): List<DeliveryOrder> = listOf(
        DeliveryOrder(
            id = "ord-offer-1",
            orderCode = "BKS-8842",
            status = OrderStatus.BOOKING_CONFIRMED,
            serviceType = ServiceType.BIKE_DELIVERY,
            pickupArea = "Sector 12, Jamshedpur",
            pickupAddress = "Plot 14, Sector 12 Market, Jamshedpur",
            pickupLat = 22.7962,
            pickupLng = 86.1886,
            dropArea = "Main Road, Jamshedpur",
            dropAddress = "Shop 22, Main Road, Bistupur, Jamshedpur",
            dropLat = 22.8015,
            dropLng = 86.2094,
            distanceToPickupKm = 3.2,
            tripDistanceKm = 6.8,
            etaMinutes = 14,
            parcelWeightKg = 2.5,
            parcelNote = "Box parcel • Handle with care",
            fareAmount = 112.0,
            platformCommission = 17.0,
            riderEarning = 95.0,
            paymentMethod = "CASH",
            riderPayableAmount = 112.0,
            customerName = "Rohan Verma",
            customerPhone = "+91 98351 22410",
            offerExpiresInSec = 30
        ),
        DeliveryOrder(
            id = "ord-offer-2",
            orderCode = "BKS-8845",
            status = OrderStatus.BOOKING_CONFIRMED,
            serviceType = ServiceType.BIKE_DELIVERY,
            pickupArea = "Sonari, Jamshedpur",
            pickupAddress = "Kagalnagar Main Rd, Sonari",
            pickupLat = 22.8211,
            pickupLng = 86.1782,
            dropArea = "Sakchi Golchakkar",
            dropAddress = "Aambagan Chowk, Sakchi",
            dropLat = 22.8049,
            dropLng = 86.2041,
            distanceToPickupKm = 2.8,
            tripDistanceKm = 5.4,
            etaMinutes = 12,
            parcelWeightKg = 1.2,
            parcelNote = "Documents envelope",
            fareAmount = 88.0,
            platformCommission = 13.0,
            riderEarning = 75.0,
            paymentMethod = "ONLINE",
            riderPayableAmount = 0.0,
            customerName = "Ananya Singh",
            customerPhone = "+91 94311 77605",
            offerExpiresInSec = 30
        ),
        DeliveryOrder(
            id = "ord-offer-3",
            orderCode = "BKS-8851",
            status = OrderStatus.BOOKING_CONFIRMED,
            serviceType = ServiceType.BIKE_DELIVERY,
            pickupArea = "Kadma Market",
            pickupAddress = "Shastri Nagar Block 3, Kadma",
            pickupLat = 22.7903,
            pickupLng = 86.1704,
            dropArea = "Telco Colony",
            dropAddress = "Plaza Market, Telco",
            dropLat = 22.7712,
            dropLng = 86.2412,
            distanceToPickupKm = 4.1,
            tripDistanceKm = 9.2,
            etaMinutes = 22,
            parcelWeightKg = 4.0,
            parcelNote = "Electronics accessory kit",
            fareAmount = 140.0,
            platformCommission = 21.0,
            riderEarning = 119.0,
            paymentMethod = "CASH",
            riderPayableAmount = 84.0,
            customerName = "Vikash Kumar",
            customerPhone = "+91 99345 10291",
            offerExpiresInSec = 30
        )
    )

    fun sampleActiveOrder(): DeliveryOrder = DeliveryOrder(
        id = "ord-active-1",
        orderCode = "BKS-8839",
        status = OrderStatus.RIDER_ASSIGNED,
        serviceType = ServiceType.BIKE_DELIVERY,
        pickupArea = "Sonari, Jamshedpur",
        pickupAddress = "Road No. 4, Sonari West, Jamshedpur",
        pickupLat = 22.8152,
        pickupLng = 86.1838,
        dropArea = "Bistupur, Jamshedpur",
        dropAddress = "Diagonal Road, Bistupur, Jamshedpur",
        dropLat = 22.7988,
        dropLng = 86.2121,
        distanceToPickupKm = 2.1,
        tripDistanceKm = 6.0,
        etaMinutes = 5,
        parcelWeightKg = 2.0,
        parcelNote = "Food tiffin box • Keep upright",
        fareAmount = 96.0,
        platformCommission = 14.0,
        riderEarning = 82.0,
        paymentMethod = "CASH",
        riderPayableAmount = 84.0,
        customerName = "Amit Sharma",
        customerPhone = "+91 98350 11223"
    )

    fun sampleCompletedOrders(): List<DeliveryOrder> = listOf(
        DeliveryOrder(
            id = "ord-done-1",
            orderCode = "BKS-8831",
            status = OrderStatus.DELIVERED,
            pickupArea = "Mango Dimna Rd",
            pickupAddress = "Dimna Chowk, Mango",
            pickupLat = 22.8380,
            pickupLng = 86.2240,
            dropArea = "Sakchi Market",
            dropAddress = "Basant Talkies Lane, Sakchi",
            dropLat = 22.8046,
            dropLng = 86.2029,
            distanceToPickupKm = 1.4,
            tripDistanceKm = 5.1,
            etaMinutes = 13,
            parcelWeightKg = 1.5,
            parcelNote = "Medical supplies",
            fareAmount = 140.0,
            platformCommission = 20.0,
            riderEarning = 120.0,
            paymentMethod = "ONLINE",
            riderPayableAmount = 0.0,
            customerName = "Priya Tiwari",
            customerPhone = "+91 94310 55442"
        ),
        DeliveryOrder(
            id = "ord-done-2",
            orderCode = "BKS-8824",
            status = OrderStatus.DELIVERED,
            pickupArea = "Golmuri",
            pickupAddress = "Golmuri Main Rd",
            pickupLat = 22.7995,
            pickupLng = 86.2291,
            dropArea = "Bistupur",
            dropAddress = "G Town Club Rd, Bistupur",
            dropLat = 22.7970,
            dropLng = 86.1972,
            distanceToPickupKm = 1.9,
            tripDistanceKm = 4.6,
            etaMinutes = 11,
            parcelWeightKg = 0.8,
            parcelNote = "Keys & documents",
            fareAmount = 80.0,
            platformCommission = 12.0,
            riderEarning = 68.0,
            paymentMethod = "CASH",
            riderPayableAmount = 80.0,
            customerName = "Deepak Mandal",
            customerPhone = "+91 79034 88122"
        )
    )

    fun sampleChat(): List<ChatMessage> = listOf(
        ChatMessage(
            id = "m1",
            fromRider = false,
            text = "Hi bhaiya, please call once you reach near Road No. 4 gate.",
            timestamp = "12:48 PM"
        ),
        ChatMessage(
            id = "m2",
            fromRider = true,
            text = "Sure sir, I am on my way. Reaching in 5 minutes.",
            timestamp = "12:49 PM"
        )
    )

    fun earningsFor(range: EarningsRange): EarningsSnapshot = when (range) {
        EarningsRange.TODAY -> EarningsSnapshot(
            range = range,
            totalEarnings = 842.0,
            trendPercent = 12,
            completedOrders = 12,
            avgPerOrder = 70.0,
            cashInHand = 240.0,
            chartBars = listOf(0.32f, 0.45f, 0.58f, 0.72f, 0.92f),
            transactions = listOf(
                RiderTransaction(
                    id = "t1",
                    title = "Delivery Bonus",
                    subtitle = "Today, 9:15 PM",
                    amount = 20.0,
                    isCredit = true,
                    kind = TransactionKind.BONUS
                ),
                RiderTransaction(
                    id = "t2",
                    title = "Order Payment",
                    subtitle = "Today, 8:42 PM",
                    amount = 120.0,
                    isCredit = true,
                    kind = TransactionKind.ORDER_PAYMENT
                ),
                RiderTransaction(
                    id = "t3",
                    title = "Incentive",
                    subtitle = "Today, 7:30 PM",
                    amount = 50.0,
                    isCredit = true,
                    kind = TransactionKind.INCENTIVE
                ),
                RiderTransaction(
                    id = "t4",
                    title = "COD Collected • BKS-8824",
                    subtitle = "Today, 6:10 PM",
                    amount = 80.0,
                    isCredit = false,
                    kind = TransactionKind.COD_COLLECTED
                )
            )
        )
        EarningsRange.WEEK -> EarningsSnapshot(
            range = range,
            totalEarnings = 5480.0,
            trendPercent = 18,
            completedOrders = 74,
            avgPerOrder = 74.0,
            cashInHand = 240.0,
            chartBars = listOf(0.55f, 0.68f, 0.62f, 0.85f, 0.95f),
            transactions = listOf(
                RiderTransaction(
                    id = "w1",
                    title = "Weekly Target Bonus",
                    subtitle = "Sat, 11:00 PM",
                    amount = 350.0,
                    isCredit = true,
                    kind = TransactionKind.BONUS
                ),
                RiderTransaction(
                    id = "w2",
                    title = "Peak Hour Incentive",
                    subtitle = "Fri, 9:40 PM",
                    amount = 180.0,
                    isCredit = true,
                    kind = TransactionKind.INCENTIVE
                ),
                RiderTransaction(
                    id = "w3",
                    title = "Bank Payout Settled",
                    subtitle = "Thu, 1:15 PM",
                    amount = 2800.0,
                    isCredit = false,
                    kind = TransactionKind.PAYOUT
                )
            )
        )
        EarningsRange.MONTH -> EarningsSnapshot(
            range = range,
            totalEarnings = 22450.0,
            trendPercent = 24,
            completedOrders = 312,
            avgPerOrder = 72.0,
            cashInHand = 240.0,
            chartBars = listOf(0.48f, 0.66f, 0.78f, 0.86f, 1.0f),
            transactions = listOf(
                RiderTransaction(
                    id = "m1",
                    title = "Monthly Super Rider Bonus",
                    subtitle = "15 Dec",
                    amount = 1200.0,
                    isCredit = true,
                    kind = TransactionKind.BONUS
                ),
                RiderTransaction(
                    id = "m2",
                    title = "Bank Payout Settled",
                    subtitle = "10 Dec",
                    amount = 8500.0,
                    isCredit = false,
                    kind = TransactionKind.PAYOUT
                ),
                RiderTransaction(
                    id = "m3",
                    title = "Platform Commission Summary",
                    subtitle = "01–19 Dec",
                    amount = 3240.0,
                    isCredit = false,
                    kind = TransactionKind.COMMISSION
                )
            )
        )
    }

    fun sampleNotifications(): List<RiderNotificationItem> = listOf(
        RiderNotificationItem(
            id = "n1",
            title = "New Bike Delivery Nearby!",
            message = "Sector 12 → Main Road • Earn ₹95 (6.8 km)",
            timeAgo = "Just now",
            unread = true
        ),
        RiderNotificationItem(
            id = "n2",
            title = "Peak Hour Incentive Live",
            message = "Complete 5 more deliveries before 10 PM to earn ₹150 extra.",
            timeAgo = "18 min ago",
            unread = true
        ),
        RiderNotificationItem(
            id = "n3",
            title = "KYC Verified",
            message = "Your DL & RC for JH05 DQ 4821 are verified.",
            timeAgo = "Yesterday",
            unread = false
        )
    )

    fun sampleTickets(): List<SupportTicket> = listOf(
        SupportTicket(
            id = "TKT-1042",
            subject = "COD settlement confirmation",
            category = "Payments",
            status = "Resolved",
            createdAt = "17 Dec"
        )
    )
}
