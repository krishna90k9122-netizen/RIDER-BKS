package com.example.riderbks.ui.screens.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.TwoWheeler
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.example.riderbks.ui.components.BksTopBar
import com.example.riderbks.ui.theme.BksGreen
import com.example.riderbks.ui.theme.BksGreenSoft
import com.example.riderbks.ui.theme.BksRed
import com.example.riderbks.ui.theme.BksTheme
import com.example.riderbks.ui.theme.BksYellow

@Composable
fun RiderProfileScreen(
    state: RiderUiState,
    onOpenSettings: () -> Unit,
    onOpenSupport: () -> Unit,
    onOpenKyc: () -> Unit,
    onLogout: () -> Unit
) {
    val profile = state.profile
    var detailDialog by remember { mutableStateOf<Pair<String, List<Pair<String, String>>>?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BksTheme.colors.background)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
    ) {
        BksTopBar(
            title = "My Profile",
            trailing = {
                IconButton(onClick = onOpenSettings) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = "Settings",
                        tint = BksTheme.colors.textPrimary
                    )
                }
            }
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            BksAvatarInitials(name = profile.name, isOnline = state.isOnline, size = 96.dp)
            Spacer(Modifier.height(14.dp))
            Text(
                text = profile.name,
                color = BksTheme.colors.textPrimary,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = "Rider ID: ${profile.riderCode}",
                color = BksTheme.colors.textSecondary,
                fontSize = 13.sp
            )
            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(if (profile.isVerified) BksGreenSoft else BksTheme.colors.cardElevated)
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
                    text = if (profile.isVerified) "Verified" else profile.kycStatus.label,
                    color = if (profile.isVerified) BksGreen else BksYellow,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(22.dp))

            BksCard(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(vertical = 6.dp)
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
                    title = "Documents",
                    onClick = onOpenKyc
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
                    onClick = onLogout
                )
            }
            Spacer(Modifier.height(16.dp))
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
}

@Composable
private fun ProfileRow(
    icon: ImageVector,
    title: String,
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
        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = BksTheme.colors.textMuted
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
