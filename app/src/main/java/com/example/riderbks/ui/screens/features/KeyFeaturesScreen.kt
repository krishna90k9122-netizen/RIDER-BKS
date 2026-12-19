package com.example.riderbks.ui.screens.features

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.TwoWheeler
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.riderbks.ui.components.BksCard
import com.example.riderbks.ui.components.BksTopBar
import com.example.riderbks.ui.components.BksYellowWaveFooter
import com.example.riderbks.ui.theme.BksTheme
import com.example.riderbks.ui.theme.BksYellow

private data class RiderFeatureItem(val icon: ImageVector, val title: String)

@Composable
fun KeyFeaturesScreen(
    onBack: () -> Unit
) {
    val features = listOf(
        RiderFeatureItem(Icons.Rounded.Bolt, "Real-time\nOrder Requests"),
        RiderFeatureItem(Icons.Rounded.LocationOn, "Live GPS\nTracking"),
        RiderFeatureItem(Icons.Rounded.AccountBalanceWallet, "Earnings\nDashboard"),
        RiderFeatureItem(Icons.Rounded.Shield, "Easy Profile\nManagement"),
        RiderFeatureItem(Icons.Rounded.SupportAgent, "Fast Support"),
        RiderFeatureItem(Icons.Rounded.VerifiedUser, "Secure & Reliable")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BksTheme.colors.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            BksTopBar(
                title = "Key Features",
                titleColor = BksYellow,
                onBack = onBack
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                features.forEach { item ->
                    BksCard(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(BksTheme.colors.background),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = item.title,
                                    tint = BksYellow,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                            Spacer(Modifier.width(18.dp))
                            Text(
                                text = item.title,
                                color = BksTheme.colors.textPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                lineHeight = 20.sp
                            )
                        }
                    }
                }
            }
        }

        BksYellowWaveFooter(height = 108.dp) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.TwoWheeler,
                    contentDescription = null,
                    tint = Color(0xFF0A0C0F),
                    modifier = Modifier.size(34.dp)
                )
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(
                        text = "BKS",
                        color = Color(0xFF0A0C0F),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        fontStyle = FontStyle.Italic,
                        lineHeight = 18.sp
                    )
                    Text(
                        text = "RIDER",
                        color = Color(0xFF0A0C0F),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        fontStyle = FontStyle.Italic,
                        lineHeight = 18.sp
                    )
                }
            }
        }
    }
}
