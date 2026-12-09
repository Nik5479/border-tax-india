package com.bordertax.india.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bordertax.india.ui.components.DemoBanner
import com.bordertax.india.ui.components.MenuTile
import com.bordertax.india.ui.components.PrimaryButton
import com.bordertax.india.ui.theme.Navy

@Composable
fun HomeScreen(onNavigate: (String) -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)
    ) {
        DemoBanner()
        Spacer(Modifier.height(16.dp))
        Column(
            modifier = Modifier.fillMaxWidth().background(Navy, RoundedCornerShape(16.dp)).padding(20.dp)
        ) {
            Text("Travel Across India", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Text("Without Worry!", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFF8A00))
            Spacer(Modifier.height(8.dp))
            Text("Check & Calculate Border Tax for Your Vehicle in Seconds", fontSize = 14.sp, color = Color.White)
            Spacer(Modifier.height(16.dp))
            PrimaryButton("Start Tax Calculator →") { onNavigate("calculator") }
        }
        Spacer(Modifier.height(16.dp))
        // Mockup ke 6 tiles, bilkul waisa hi — Challan Check hamburger (drawer) menu me hai.
        val tiles = listOf(
            Triple("🚗", "RC Search", "rc"),
            Triple("🧮", "Tax Calculator", "calculator"),
            Triple("📜", "State Rules", "rules"),
            Triple("📂", "My Receipts", "receipts"),
            Triple("❓", "Help & Support", "help"),
            Triple("ℹ️", "About Us", "about")
        )
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            modifier = Modifier.fillMaxWidth().height(230.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(tiles) { (icon, label, route) ->
                MenuTile(icon, label) { onNavigate(route) }
            }
        }
        Spacer(Modifier.height(8.dp))
        Text("Safe • Secure • Trusted  —  DEMO version", fontSize = 12.sp, color = Color.Gray)
    }
}
