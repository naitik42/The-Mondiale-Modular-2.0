package com.mondiale.modular

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Navy = Color(0xFF101C32)
private val Gold = Color(0xFFD6B15E)
private val White = Color(0xFFF7F8FA)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MondialeApp()
        }
    }
}

@Composable
fun MondialeApp() {
    MaterialTheme {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Navy)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(55.dp))

            Text(
                text = "THE MONDIALE",
                color = Gold,
                fontSize = 27.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "MODULAR",
                color = White,
                fontSize = 17.sp,
                letterSpacing = 7.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "PROFESSIONAL EMPLOYEE MANAGEMENT",
                color = Color.LightGray,
                fontSize = 10.sp
            )

            Spacer(modifier = Modifier.height(65.dp))

            Text(
                text = "Welcome",
                color = White,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Choose your portal to continue",
                color = Color.LightGray,
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(35.dp))

            PortalButton("EMPLOYEE PORTAL") {
                // Employee portal will be added next
            }

            Spacer(modifier = Modifier.height(18.dp))

            PortalButton("ADMIN PORTAL") {
                // Admin portal will be added next
            }

            Spacer(modifier = Modifier.weight(1f))

            Text(
                text = "PREMIUM ATTENDANCE & MANAGEMENT SYSTEM",
                color = Gold,
                fontSize = 10.sp
            )
        }
    }
}

@Composable
fun PortalButton(
    title: String,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(58.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Gold,
            contentColor = Navy
        )
    ) {
        Text(
            text = title,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp
        )
    }
}
