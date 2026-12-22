package com.example.riderbks.data

import android.app.Application
import android.util.Patterns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.riderbks.location.RiderLocationBus
import com.example.riderbks.location.RiderLocationForegroundService
import com.example.riderbks.network.NetworkMonitor
import com.example.riderbks.network.RiderSessionPreferences
import com.example.riderbks.notifications.RiderNotificationManager
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class RiderViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = RiderSessionPreferences(application)
    private val repository = RiderRepository(prefs)

    private val hasValidSession = prefs.isLoggedIn && !prefs.riderToken.isNullOrBlank()

    private val _uiState = MutableStateFlow(
        RiderUiState(
            isLoggedIn = hasValidSession,
            isOnline = if (hasValidSession) prefs.isOnline else false,
            darkModeEnabled = prefs.darkModeEnabled,
            notificationsEnabled = prefs.notificationsEnabled,
            languageLabel = prefs.languageLabel,
            apiBaseUrl = prefs.apiBaseUrl
        )
    )
    val uiState: StateFlow<RiderUiState> = _uiState.asStateFlow()

    private var countdownJob: Job? = null
    private var livePollingJob: Job? = null
    private val alertedOfferCodes = mutableSetOf<String>()

    init {
        viewModelScope.launch {
            var wasDisconnected = false
            NetworkMonitor.observeConnectivity(application).collect { online ->
                _uiState.update { it.copy(isConnected = online) }
                if (!online) {
                    wasDisconnected = true
                } else if (wasDisconnected) {
                    wasDisconnected = false
                    if (_uiState.value.isLoggedIn) {
                        refreshAllData()
                    }
                }
            }
        }
        viewModelScope.launch {
            RiderLocationBus.latestLocation.collect { gps ->
                if (gps != null) {
                    _uiState.update { it.copy(riderLat = gps.lat, riderLng = gps.lng) }
                }
            }
        }
        if (hasValidSession) {
            refreshAllData()
            startLivePolling()
        }
    }

    fun markOnboardingDone() {
        prefs.hasSeenOnboarding = true
    }

    fun clearBanner() {
        _uiState.update { it.copy(statusBannerMessage = null) }
    }

    fun refreshAllData() {
        if (prefs.riderToken.isNullOrBlank()) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            repository.fetchProfile()
                .onSuccess { res ->
                    _uiState.update { state ->
                        state.copy(
                            isLoading = false,
                            profile = res.rider,
                            isOnline = res.isOnline,
                            deliveredToday = res.deliveredToday,
                            inProgressCount = res.inProgressCount
                        )
                    }
                    if (res.isOnline) {
                        RiderLocationForegroundService.start(
                            getApplication(),
                            orderId = _uiState.value.activeOrder?.id,
                            orderCode = _uiState.value.activeOrder?.orderCode
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            statusBannerMessage = err.message ?: "Unable to connect to server"
                        )
                    }
                }
            refreshActiveOrder()
            refreshCompletedOrders()
            refreshOffers(autoAlertNew = false)
            selectEarningsRange(_uiState.value.selectedEarningsRange)
            refreshNotifications()
            refreshSupportTickets()
        }
    }

    fun refreshCompletedOrders() {
        viewModelScope.launch {
            repository.fetchCompletedOrders()
                .onSuccess { list ->
                    _uiState.update { it.copy(completedOrdersList = list) }
                }
        }
    }

    fun uploadKycDocument(
        docType: String,
        imageBase64: String,
        mimeType: String = "image/jpeg",
        onResult: (Boolean) -> Unit
    ) {
        viewModelScope.launch {
            repository.uploadKycDocument(docType, imageBase64, mimeType)
                .onSuccess { msg ->
                    _uiState.update { it.copy(statusBannerMessage = msg) }
                    onResult(true)
                }
                .onFailure { err ->
                    _uiState.update { it.copy(statusBannerMessage = err.message ?: "Upload failed") }
                    onResult(false)
                }
        }
    }

    fun requestPayout(amount: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            repository.requestPayout(amount)
                .onSuccess { res ->
                    _uiState.update { state ->
                        state.copy(
                            isLoading = false,
                            profile = state.profile.copy(
                                walletBalance = res.walletBalance,
                                cashInHand = res.cashInHand
                            ),
                            statusBannerMessage = res.message ?: "Payout requested!"
                        )
                    }
                    selectEarningsRange(_uiState.value.selectedEarningsRange)
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(isLoading = false, statusBannerMessage = err.message ?: "Payout failed")
                    }
                }
        }
    }

    fun settleCod(amount: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            repository.settleCod(amount)
                .onSuccess { res ->
                    _uiState.update { state ->
                        state.copy(
                            isLoading = false,
                            profile = state.profile.copy(
                                walletBalance = res.walletBalance,
                                cashInHand = res.cashInHand
                            ),
                            statusBannerMessage = res.message ?: "COD settled!"
                        )
                    }
                    selectEarningsRange(_uiState.value.selectedEarningsRange)
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(isLoading = false, statusBannerMessage = err.message ?: "COD settlement failed")
                    }
                }
        }
    }

    fun refreshProfileAndCheckVerification(onVerified: () -> Unit = {}) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            repository.fetchProfile()
                .onSuccess { res ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            profile = res.rider,
                            isOnline = res.isOnline,
                            deliveredToday = res.deliveredToday,
                            inProgressCount = res.inProgressCount,
                            statusBannerMessage = if (res.rider.isVerified) {
                                "KYC verified! You can now go Online."
                            } else {
                                "Status: ${res.rider.kycStatus.label}"
                            }
                        )
                    }
                    if (res.rider.isVerified) onVerified()
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(isLoading = false, statusBannerMessage = err.message ?: "Failed to refresh status")
                    }
                }
        }
    }

    private fun startLivePolling() {
        livePollingJob?.cancel()
        livePollingJob = viewModelScope.launch {
            while (isActive) {
                delay(5000L)
                val state = _uiState.value
                if (!state.isLoggedIn || prefs.riderToken.isNullOrBlank()) continue

                if (state.activeOrder != null) {
                    refreshActiveOrder()
                    fetchMessages(state.activeOrder.orderCode)
                } else if (state.isOnline) {
                    refreshOffers(autoAlertNew = true)
                }
            }
        }
    }

    fun refreshOffers(autoAlertNew: Boolean = false) {
        viewModelScope.launch {
            repository.fetchOffers()
                .onSuccess { offers ->
                    _uiState.update { it.copy(availableOffers = offers) }
                    if (autoAlertNew && _uiState.value.incomingOffer == null && _uiState.value.activeOrder == null) {
                        val freshOffer = offers.firstOrNull { it.orderCode !in alertedOfferCodes }
                        if (freshOffer != null) {
                            alertedOfferCodes.add(freshOffer.orderCode)
                            triggerIncomingOrder(freshOffer)
                        }
                    }
                }
        }
    }

    fun refreshActiveOrder() {
        viewModelScope.launch {
            repository.fetchActiveOrder()
                .onSuccess { order ->
                    _uiState.update {
                        it.copy(
                            activeOrder = order,
                            inProgressCount = if (order != null) 1 else 0
                        )
                    }
                }
        }
    }

    fun refreshNotifications() {
        viewModelScope.launch {
            repository.fetchNotifications()
                .onSuccess { list ->
                    _uiState.update { it.copy(notifications = list) }
                }
        }
    }

    fun refreshSupportTickets() {
        viewModelScope.launch {
            repository.fetchSupportTickets()
                .onSuccess { list ->
                    _uiState.update { it.copy(supportTickets = list) }
                }
        }
    }

    fun sendOtp(email: String) {
        val cleaned = email.trim().lowercase()
        if (cleaned.isBlank() || !Patterns.EMAIL_ADDRESS.matcher(cleaned).matches()) {
            _uiState.update { it.copy(statusBannerMessage = "Enter a valid email address") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, authEmail = cleaned) }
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

    fun verifyOtp(otp: String, onSuccess: (needsKyc: Boolean) -> Unit) {
        val email = _uiState.value.authEmail.trim().lowercase()
        if (email.isBlank() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            _uiState.update { it.copy(statusBannerMessage = "Enter a valid email address first") }
            return
        }
        if (otp.length < 4) {
            _uiState.update { it.copy(statusBannerMessage = "Enter the 4-digit OTP") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            repository.verifyOtp(email, otp)
                .onSuccess { (profile, isNewRider) ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isLoggedIn = true,
                            isOnline = false,
                            profile = profile,
                            statusBannerMessage = if (isNewRider) {
                                "Email verified! Complete your registration."
                            } else {
                                "Welcome back, ${profile.name}!"
                            }
                        )
                    }
                    refreshAllData()
                    startLivePolling()
                    val needsKyc = isNewRider ||
                        profile.phone.isBlank() ||
                        profile.vehiclePlate.isBlank() ||
                        profile.dlNumber.isBlank()
                    onSuccess(needsKyc)
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(isLoading = false, statusBannerMessage = err.message ?: "Invalid OTP")
                    }
                }
        }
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
        onComplete: (isVerified: Boolean) -> Unit
    ) {
        if (name.isBlank() || phone.length < 10 || vehiclePlate.isBlank() || dlNumber.isBlank() || rcNumber.isBlank()) {
            _uiState.update {
                it.copy(statusBannerMessage = "Name, 10-digit mobile, vehicle plate, DL & RC are required")
            }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            repository.submitKyc(
                name = name,
                phone = phone,
                email = email.ifBlank { _uiState.value.authEmail },
                serviceType = serviceType,
                vehiclePlate = vehiclePlate,
                vehicleModel = vehicleModel,
                dlNumber = dlNumber,
                rcNumber = rcNumber,
                aadhaarLast4 = aadhaarLast4,
                bankAccount = bankAccount,
                bankIfsc = bankIfsc
            ).onSuccess { (newStatus, serverRider) ->
                val verified = newStatus == KycStatus.VERIFIED
                _uiState.update { state ->
                    state.copy(
                        isLoading = false,
                        profile = serverRider ?: state.profile.copy(
                            name = name,
                            phone = phone,
                            email = email,
                            serviceType = serviceType,
                            vehiclePlate = vehiclePlate,
                            vehicleModel = vehicleModel,
                            dlNumber = dlNumber,
                            rcNumber = rcNumber,
                            aadhaarLast4 = aadhaarLast4,
                            bankIfsc = bankIfsc,
                            kycStatus = newStatus,
                            isVerified = verified
                        ),
                        statusBannerMessage = if (verified) {
                            "Registration verified! You can go Online now."
                        } else {
                            "Registration submitted! Waiting for admin verification."
                        }
                    )
                }
                onComplete(verified)
            }.onFailure { err ->
                _uiState.update {
                    it.copy(isLoading = false, statusBannerMessage = err.message ?: "Registration submit failed")
                }
            }
        }
    }

    fun toggleOnline(newValue: Boolean) {
        val state = _uiState.value
        if (!newValue && state.activeOrder != null) {
            _uiState.update {
                it.copy(statusBannerMessage = "Finish your active delivery (${state.activeOrder.orderCode}) before going offline.")
            }
            return
        }

        viewModelScope.launch {
            // If going Online and local state says not verified, re-check live server FIRST
            // so riders just approved in Neon unlock Go Online on the very first tap!
            var verified = state.profile.isVerified
            if (newValue && !verified) {
                _uiState.update { it.copy(isLoading = true) }
                val fresh = repository.fetchProfile()
                fresh.onSuccess { res ->
                    verified = res.rider.isVerified
                    _uiState.update { s ->
                        s.copy(
                            profile = res.rider,
                            deliveredToday = res.deliveredToday,
                            inProgressCount = res.inProgressCount
                        )
                    }
                }.onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            statusBannerMessage = err.message ?: "Unable to verify status with server."
                        )
                    }
                    return@launch
                }
            }

            if (newValue && !verified) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        statusBannerMessage = "KYC still PENDING (${it.profile.riderCode}). Approve in Neon DB and tap Check Status."
                    )
                }
                return@launch
            }

            repository.setOnlineStatus(newValue, state.riderLat, state.riderLng)
                .onSuccess { online ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isOnline = online,
                            statusBannerMessage = if (online) "You are now Online!" else "You are now Offline"
                        )
                    }
                    val ctx = getApplication<Application>()
                    if (online) {
                        alertedOfferCodes.clear()
                        RiderLocationForegroundService.start(
                            ctx,
                            orderId = state.activeOrder?.id,
                            orderCode = state.activeOrder?.orderCode
                        )
                        refreshOffers(autoAlertNew = true)
                    } else {
                        RiderLocationForegroundService.stop(ctx)
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            statusBannerMessage = err.message ?: "Could not change status"
                        )
                    }
                }
        }
    }

    fun triggerIncomingOrder(order: DeliveryOrder) {
        val initialSec = if (order.offerExpiresInSec in 1..60) order.offerExpiresInSec else 30
        _uiState.update {
            it.copy(incomingOffer = order, offerCountdownSec = initialSec)
        }
        RiderNotificationManager.showIncomingOrderAlert(
            context = getApplication(),
            orderCode = order.orderCode,
            pickupArea = order.pickupArea,
            dropArea = order.dropArea,
            earningRupees = order.riderEarning.toInt()
        )
        startOfferCountdown(initialSec)
    }

    private fun startOfferCountdown(startSeconds: Int) {
        countdownJob?.cancel()
        countdownJob = viewModelScope.launch {
            for (sec in startSeconds downTo 0) {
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
                    "Offer ${offer.orderCode} expired."
                } else {
                    state.statusBannerMessage
                }
            )
        }
    }

    fun rejectOrder(order: DeliveryOrder) {
        countdownJob?.cancel()
        RiderNotificationManager.cancelIncomingOrderAlert(getApplication())
        alertedOfferCodes.add(order.orderCode)
        viewModelScope.launch {
            repository.rejectOrder(order.orderCode)
                .onSuccess {
                    _uiState.update { state ->
                        state.copy(
                            incomingOffer = null,
                            availableOffers = state.availableOffers.filterNot { it.orderCode == order.orderCode },
                            statusBannerMessage = "Rejected ${order.orderCode}."
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(incomingOffer = null, statusBannerMessage = err.message ?: "Reject failed")
                    }
                }
        }
    }

    fun acceptOrder(order: DeliveryOrder, onAccepted: () -> Unit) {
        countdownJob?.cancel()
        RiderNotificationManager.cancelIncomingOrderAlert(getApplication())
        viewModelScope.launch {
            repository.acceptOrder(order.orderCode)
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
                    fetchMessages(accepted.orderCode)
                    onAccepted()
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            incomingOffer = null,
                            statusBannerMessage = err.message ?: "Unable to accept order"
                        )
                    }
                    refreshOffers(autoAlertNew = false)
                }
        }
    }

    fun advanceActiveOrder(deliveryPin: String? = null) {
        val current = _uiState.value.activeOrder ?: return
        val next = current.status.nextStatus() ?: return
        if (_uiState.value.isLoading) return

        viewModelScope.launch {
            _uiState.update { it.copy(pinError = null, isLoading = true) }
            repository.advanceStatus(current.orderCode, next, deliveryPin)
                .onSuccess { (updated, credited) ->
                    if (next == OrderStatus.DELIVERED) {
                        val earned = credited ?: updated.riderEarning
                        _uiState.update { state ->
                            state.copy(
                                isLoading = false,
                                activeOrder = null,
                                inProgressCount = 0,
                                deliveredToday = state.deliveredToday + 1,
                                completedOrdersList = listOf(updated) + state.completedOrdersList,
                                showPinSuccessModal = true,
                                lastCompletedEarning = earned,
                                statusBannerMessage = "Delivery ${updated.orderCode} completed! +₹${earned.toInt()} credited."
                            )
                        }
                        if (_uiState.value.isOnline) {
                            RiderLocationForegroundService.start(getApplication())
                        }
                        refreshAllData()
                    } else {
                        _uiState.update { state ->
                            state.copy(
                                isLoading = false,
                                activeOrder = updated,
                                statusBannerMessage = "Status updated: ${updated.status.label}"
                            )
                        }
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            pinError = err.message ?: "Status update failed",
                            statusBannerMessage = err.message
                        )
                    }
                }
        }
    }

    fun dismissPinSuccessModal() {
        _uiState.update { it.copy(showPinSuccessModal = false) }
    }

    fun fetchMessages(orderCode: String) {
        viewModelScope.launch {
            repository.fetchMessages(orderCode)
                .onSuccess { list ->
                    _uiState.update { it.copy(chatMessages = list) }
                }
        }
    }

    fun sendChatMessage(text: String) {
        val trimmed = text.trim()
        val orderCode = _uiState.value.activeOrder?.orderCode ?: return
        if (trimmed.isEmpty()) return

        viewModelScope.launch {
            repository.sendMessage(orderCode, trimmed)
                .onSuccess { serverList ->
                    _uiState.update { it.copy(chatMessages = serverList) }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(statusBannerMessage = err.message ?: "Message failed") }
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

    fun updateBaseUrl(baseUrl: String) {
        val trimmed = baseUrl.trim()
        if (trimmed.isBlank()) return
        repository.updateBaseUrl(trimmed)
        _uiState.update {
            it.copy(
                apiBaseUrl = trimmed,
                statusBannerMessage = "Server URL updated to $trimmed"
            )
        }
        if (_uiState.value.isLoggedIn) {
            refreshAllData()
        }
    }

    fun markAllNotificationsRead() {
        _uiState.update { state ->
            state.copy(notifications = state.notifications.map { it.copy(unread = false) })
        }
        viewModelScope.launch {
            repository.markAllNotificationsRead()
        }
    }

    fun raiseSupportTicket(subject: String, category: String) {
        if (subject.isBlank()) return
        viewModelScope.launch {
            repository.createSupportTicket(subject.trim(), category.trim())
                .onSuccess { ticket ->
                    _uiState.update { state ->
                        state.copy(
                            supportTickets = listOf(ticket) + state.supportTickets,
                            statusBannerMessage = "Ticket ${ticket.id} submitted!"
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(statusBannerMessage = err.message ?: "Could not submit ticket")
                    }
                }
        }
    }

    fun logout() {
        countdownJob?.cancel()
        livePollingJob?.cancel()
        alertedOfferCodes.clear()
        RiderNotificationManager.stopIncomingOrderAlertSoundAndVibration()
        RiderLocationForegroundService.stop(getApplication())
        prefs.clearSession()
        _uiState.update {
            RiderUiState(
                isLoggedIn = false,
                isOnline = false,
                darkModeEnabled = it.darkModeEnabled,
                notificationsEnabled = it.notificationsEnabled,
                languageLabel = it.languageLabel,
                apiBaseUrl = it.apiBaseUrl
            )
        }
    }

    override fun onCleared() {
        countdownJob?.cancel()
        livePollingJob?.cancel()
        RiderNotificationManager.stopIncomingOrderAlertSoundAndVibration()
        super.onCleared()
    }
}
