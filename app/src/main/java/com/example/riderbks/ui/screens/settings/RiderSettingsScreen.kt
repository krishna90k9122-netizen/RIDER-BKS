package com.example.riderbks.ui.screens.settings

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.SupportAgent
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.riderbks.data.RiderUiState
import com.example.riderbks.ui.components.BksCard
import com.example.riderbks.ui.components.BksPrimaryButton
import com.example.riderbks.ui.components.BksTopBar
import com.example.riderbks.ui.theme.BksGreen
import com.example.riderbks.ui.theme.BksTheme
import com.example.riderbks.ui.theme.BksYellow

@Composable
fun RiderSettingsScreen(
    state: RiderUiState,
    onToggleOnline: (Boolean) -> Unit,
    onToggleNotifications: (Boolean) -> Unit,
    onToggleDarkMode: (Boolean) -> Unit,
    onCycleLanguage: () -> Unit,
    onUpdateServerConfig: (demoMode: Boolean, baseUrl: String) -> Unit,
    onOpenSupport: () -> Unit,
    onBack: () -> Unit
) {
    var showServerDialog by remember { mutableStateOf(false) }
    var infoDialog by remember { mutableStateOf<Pair<String, String>?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BksTheme.colors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        BksTopBar(title = "Settings", onBack = onBack)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            BksCard(contentPadding = PaddingValues(vertical = 4.dp)) {
                SettingsToggleRow(
                    icon = Icons.Rounded.CheckCircle,
                    iconTint = BksGreen,
                    label = "Online Status",
                    checked = state.isOnline,
                    onCheckedChange = onToggleOnline
                )
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = BksTheme.colors.border)
                SettingsToggleRow(
                    icon = Icons.Rounded.Notifications,
                    label = "Notifications",
                    checked = state.notificationsEnabled,
                    onCheckedChange = onToggleNotifications
                )
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = BksTheme.colors.border)
                SettingsNavRow(
                    icon = Icons.Rounded.Language,
                    label = "Language",
                    trailingValue = state.languageLabel,
                    onClick = onCycleLanguage
                )
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = BksTheme.colors.border)
                SettingsToggleRow(
                    icon = Icons.Rounded.DarkMode,
                    label = "Dark Mode",
                    checked = state.darkModeEnabled,
                    onCheckedChange = onToggleDarkMode
                )
            }

            BksCard(contentPadding = PaddingValues(vertical = 4.dp)) {
                SettingsNavRow(
                    icon = Icons.Rounded.Storage,
                    label = "Backend & Demo Mode",
                    trailingValue = if (state.isDemoMode) "Demo" else "Live API",
                    onClick = { showServerDialog = true }
                )
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = BksTheme.colors.border)
                SettingsNavRow(
                    icon = Icons.Rounded.Info,
                    label = "About BKS Rider",
                    onClick = {
                        infoDialog = "About BKS Rider" to "BKS Rider v1.0 — Jamshedpur bike & auto hyperlocal delivery partner app."
                    }
                )
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = BksTheme.colors.border)
                SettingsNavRow(
                    icon = Icons.Rounded.Lock,
                    label = "Privacy Policy",
                    onClick = {
                        infoDialog = "Privacy Policy" to "Live GPS is shared only while you are Online or actively fulfilling a delivery order. Mock GPS is blocked for rider safety."
                    }
                )
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = BksTheme.colors.border)
                SettingsNavRow(
                    icon = Icons.Rounded.Description,
                    label = "Terms & Conditions",
                    onClick = {
                        infoDialog = "Terms & Conditions" to "Delivery PIN verification is mandatory for all drops. COD collected cash is tracked in your Rider Wallet ledger."
                    }
                )
            }
        }

        Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp)) {
            BksPrimaryButton(
                text = "Contact Support",
                onClick = onOpenSupport,
                leadingIcon = Icons.Rounded.SupportAgent
            )
        }
    }

    if (showServerDialog) {
        var draftUrl by remember { mutableStateOf(state.apiBaseUrl) }
        var draftDemo by remember { mutableStateOf(state.isDemoMode) }

        AlertDialog(
            onDismissRequest = { showServerDialog = false },
            containerColor = BksTheme.colors.surface,
            title = {
                Text("Backend Connection", color = BksTheme.colors.textPrimary, fontWeight = FontWeight.Bold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Use Demo Mode", color = BksTheme.colors.textPrimary)
                        Switch(
                            checked = draftDemo,
                            onCheckedChange = { draftDemo = it },
                            colors = SwitchDefaults.colors(checkedTrackColor = BksYellow)
                        )
                    }
                    OutlinedTextField(
                        value = draftUrl,
                        onValueChange = { draftUrl = it },
                        label = { Text("API Base URL") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = "Connects to /api/rider/* endpoints (e.g. http://10.0.2.2:4000/ for emulator).",
                        color = BksTheme.colors.textMuted,
                        fontSize = 11.sp
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onUpdateServerConfig(draftDemo, draftUrl)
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
}

@Composable
private fun SettingsToggleRow(
    icon: ImageVector,
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    iconTint: Color = BksTheme.colors.textPrimary
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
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
private fun SettingsNavRow(
    icon: ImageVector,
    label: String,
    trailingValue: String? = null,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = BksTheme.colors.textPrimary, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(14.dp))
        Text(
            text = label,
            color = BksTheme.colors.textPrimary,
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
