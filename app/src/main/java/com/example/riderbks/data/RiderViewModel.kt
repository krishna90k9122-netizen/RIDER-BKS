package com.example.riderbks.data

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.riderbks.location.RiderLocationForegroundService
import com.example.riderbks.network.RiderSessionPreferences
import com.example.riderbks.notifications.RiderNotificationManager
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class RiderViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = RiderSessionPreferences(application)
    private val repository = RiderRepository(prefs)

    private val _uiState = MutableStateFlow(
        RiderUiState(
            isDemoMode = prefs.demoMode,
            isLoggedIn = prefs.isLoggedIn,
            isOnline = prefs.isOnline,
            darkModeEnabled = prefs.darkModeEnabled,
            notificationsEnabled = prefs.notificationsEnabled,
            languageLabel = prefs.languageLabel,
            apiBaseUrl = prefs.apiBaseUrl,
            availableOffers = DemoDataFactory.sampleOffers(),
            activeOrder = DemoDataFactory.sampleActiveOrder(),
            completedOrdersList = DemoDataFactory.sampleCompletedOrders(),
            chatMessages = DemoDataFactory.sampleChat(),
            earnings = DemoDataFactory.earningsFor(EarningsRange.TODAY)
        )
    )
    val uiState: StateFlow<RiderUiState> = _uiState.asStateFlow()

    private var countdownJob: Job? = null
    private var autoOfferJob: Job? = null
    private var hasAutoOfferedThisOnlineCycle = false

    fun markOnboardingDone() {
        prefs.hasSeenOnboarding = true
    }

    fun hasSeenOnboarding(): Boolean = prefs.hasSeenOnboarding

    fun scheduleAutoIncomingOrder(delayMs: Long = 4500L) {
        if (hasAutoOfferedThisOnlineCycle) return
        val state = _uiState.value
        if (!state.isDemoMode || !state.isLoggedIn || !state.isOnline || state.incomingOffer != null) return
        autoOfferJob?.cancel()
        autoOfferJob = viewModelScope.launch {
            delay(delayMs)
            val current = _uiState.value
            if (current.isDemoMode && current.isLoggedIn && current.isOnline && current.incomingOffer == null) {
                hasAutoOfferedThisOnlineCycle = true
                val nextOffer = current.availableOffers.firstOrNull() ?: DemoDataFactory.sampleOffers().first()
                triggerIncomingOrder(nextOffer)
            }
        }
    }

    fun clearBanner() {
        _uiState.update { it.copy(statusBannerMessage = null) }
    }

    fun sendOtp(phone: String) {
        val cleaned = phone.trim()
        if (cleaned.length < 10) {
            _uiState.update { it.copy(statusBannerMessage = "Enter a valid 10-digit mobile number") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, authPhone = cleaned) }
            repository.sendOtp(cleaned)
                .onSuccess { msg ->
                    _uiState.update {
                        it.copy(isLoading = false, otpSent = true, statusBannerMessage = msg)
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(isLoading = false, statusBannerMessage = err.message ?: "OTP send failed")
                    }
                }
        }
    }

    fun verifyOtp(otp: String, onSuccess: (isNewRider: Boolean) -> Unit) {
        val phone = _uiState.value.authPhone.ifBlank { "+91 90975 43210" }
        if (otp.length < 4) {
            _uiState.update { it.copy(statusBannerMessage = "Enter the 4-digit OTP") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            repository.verifyOtp(phone, otp)
                .onSuccess { (profile, isNewRider) ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isLoggedIn = true,
                            profile = profile,
                            statusBannerMessage = "Welcome back, ${profile.name}!"
                        )
                    }
                    onSuccess(isNewRider)
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(isLoading = false, statusBannerMessage = err.message ?: "Invalid OTP")
                    }
                }
        }
    }

    fun enterDemoRiderSession() {
        prefs.isLoggedIn = true
        prefs.demoMode = true
        prefs.isOnline = true
        hasAutoOfferedThisOnlineCycle = false
        _uiState.update {
            it.copy(
                isLoggedIn = true,
                isDemoMode = true,
                isOnline = true,
                availableOffers = DemoDataFactory.sampleOffers(),
                activeOrder = it.activeOrder ?: DemoDataFactory.sampleActiveOrder()
            )
        }
        scheduleAutoIncomingOrder(delayMs = 4500L)
    }

    fun submitKyc(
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
        bankIfsc: String,
        onComplete: () -> Unit
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            repository.submitKyc(name, serviceType, vehiclePlate, vehicleModel, dlNumber, rcNumber, aadhaarLast4)
                .onSuccess { newStatus ->
                    val maskedBank = if (bankAccount.length >= 4) {
                        "BANK •••• ${bankAccount.takeLast(4)}"
                    } else {
                        _uiState.value.profile.bankAccountMasked
                    }
                    _uiState.update { state ->
                        state.copy(
                            isLoading = false,
                            isLoggedIn = true,
                            profile = state.profile.copy(
                                name = name.ifBlank { state.profile.name },
                                phone = if (phone.length >= 10) "+91 $phone" else state.profile.phone,
                                email = email.ifBlank { state.profile.email },
                                serviceType = serviceType,
                                vehiclePlate = vehiclePlate.ifBlank { state.profile.vehiclePlate },
                                vehicleModel = vehicleModel.ifBlank { state.profile.vehicleModel },
                                dlNumber = dlNumber.ifBlank { state.profile.dlNumber },
                                rcNumber = rcNumber.ifBlank { state.profile.rcNumber },
                                aadhaarLast4 = aadhaarLast4.ifBlank { state.profile.aadhaarLast4 },
                                bankAccountMasked = maskedBank,
                                bankIfsc = bankIfsc.ifBlank { state.profile.bankIfsc },
                                kycStatus = newStatus,
                                isVerified = newStatus == KycStatus.VERIFIED
                            ),
                            statusBannerMessage = "Registration submitted! Verification pending."
                        )
                    }
                    onComplete()
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(isLoading = false, statusBannerMessage = err.message ?: "KYC submit failed")
                    }
                }
        }
    }

    fun demoApproveKyc() {
        _uiState.update { state ->
            state.copy(
                profile = state.profile.copy(kycStatus = KycStatus.VERIFIED, isVerified = true),
                statusBannerMessage = "Rider KYC verified! You can now go Online."
            )
        }
    }

    fun toggleOnline(newValue: Boolean) {
        val state = _uiState.value
        if (newValue && !state.profile.isVerified) {
            _uiState.update {
                it.copy(statusBannerMessage = "Complete KYC verification before going Online.")
            }
            return
        }
        if (!newValue && state.activeOrder != null) {
            _uiState.update {
                it.copy(statusBannerMessage = "Finish your active delivery (${state.activeOrder.orderCode}) before going offline.")
            }
            return
        }

        viewModelScope.launch {
            repository.setOnlineStatus(newValue, state.riderLat, state.riderLng)
                .onSuccess { online ->
                    _uiState.update { it.copy(isOnline = online) }
                    val ctx = getApplication<Application>()
                    if (online) {
                        hasAutoOfferedThisOnlineCycle = false
                        RiderLocationForegroundService.start(
                            ctx,
                            orderId = state.activeOrder?.id,
                            orderCode = state.activeOrder?.orderCode
                        )
                        scheduleAutoIncomingOrder(delayMs = 4000L)
                    } else {
                        autoOfferJob?.cancel()
                        RiderLocationForegroundService.stop(ctx)
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(statusBannerMessage = err.message ?: "Could not change status")
                    }
                }
        }
    }

    fun triggerIncomingOrder(order: DeliveryOrder? = null) {
        val offer = order ?: _uiState.value.availableOffers.firstOrNull()
            ?: DemoDataFactory.sampleOffers().first()
        _uiState.update {
            it.copy(incomingOffer = offer, offerCountdownSec = 30)
        }
        RiderNotificationManager.showIncomingOrderAlert(
            context = getApplication(),
            orderCode = offer.orderCode,
            pickupArea = offer.pickupArea,
            dropArea = offer.dropArea,
            earningRupees = offer.riderEarning.toInt()
        )
        startOfferCountdown()
    }

    private fun startOfferCountdown() {
        countdownJob?.cancel()
        countdownJob = viewModelScope.launch {
            for (sec in 30 downTo 0) {
                _uiState.update { it.copy(offerCountdownSec = sec) }
                if (sec == 0) {
                    dismissIncomingOffer(expired = true)
                    break
                }
                delay(1000)
            }
        }
    }

    fun dismissIncomingOffer(expired: Boolean = false) {
        countdownJob?.cancel()
        val offer = _uiState.value.incomingOffer
        RiderNotificationManager.cancelIncomingOrderAlert(getApplication())
        _uiState.update { state ->
            state.copy(
                incomingOffer = null,
                offerCountdownSec = 30,
                statusBannerMessage = if (expired && offer != null) {
                    "Offer ${offer.orderCode} expired — forwarded to next rider."
                } else {
                    state.statusBannerMessage
                }
            )
        }
    }

    fun rejectOrder(order: DeliveryOrder) {
        countdownJob?.cancel()
        RiderNotificationManager.cancelIncomingOrderAlert(getApplication())
        viewModelScope.launch {
            repository.rejectOrder(order.orderCode)
            _uiState.update { state ->
                state.copy(
                    incomingOffer = null,
                    availableOffers = state.availableOffers.filterNot { it.orderCode == order.orderCode },
                    statusBannerMessage = "Rejected ${order.orderCode}. Offering to next nearest rider."
                )
            }
        }
    }

    fun acceptOrder(order: DeliveryOrder, onAccepted: () -> Unit) {
        countdownJob?.cancel()
        RiderNotificationManager.cancelIncomingOrderAlert(getApplication())
        viewModelScope.launch {
            repository.acceptOrder(order)
                .onSuccess { accepted ->
                    _uiState.update { state ->
                        state.copy(
                            incomingOffer = null,
                            activeOrder = accepted,
                            inProgressCount = 1,
                            availableOffers = state.availableOffers.filterNot { it.orderCode == accepted.orderCode },
                            statusBannerMessage = "Order ${accepted.orderCode} accepted!"
                        )
                    }
                    RiderLocationForegroundService.start(
                        getApplication(),
                        orderId = accepted.id,
                        orderCode = accepted.orderCode
                    )
                    onAccepted()
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            incomingOffer = null,
                            statusBannerMessage = err.message ?: "Unable to accept order"
                        )
                    }
                }
        }
    }

    fun advanceActiveOrder(deliveryPin: String? = null) {
        val current = _uiState.value.activeOrder ?: return
        val next = current.status.nextStatus() ?: return

        viewModelScope.launch {
            _uiState.update { it.copy(pinError = null) }
            repository.advanceStatus(current, next, deliveryPin)
                .onSuccess { updated ->
                    if (next == OrderStatus.DELIVERED) {
                        val earned = updated.riderEarning
                        val codAdded = if (updated.paymentMethod == "CASH") updated.riderPayableAmount else 0.0
                        _uiState.update { state ->
                            val newTx = RiderTransaction(
                                id = "tx-${System.currentTimeMillis()}",
                                title = "Order Payment • ${updated.orderCode}",
                                subtitle = "Just now",
                                amount = earned,
                                isCredit = true,
                                kind = TransactionKind.ORDER_PAYMENT
                            )
                            state.copy(
                                activeOrder = null,
                                inProgressCount = 0,
                                deliveredToday = state.deliveredToday + 1,
                                completedOrdersList = listOf(updated) + state.completedOrdersList,
                                profile = state.profile.copy(
                                    totalTrips = state.profile.totalTrips + 1,
                                    walletBalance = state.profile.walletBalance + earned,
                                    cashInHand = state.profile.cashInHand + codAdded
                                ),
                                earnings = state.earnings.copy(
                                    totalEarnings = state.earnings.totalEarnings + earned,
                                    completedOrders = state.earnings.completedOrders + 1,
                                    cashInHand = state.earnings.cashInHand + codAdded,
                                    transactions = listOf(newTx) + state.earnings.transactions
                                ),
                                showPinSuccessModal = true,
                                lastCompletedEarning = earned,
                                statusBannerMessage = "Delivery ${updated.orderCode} completed! +₹${earned.toInt()} credited."
                            )
                        }
                        if (_uiState.value.isOnline) {
                            RiderLocationForegroundService.start(getApplication())
                        }
                    } else {
                        _uiState.update { state ->
                            state.copy(
                                activeOrder = updated,
                                statusBannerMessage = "Status updated: ${updated.status.label}"
                            )
                        }
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            pinError = err.message ?: "PIN verification failed",
                            statusBannerMessage = err.message
                        )
                    }
                }
        }
    }

    fun dismissPinSuccessModal() {
        _uiState.update { it.copy(showPinSuccessModal = false) }
    }

    fun sendChatMessage(text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        val orderCode = _uiState.value.activeOrder?.orderCode ?: "BKS-8839"
        val time = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
        val localMsg = ChatMessage(
            id = "local-${System.currentTimeMillis()}",
            fromRider = true,
            text = trimmed,
            timestamp = time
        )
        _uiState.update { it.copy(chatMessages = it.chatMessages + localMsg) }

        viewModelScope.launch {
            repository.sendMessage(orderCode, trimmed)
                .onSuccess { serverList ->
                    if (serverList.isNotEmpty()) {
                        _uiState.update { it.copy(chatMessages = serverList) }
                    }
                }
        }
    }

    fun selectEarningsRange(range: EarningsRange) {
        _uiState.update { it.copy(selectedEarningsRange = range) }
        viewModelScope.launch {
            repository.fetchEarnings(range)
                .onSuccess { snapshot ->
                    _uiState.update { it.copy(earnings = snapshot) }
                }
        }
    }

    fun toggleDarkMode(enabled: Boolean) {
        prefs.darkModeEnabled = enabled
        _uiState.update { it.copy(darkModeEnabled = enabled) }
    }

    fun toggleNotifications(enabled: Boolean) {
        prefs.notificationsEnabled = enabled
        _uiState.update { it.copy(notificationsEnabled = enabled) }
    }

    fun cycleLanguage() {
        val next = when (_uiState.value.languageLabel) {
            "Hindi / English" -> "English"
            "English" -> "हिन्दी"
            else -> "Hindi / English"
        }
        prefs.languageLabel = next
        _uiState.update { it.copy(languageLabel = next) }
    }

    fun updateDemoMode(enabled: Boolean, baseUrl: String) {
        prefs.demoMode = enabled
        repository.updateBaseUrl(baseUrl.trim())
        _uiState.update {
            it.copy(
                isDemoMode = enabled,
                apiBaseUrl = baseUrl.trim(),
                statusBannerMessage = if (enabled) "Demo Mode enabled" else "Connected to $baseUrl"
            )
        }
    }

    fun markAllNotificationsRead() {
        _uiState.update { state ->
            state.copy(notifications = state.notifications.map { it.copy(unread = false) })
        }
    }

    fun raiseSupportTicket(subject: String, category: String) {
        if (subject.isBlank()) return
        val newTicket = SupportTicket(
            id = "TKT-${(1043..1999).random()}",
            subject = subject.trim(),
            category = category,
            status = "Open • Reply in 24h",
            createdAt = "Just now"
        )
        _uiState.update { state ->
            state.copy(
                supportTickets = listOf(newTicket) + state.supportTickets,
                statusBannerMessage = "Ticket ${newTicket.id} raised successfully!"
            )
        }
    }

    fun logout() {
        countdownJob?.cancel()
        autoOfferJob?.cancel()
        hasAutoOfferedThisOnlineCycle = false
        RiderNotificationManager.stopIncomingOrderAlertSoundAndVibration()
        RiderLocationForegroundService.stop(getApplication())
        prefs.clearSession()
        _uiState.update {
            it.copy(
                isLoggedIn = false,
                isOnline = false,
                incomingOffer = null,
                otpSent = false,
                authPhone = ""
            )
        }
    }

    override fun onCleared() {
        countdownJob?.cancel()
        autoOfferJob?.cancel()
        RiderNotificationManager.stopIncomingOrderAlertSoundAndVibration()
        super.onCleared()
    }
}
