package com.bordertax.india.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Help
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bordertax.india.R
import com.bordertax.india.ui.components.MenuTile
import com.bordertax.india.ui.components.PrimaryButton
import com.bordertax.india.ui.theme.Navy
import com.bordertax.india.ui.theme.Orange

/**
 * Home — mockup jaisa hi: pura navy screen, headline, hero photo
 * (white SUV + India Gate + glowing India map), 6 tiles, orange
 * "Start Tax Calculator" button, footer "Safe • Secure • Trusted".
 *
 * FIX (2026-12-10, Nik phone screenshot): tall phone par content screen
 * ke aadhe me khatam ho jata tha — footer ke neeche aadhi screen khaali
 * navy dikhti thi. Ab 640dp se upar ki har dp 5 gaps me baant di jati hai
 * (headline/subtitle/hero/tiles/button ke beech spacing badhta hai), taaki
 * content screen height me distribute ho aur footer neeche ke kareeb aaye.
 * 640dp (chhoti screen) par extra 0 hota hai — layout bilkul pehle jaisa,
 * tiles ki dusri row fold ke neeche nahi jati. Layout/order/design same.
 */
@Composable
fun HomeScreen(onNavigate: (String) -> Unit) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Navy)
    ) {
        // Sirf lambi screen par extra spacing: 640dp se upar ka har dp
        // 5 gaps me baant do. 640dp par extra = 0, layout verified jaisa.
        val extra = (maxHeight - 640.dp).coerceAtLeast(0.dp)
        val gap = extra / 5
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
        Text("Travel Across India", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Text("Without Worry!", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Orange)
        Spacer(Modifier.height(8.dp + gap))
        Text(
            "Check & Calculate Border Tax for Your Vehicle in Seconds",
            fontSize = 14.sp, color = Color.White
        )
        Spacer(Modifier.height(12.dp + gap))
        // Mockup wala hero photo: white SUV, India Gate, glowing India map.
        // FIX (4-fixes audit): hero 210dp + 16dp spacers chhoti (640dp) screen
        // par tiles ki dusri row ko fold ke neeche dhakel dete the (~16dp cut).
        // Hero 170dp + tight spacers se dono tile rows pehli view me poori
        // dikhti hain. Tiles ki height kabhi fixed nahi — chunked rows content
        // height lete hain, kuch clip nahi hota.
        Image(
            painter = painterResource(R.drawable.hero),
            contentDescription = "White SUV on a highway towards India Gate under a glowing map of India",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(170.dp)
                .clip(RoundedCornerShape(16.dp))
        )
        Spacer(Modifier.height(12.dp + gap))
        // Home ki 6 tiles — CORRECTION (2026-12-10, Nik): State Rules ki tile
        // Home se HATAO, uski jagah Challan Check lagao. State Rules screen
        // delete nahi hui — wo drawer me rehti hai. Challan Check Home +
        // drawer dono me hai. Tile order: RC Search, Tax Calculator,
        // Challan Check, My Receipts, Help & Support, About Us.
        val tiles = listOf(
            Triple(Icons.Filled.DirectionsCar, "RC Search", "rc"),
            Triple(Icons.Filled.Calculate, "Tax Calculator", "calculator"),
            Triple(Icons.Filled.Warning, "Challan Check", "challan"),
            Triple(Icons.Filled.Receipt, "My Receipts", "receipts"),
            Triple(Icons.Filled.Help, "Help & Support", "help"),
            Triple(Icons.Filled.Info, "About Us", "about")
        )
        // FIX (UI test round 5, text 200%): 3-column tile me "Tax Calculator"
        // aur "My Receipts" ke lambe words beech me toot jaate the ("Calculat/or",
        // "Receipt/s") — 13sp label 2.0x par tile se chauda ho jaata hai, aur
        // Compose lamba word beech se tod deta hai. fontScale > 1.3 ho to
        // 2 columns: tile chauda hota hai, label sirf word-boundary par wrap
        // hota hai ("Tax / Calculator"). 1.0x/1.3x par mockup wale 3 columns
        // hi rehte hain (wahan sab fit hota hai — text130 se verified).
        val fontScale = LocalDensity.current.fontScale
        val columns = if (fontScale > 1.3f) 2 else 3
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            tiles.chunked(columns).forEach { rowTiles ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowTiles.forEach { (icon, label, route) ->
                        Box(Modifier.weight(1f)) { MenuTile(icon, label) { onNavigate(route) } }
                    }
                }
            }
        }
        Spacer(Modifier.height(16.dp + gap))
        PrimaryButton("Start Tax Calculator →") { onNavigate("calculator") }
        Spacer(Modifier.height(16.dp + gap))
        Text(
            "Safe • Secure • Trusted",
            fontSize = 12.sp,
            color = Color.White.copy(alpha = 0.7f),
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        }
    }
}
