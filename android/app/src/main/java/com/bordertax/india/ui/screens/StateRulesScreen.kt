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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bordertax.india.R
import com.bordertax.india.data.DemoData
import com.bordertax.india.data.VehicleCategory
import com.bordertax.india.ui.components.DemoBanner
import com.bordertax.india.ui.components.InfoRow
import com.bordertax.india.ui.components.SectionSubtitle
import com.bordertax.india.ui.components.SectionTitle
import com.bordertax.india.ui.theme.Navy

@Composable
fun StateRulesScreen() {
    var query by remember { mutableStateOf("") }
    val filtered = DemoData.stateTaxes.filter { it.name.contains(query, ignoreCase = true) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        DemoBanner()
        Spacer(Modifier.height(12.dp))
        SectionTitle("State Wise Tax Rules")
        SectionSubtitle("Demo per-day rates for all states. Real rates change — always confirm on the official portal.")
        OutlinedTextField(value = query, onValueChange = { query = it }, label = { Text("Search State…") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        Spacer(Modifier.height(12.dp))
        filtered.forEach { s ->
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)) {
                Column(Modifier.padding(14.dp)) {
                    Text(s.name, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Navy)
                    InfoRow("Truck / day", "₹ ${s.perDay[VehicleCategory.TRUCK]}")
                    InfoRow("Taxi / day", "₹ ${s.perDay[VehicleCategory.TAXI]}")
                    InfoRow("Bus / day", "₹ ${s.perDay[VehicleCategory.BUS]}")
                    InfoRow("Car (Sedan) / day", "₹ ${s.perDay[VehicleCategory.CAR]}")
                    Text(s.note, fontSize = 12.sp, color = Color.Gray)
                }
            }
        }
        Text("Discount (Demo, commercial vehicles): 7 days 10% • 30 days 15% • 365 days 20%  +  ₹150 checkpost fee. Private Car (Sedan): flat per-day rate, no discount / fee — e.g. Car → Maharashtra, 7 days = ₹250 × 7 = ₹1,750.", fontSize = 12.sp)
        Spacer(Modifier.height(16.dp))
        // Mockup wala monument strip, list ke neeche.
        Image(
            painter = painterResource(R.drawable.india_gate),
            contentDescription = "India Gate, New Delhi",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxWidth().height(120.dp).clip(RoundedCornerShape(12.dp))
        )
    }
}
