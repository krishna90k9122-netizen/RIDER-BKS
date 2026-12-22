package com.example.riderbks.ui.screens.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.TwoWheeler
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.riderbks.data.RiderUiState
import com.example.riderbks.ui.components.BksAvatarInitials
import com.example.riderbks.ui.components.BksCard
import com.example.riderbks.ui.components.BksPrimaryButton
import com.example.riderbks.ui.components.BksTopBar
import com.example.riderbks.ui.theme.BksGreen
import com.example.riderbks.ui.theme.BksGreenSoft
import com.example.riderbks.ui.theme.BksRed
import com.example.riderbks.ui.theme.BksTheme
import com.example.riderbks.ui.theme.BksYellow

@Composable
fun RiderProfileScreen(
    state: RiderUiState,
    onToggleOnline: (Boolean) -> Unit,
    onCheckVerificationStatus: () -> Unit,
    onToggleNotifications: (Boolean) -> Unit,
    onToggleDarkMode: (Boolean) -> Unit,
    onCycleLanguage: () -> Unit,
    onUpdateBaseUrl: (baseUrl: String) -> Unit,
    onOpenSupport: () -> Unit,
    onOpenKyc: () -> Unit,
    onLogout: () -> Unit
) {
    val profile = state.profile
    var detailDialog by remember { mutableStateOf<Pair<String, List<Pair<String, String>>>?>(null) }
    var infoDialog by remember { mutableStateOf<Pair<String, String>?>(null) }
    var showServerDialog by remember { mutableStateOf(false) }
    var showLogoutConfirm by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BksTheme.colors.background)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
    ) {
        BksTopBar(title = "My Profile")

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Profile Hero Card with 3-Stat Quick Strip
            BksCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = BksYellow.copy(alpha = 0.35f),
                cornerRadius = 22.dp,
                contentPadding = PaddingValues(18.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    BksAvatarInitials(name = profile.name, isOnline = state.isOnline, size = 86.dp)
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = profile.name,
                        color = BksTheme.colors.textPrimary,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "Rider ID: ${profile.riderCode.ifBlank { "—" }}",
                        color = BksTheme.colors.textSecondary,
                        fontSize = 13.sp
                    )
                    Spacer(Modifier.height(8.dp))

                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (profile.isVerified) BksGreenSoft else BksTheme.colors.cardElevated)
                            .clickable { onCheckVerificationStatus() }
                            .padding(horizontal = 12.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Verified,
                            contentDescription = null,
                            tint = if (profile.isVerified) BksGreen else BksYellow,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = if (profile.isVerified) "Verified" else "${profile.kycStatus.label} • Tap to Refresh",
                            color = if (profile.isVerified) BksGreen else BksYellow,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(Modifier.height(16.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(BksTheme.colors.background)
                            .padding(vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        ProfileMiniStat(label = "Trips", value = profile.totalTrips.toString(), color = BksTheme.colors.textPrimary)
                        ProfileMiniStat(label = "Wallet", value = "₹${profile.walletBalance.toInt()}", color = BksGreen)
                        ProfileMiniStat(label = "COD", value = "₹${profile.cashInHand.toInt()}", color = BksYellow)
                    }
                }
            }

            ProfileSectionHeader("ACCOUNT & VEHICLE")

            // Account & Vehicle Card
            BksCard(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(vertical = 4.dp)
            ) {
                ProfileRow(
                    icon = Icons.Rounded.Person,
                    title = "Personal Details",
                    onClick = {
                        detailDialog = "Personal Details" to listOf(
                            "Name" to profile.name,
                            "Phone" to profile.phone,
                            "Email" to profile.email,
                            "Rider ID" to profile.riderCode
                        )
                    }
                )
                RowDivider()
                ProfileRow(
                    icon = Icons.Rounded.TwoWheeler,
                    title = "Vehicle Details",
                    onClick = {
                        detailDialog = "Vehicle Details" to listOf(
                            "Service" to profile.serviceType.displayName,
                            "Vehicle Model" to profile.vehicleModel,
                            "Number Plate" to profile.vehiclePlate,
                            "Total Trips" to profile.totalTrips.toString()
                        )
                    }
                )
                RowDivider()
                ProfileRow(
                    icon = Icons.Rounded.AccountBalance,
                    title = "Bank Details",
                    onClick = {
                        detailDialog = "Bank Details" to listOf(
                            "Account" to profile.bankAccountMasked,
                            "IFSC" to profile.bankIfsc,
                            "Wallet Balance" to "₹${profile.walletBalance.toInt()}",
                            "Cash in Hand" to "₹${profile.cashInHand.toInt()}"
                        )
                    }
                )
                RowDivider()
                ProfileRow(
                    icon = Icons.Rounded.Description,
                    title = "Documents & Registration",
                    onClick = onOpenKyc
                )
            }

            ProfileSectionHeader("APP PREFERENCES")

            // Merged Settings / App Preferences Card
            BksCard(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(vertical = 4.dp)
            ) {
                ProfileToggleRow(
                    icon = Icons.Rounded.CheckCircle,
                    iconTint = BksGreen,
                    label = "Online Status",
                    checked = state.isOnline,
                    onCheckedChange = onToggleOnline
                )
                RowDivider()
                ProfileToggleRow(
                    icon = Icons.Rounded.Notifications,
                    label = "Notifications",
                    checked = state.notificationsEnabled,
                    onCheckedChange = onToggleNotifications
                )
                RowDivider()
                ProfileRow(
                    icon = Icons.Rounded.Language,
                    title = "Language",
                    trailingValue = state.languageLabel,
                    onClick = onCycleLanguage
                )
                RowDivider()
                ProfileToggleRow(
                    icon = Icons.Rounded.DarkMode,
                    label = "Dark Mode",
                    checked = state.darkModeEnabled,
                    onCheckedChange = onToggleDarkMode
                )
            }

            ProfileSectionHeader("SUPPORT & SYSTEM")

            // Merged Backend, Legal, Support & Logout Card
            BksCard(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(vertical = 4.dp)
            ) {
                ProfileRow(
                    icon = Icons.Rounded.Storage,
                    title = "Server URL",
                    trailingValue = "Live API",
                    onClick = { showServerDialog = true }
                )
                RowDivider()
                ProfileRow(
                    icon = Icons.Rounded.Info,
                    title = "About BKS Rider",
                    onClick = {
                        infoDialog = "About BKS Rider" to "BKS Rider v1.0 — Jamshedpur bike & auto hyperlocal delivery partner app."
                    }
                )
                RowDivider()
                ProfileRow(
                    icon = Icons.Rounded.Lock,
                    title = "Privacy Policy",
                    onClick = {
                        infoDialog = "Privacy Policy" to "Live GPS is shared only while you are Online or actively fulfilling a delivery order. Mock GPS is blocked for rider safety."
                    }
                )
                RowDivider()
                ProfileRow(
                    icon = Icons.Rounded.Description,
                    title = "Terms & Conditions",
                    onClick = {
                        infoDialog = "Terms & Conditions" to "Delivery PIN verification is mandatory for all drops. COD collected cash is tracked in your Rider Wallet ledger."
                    }
                )
                RowDivider()
                ProfileRow(
                    icon = Icons.AutoMirrored.Rounded.HelpOutline,
                    title = "Help & Support",
                    onClick = onOpenSupport
                )
                RowDivider()
                ProfileRow(
                    icon = Icons.AutoMirrored.Rounded.Logout,
                    title = "Logout",
                    iconTint = BksRed,
                    titleColor = BksRed,
                    onClick = { showLogoutConfirm = true }
                )
            }

            BksPrimaryButton(
                text = "Contact Support",
                onClick = onOpenSupport,
                leadingIcon = Icons.Rounded.SupportAgent
            )
            Spacer(Modifier.height(10.dp))
        }
    }

    detailDialog?.let { (title, pairs) ->
        AlertDialog(
            onDismissRequest = { detailDialog = null },
            containerColor = BksTheme.colors.surface,
            title = {
                Text(title, color = BksTheme.colors.textPrimary, fontWeight = FontWeight.Bold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    pairs.forEach { (k, v) ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(k, color = BksTheme.colors.textSecondary, fontSize = 13.sp)
                            Text(v, color = BksTheme.colors.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { detailDialog = null }) {
                    Text("Done", color = BksYellow, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    if (showServerDialog) {
        var draftUrl by remember { mutableStateOf(state.apiBaseUrl) }

        AlertDialog(
            onDismissRequest = { showServerDialog = false },
            containerColor = BksTheme.colors.surface,
            title = {
                Text("Server URL", color = BksTheme.colors.textPrimary, fontWeight = FontWeight.Bold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = draftUrl,
                        onValueChange = { draftUrl = it },
                        label = { Text("API Base URL") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = "Connects to /api/rider/ endpoints (e.g. http://10.0.2.2:5050/ for emulator or http://<PC-IP>:5050/ on Wi-Fi).",
                        color = BksTheme.colors.textMuted,
                        fontSize = 11.sp
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onUpdateBaseUrl(draftUrl)
                        showServerDialog = false
                    }
                ) {
                    Text("Save", color = BksYellow, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showServerDialog = false }) {
                    Text("Cancel", color = BksTheme.colors.textSecondary)
                }
            }
        )
    }

    infoDialog?.let { (title, body) ->
        AlertDialog(
            onDismissRequest = { infoDialog = null },
            containerColor = BksTheme.colors.surface,
            title = { Text(title, color = BksTheme.colors.textPrimary, fontWeight = FontWeight.Bold) },
            text = { Text(body, color = BksTheme.colors.textSecondary) },
            confirmButton = {
                TextButton(onClick = { infoDialog = null }) {
                    Text("OK", color = BksYellow, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    if (showLogoutConfirm) {
        AlertDialog(
            onDismissRequest = { showLogoutConfirm = false },
            containerColor = BksTheme.colors.surface,
            title = { Text("Logout?", color = BksTheme.colors.textPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    text = if (state.activeOrder != null) {
                        "You still have an active delivery (${state.activeOrder.orderCode}). Are you sure you want to logout?"
                    } else {
                        "You will be switched Offline and signed out of BKS Rider."
                    },
                    color = BksTheme.colors.textSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutConfirm = false
                        onLogout()
                    }
                ) {
                    Text("Logout", color = BksRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutConfirm = false }) {
                    Text("Cancel", color = BksTheme.colors.textSecondary)
                }
            }
        )
    }
}

@Composable
private fun ProfileRow(
    icon: ImageVector,
    title: String,
    trailingValue: String? = null,
    iconTint: Color = BksTheme.colors.textPrimary,
    titleColor: Color = BksTheme.colors.textPrimary,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(14.dp))
        Text(
            text = title,
            color = titleColor,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f)
        )
        if (!trailingValue.isNullOrBlank()) {
            Text(
                text = trailingValue,
                color = BksTheme.colors.textSecondary,
                fontSize = 13.sp,
                modifier = Modifier.padding(end = 4.dp)
            )
        }
        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = BksTheme.colors.textMuted
        )
    }
}

@Composable
private fun ProfileToggleRow(
    icon: ImageVector,
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    iconTint: Color = BksTheme.colors.textPrimary
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(14.dp))
        Text(
            text = label,
            color = BksTheme.colors.textPrimary,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = BksGreen,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = BksTheme.colors.border
            )
        )
    }
}

@Composable
private fun RowDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 16.dp),
        color = BksTheme.colors.border
    )
}

@Composable
private fun ProfileSectionHeader(label: String) {
    Text(
        text = label,
        color = BksTheme.colors.textMuted,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.8.sp,
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 4.dp, top = 4.dp)
    )
}

@Composable
private fun ProfileMiniStat(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, color = color, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
        Text(label, color = BksTheme.colors.textSecondary, fontSize = 11.sp, fontWeight = FontWeight.Medium)
    }
}
