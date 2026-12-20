package com.example.riderbks.ui.screens.onboarding

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.riderbks.R
import com.example.riderbks.ui.components.BksOutlinedButton
import com.example.riderbks.ui.components.BksPrimaryButton
import com.example.riderbks.ui.components.BksWordmark

@Composable
fun RiderOnboardingScreen(
    onRegisterNow: () -> Unit,
    onLogin: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A0C0F))
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_onboarding_rider),
            contentDescription = "BKS Delivery Partner",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF0A0C0F).copy(alpha = 0.85f),
                            Color(0xFF0A0C0F).copy(alpha = 0.15f),
                            Color(0xFF0A0C0F).copy(alpha = 0.92f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.padding(top = 34.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                BksWordmark(bksFontSize = 46, riderFontSize = 42)
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Your Bike Delivery Partner",
                    color = Color.White.copy(alpha = 0.9f),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center
                )
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                BksPrimaryButton(
                    text = "Register Now",
                    onClick = onRegisterNow,
                    trailingIcon = Icons.AutoMirrored.Rounded.ArrowForward
                )
                BksOutlinedButton(
                    text = "Login",
                    onClick = onLogin,
                    borderColor = Color.White.copy(alpha = 0.35f),
                    textColor = Color.White
                )
                Spacer(Modifier.height(4.dp))
            }
        }
    }
}
