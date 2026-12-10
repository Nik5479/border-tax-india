package com.bordertax.india.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bordertax.india.R
import com.bordertax.india.ui.components.DemoBanner
import com.bordertax.india.ui.components.SectionTitle
import com.bordertax.india.ui.theme.Navy

@Composable
fun AboutScreen() {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        DemoBanner()
        Spacer(Modifier.height(12.dp))
        SectionTitle("About BorderTax India")
        Text("Our mission is to make vehicle travel across India easier and simpler.", fontSize = 15.sp)
        Spacer(Modifier.height(16.dp))
        // Mockup wala India Gate photo.
        Image(
            painter = painterResource(R.drawable.india_gate),
            contentDescription = "India Gate, New Delhi",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxWidth().height(180.dp).clip(RoundedCornerShape(12.dp))
        )
        Spacer(Modifier.height(16.dp))
        listOf(
            "✓ Accurate & Updated Information (demo rates — confirm on official portal)",
            "✓ Easy to Use Interface",
            "✓ Secure & Reliable Platform",
            "✓ Support for All States"
        ).forEach {
            Text(it, fontSize = 14.sp, modifier = Modifier.padding(vertical = 4.dp))
        }
        Spacer(Modifier.height(16.dp))
        Text("“Drive Freely. Travel Easily.”", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Navy)
        Spacer(Modifier.height(16.dp))
        Text("Version 1.0.0-demo • Android (Kotlin + Jetpack Compose) • Package com.bordertax.india", fontSize = 12.sp)
        Text("This is a DEMO app. It is not affiliated with the Government of India, MoRTH, NIC or Parivahan. No real govt API and no real payment gateway are used.", fontSize = 12.sp)
    }
}
