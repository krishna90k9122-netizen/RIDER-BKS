package com.example.riderbks.ui.navigation

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.riderbks.data.RiderViewModel
import com.example.riderbks.location.BatteryOptimizationHelper
import com.example.riderbks.ui.components.BksBottomNavBar
import com.example.riderbks.ui.components.RiderTab
import com.example.riderbks.ui.screens.auth.RiderAuthLoginScreen
import com.example.riderbks.ui.screens.auth.RiderKycFormScreen
import com.example.riderbks.ui.screens.auth.RiderKycPendingScreen
import com.example.riderbks.ui.screens.chat.RiderChatSheet
import com.example.riderbks.ui.screens.earnings.RiderEarningsScreen
import com.example.riderbks.ui.screens.home.RiderHomeScreen
import com.example.riderbks.ui.screens.onboarding.RiderOnboardingScreen
import com.example.riderbks.ui.screens.order.IncomingOrderOverlay
import com.example.riderbks.ui.screens.orders.RiderOrdersScreen
import com.example.riderbks.ui.screens.profile.RiderProfileScreen
import com.example.riderbks.ui.screens.splash.RiderSplashScreen
import com.example.riderbks.ui.screens.support.RiderSupportScreen
import com.example.riderbks.ui.screens.trip.ActiveTripScreen
import com.example.riderbks.ui.theme.BksTheme
import com.example.riderbks.ui.theme.BksYellow

object RiderRoutes {
    const val SPLASH = "splash"
    const val ONBOARDING = "onboarding"
    const val LOGIN = "login"
    const val KYC = "kyc"
    const val KYC_PENDING = "kyc_pending"
    const val HOME = "home"
    const val ORDERS = "orders"
    const val EARNINGS = "earnings"
    const val PROFILE = "profile"
    const val ACTIVE_TRIP = "active_trip"
    const val SUPPORT = "support"
}

@Composable
fun RiderNavGraph(
    viewModel: RiderViewModel
) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val state by viewModel.uiState.collectAsState()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: RiderRoutes.SPLASH
    val snackbarHostState = remember { SnackbarHostState() }
    var showChatSheet by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { _ ->
        viewModel.toggleOnline(true)
        BatteryOptimizationHelper.requestIgnoreOptimizations(context)
    }

    fun requestOnlineWithPermissions(targetOnline: Boolean) {
        if (!targetOnline) {
            viewModel.toggleOnline(false)
            return
        }
        val perms = buildList {
            add(Manifest.permission.ACCESS_FINE_LOCATION)
            add(Manifest.permission.ACCESS_COARSE_LOCATION)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                add(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
        permissionLauncher.launch(perms.toTypedArray())
    }

    LaunchedEffect(state.statusBannerMessage) {
        val msg = state.statusBannerMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearBanner()
    }

    val showBottomBar = currentRoute in listOf(
        RiderRoutes.HOME,
        RiderRoutes.ORDERS,
        RiderRoutes.EARNINGS,
        RiderRoutes.PROFILE
    )

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = BksTheme.colors.background,
            snackbarHost = {
                SnackbarHost(snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = BksTheme.colors.cardElevated,
                        contentColor = Color.White,
                        actionColor = BksYellow
                    )
                }
            },
            bottomBar = {
                if (showBottomBar) {
                    BksBottomNavBar(
                        currentRoute = currentRoute,
                        onSelectTab = { tab: RiderTab ->
                            if (currentRoute != tab.route) {
                                navController.navigate(tab.route) {
                                    popUpTo(RiderRoutes.HOME) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        }
                    )
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = RiderRoutes.SPLASH,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = innerPadding.calculateBottomPadding())
            ) {
                composable(RiderRoutes.SPLASH) {
                    RiderSplashScreen(
                        onFinished = {
                            val next = when {
                                state.isLoggedIn -> RiderRoutes.HOME
                                else -> RiderRoutes.ONBOARDING
                            }
                            navController.navigate(next) {
                                popUpTo(RiderRoutes.SPLASH) { inclusive = true }
                            }
                        }
                    )
                }

                composable(RiderRoutes.ONBOARDING) {
                    RiderOnboardingScreen(
                        onRegisterNow = {
                            viewModel.markOnboardingDone()
                            navController.navigate(RiderRoutes.LOGIN)
                        },
                        onLogin = {
                            viewModel.markOnboardingDone()
                            navController.navigate(RiderRoutes.LOGIN)
                        }
                    )
                }

                composable(RiderRoutes.LOGIN) {
                    RiderAuthLoginScreen(
                        otpSent = state.otpSent,
                        isLoading = state.isLoading,
                        bannerMessage = state.statusBannerMessage,
                        onSendOtp = viewModel::sendOtp,
                        onVerifyOtp = { otp ->
                            viewModel.verifyOtp(otp) { needsKyc ->
                                if (needsKyc) {
                                    navController.navigate(RiderRoutes.KYC) {
                                        popUpTo(RiderRoutes.ONBOARDING) { inclusive = true }
                                    }
                                } else {
                                    navController.navigate(RiderRoutes.HOME) {
                                        popUpTo(RiderRoutes.ONBOARDING) { inclusive = true }
                                    }
                                }
                            }
                        },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(RiderRoutes.KYC) {
                    RiderKycFormScreen(
                        initialEmail = state.profile.email.ifBlank { state.authEmail },
                        isLoading = state.isLoading,
                        onUploadDocument = { docType, base64, onDone ->
                            viewModel.uploadKycDocument(docType, base64, onResult = onDone)
                        },
                        onSubmit = { name, phone, email, serviceType, plate, model, dl, rc, aadhaar4, bankAccount, bankIfsc ->
                            viewModel.submitKyc(
                                name = name,
                                phone = phone,
                                email = email,
                                serviceType = serviceType,
                                vehiclePlate = plate,
                                vehicleModel = model,
                                dlNumber = dl,
                                rcNumber = rc,
                                aadhaarLast4 = aadhaar4,
                                bankAccount = bankAccount,
                                bankIfsc = bankIfsc
                            ) { isVerified ->
                                if (isVerified) {
                                    navController.navigate(RiderRoutes.HOME) {
                                        popUpTo(RiderRoutes.KYC) { inclusive = true }
                                    }
                                } else {
                                    navController.navigate(RiderRoutes.KYC_PENDING) {
                                        popUpTo(RiderRoutes.KYC) { inclusive = true }
                                    }
                                }
                            }
                        },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(RiderRoutes.KYC_PENDING) {
                    RiderKycPendingScreen(
                        riderName = state.profile.name,
                        isLoading = state.isLoading,
                        onCheckStatus = {
                            viewModel.refreshProfileAndCheckVerification {
                                navController.navigate(RiderRoutes.HOME) {
                                    popUpTo(RiderRoutes.KYC_PENDING) { inclusive = true }
                                }
                            }
                        },
                        onGoHome = {
                            navController.navigate(RiderRoutes.HOME) {
                                popUpTo(RiderRoutes.KYC_PENDING) { inclusive = true }
                            }
                        }
                    )
                }

                composable(RiderRoutes.HOME) {
                    RiderHomeScreen(
                        state = state,
                        onToggleOnline = ::requestOnlineWithPermissions,
                        onCheckVerificationStatus = { viewModel.refreshProfileAndCheckVerification() },
                        onRefresh = { viewModel.refreshAllData() },
                        onOpenKyc = { navController.navigate(RiderRoutes.KYC) },
                        onOpenOrderOffer = { offer -> viewModel.triggerIncomingOrder(offer) },
                        onSeeAllOrders = { navController.navigate(RiderRoutes.ORDERS) },
                        onResumeActiveTrip = { navController.navigate(RiderRoutes.ACTIVE_TRIP) },
                        onOpenEarnings = { navController.navigate(RiderRoutes.EARNINGS) },
                        onMarkNotificationsRead = viewModel::markAllNotificationsRead
                    )
                }

                composable(RiderRoutes.ORDERS) {
                    RiderOrdersScreen(
                        state = state,
                        onOpenOffer = { offer -> viewModel.triggerIncomingOrder(offer) },
                        onResumeActive = { navController.navigate(RiderRoutes.ACTIVE_TRIP) },
                        onRefreshHistory = viewModel::refreshCompletedOrders,
                        onRefreshAll = { viewModel.refreshAllData() }
                    )
                }

                composable(RiderRoutes.ACTIVE_TRIP) {
                    val active = state.activeOrder
                    if (active == null) {
                        LaunchedEffect(Unit) {
                            navController.navigate(RiderRoutes.HOME) {
                                popUpTo(RiderRoutes.ACTIVE_TRIP) { inclusive = true }
                            }
                        }
                    } else {
                        ActiveTripScreen(
                            order = active,
                            riderLat = state.riderLat,
                            riderLng = state.riderLng,
                            isLoading = state.isLoading,
                            pinError = state.pinError,
                            showSuccessModal = state.showPinSuccessModal,
                            lastEarned = state.lastCompletedEarning,
                            onAdvanceStatus = { pin -> viewModel.advanceActiveOrder(pin) },
                            onOpenChat = { showChatSheet = true },
                            onDismissSuccess = {
                                viewModel.dismissPinSuccessModal()
                                navController.navigate(RiderRoutes.HOME) {
                                    popUpTo(RiderRoutes.ACTIVE_TRIP) { inclusive = true }
                                }
                            },
                            onBack = { navController.popBackStack() }
                        )
                    }
                }

                composable(RiderRoutes.EARNINGS) {
                    RiderEarningsScreen(
                        state = state,
                        onSelectRange = viewModel::selectEarningsRange,
                        onRequestPayout = viewModel::requestPayout,
                        onSettleCod = viewModel::settleCod,
                        onRefresh = { viewModel.refreshAllData() }
                    )
                }

                composable(RiderRoutes.PROFILE) {
                    RiderProfileScreen(
                        state = state,
                        onToggleOnline = ::requestOnlineWithPermissions,
                        onCheckVerificationStatus = { viewModel.refreshProfileAndCheckVerification() },
                        onToggleNotifications = viewModel::toggleNotifications,
                        onToggleDarkMode = viewModel::toggleDarkMode,
                        onCycleLanguage = viewModel::cycleLanguage,
                        onUpdateBaseUrl = viewModel::updateBaseUrl,
                        onOpenSupport = { navController.navigate(RiderRoutes.SUPPORT) },
                        onOpenKyc = { navController.navigate(RiderRoutes.KYC) },
                        onLogout = {
                            viewModel.logout()
                            navController.navigate(RiderRoutes.ONBOARDING) {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    )
                }

                composable(RiderRoutes.SUPPORT) {
                    RiderSupportScreen(
                        tickets = state.supportTickets,
                        onRaiseTicket = viewModel::raiseSupportTicket,
                        onOpenChat = { showChatSheet = true },
                        onBack = { navController.popBackStack() }
                    )
                }
            }
        }

        // Offline Connectivity Banner (auto-hides & re-syncs when 4G returns)
        AnimatedVisibility(
            visible = !state.isConnected,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.TopCenter)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFDC2626))
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.WifiOff,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "No internet connection • Waiting to reconnect...",
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Full-Screen Incoming Order Ringing Overlay
        val incomingOffer = state.incomingOffer
        AnimatedVisibility(
            visible = incomingOffer != null,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            if (incomingOffer != null) {
                IncomingOrderOverlay(
                    order = incomingOffer,
                    countdownSec = state.offerCountdownSec,
                    onAccept = {
                        viewModel.acceptOrder(incomingOffer) {
                            navController.navigate(RiderRoutes.ACTIVE_TRIP) {
                                launchSingleTop = true
                            }
                        }
                    },
                    onReject = { viewModel.rejectOrder(incomingOffer) },
                    onDismiss = { viewModel.dismissIncomingOffer(expired = false) }
                )
            }
        }

        if (showChatSheet) {
            RiderChatSheet(
                customerName = state.activeOrder?.customerName ?: "BKS Support",
                messages = state.chatMessages,
                onSendMessage = viewModel::sendChatMessage,
                onDismiss = { showChatSheet = false }
            )
        }
    }
}
