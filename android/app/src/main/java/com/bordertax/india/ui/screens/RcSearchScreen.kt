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
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bordertax.india.R
import com.bordertax.india.data.DemoData
import com.bordertax.india.data.VehicleInfo
import com.bordertax.india.ui.components.DemoBanner
import com.bordertax.india.ui.components.InfoRow
import com.bordertax.india.ui.components.PrimaryButton
import com.bordertax.india.ui.components.SectionSubtitle
import com.bordertax.india.ui.components.SectionTitle
import com.bordertax.india.ui.theme.Green

@Composable
fun RcSearchScreen(
    initialRc: String = "",
    autoSearch: Boolean = false,
    onVehicleFound: (VehicleInfo) -> Unit
) {
    var rc by remember { mutableStateOf(initialRc) }
    var found by remember {
        mutableStateOf<VehicleInfo?>(
            if (autoSearch && initialRc.trim().length >= 6) DemoData.lookupVehicle(initialRc) else null
        )
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        DemoBanner()
        Spacer(Modifier.height(12.dp))
        SectionTitle("RC Number Search")
        SectionSubtitle("Enter your vehicle number to get details and calculate tax (Demo data).")
        OutlinedTextField(
            value = rc, onValueChange = { rc = it.uppercase() },
            label = { Text("e.g. GJ01AB1234") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
            singleLine = true
        )
        Spacer(Modifier.height(12.dp))
        PrimaryButton("Get Vehicle Details") {
            if (rc.trim().length >= 6) found = DemoData.lookupVehicle(rc)
        }
        Spacer(Modifier.height(8.dp))
        Text("Try demo RCs: GJ01AB1234 (Car), GJ05CT4521 (Truck), GJ01TX8890 (Taxi), GJ01BU1234 (Bus)", fontSize = 12.sp, color = Color.Gray)
        found?.let { v ->
            Spacer(Modifier.height(16.dp))
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), modifier = Modifier.fillMaxWidth()) {
                Column {
                    // Mockup wala blue sedan photo, Vehicle Information card ke upar.
                    Image(
                        painter = painterResource(R.drawable.sedan),
                        contentDescription = "Blue sedan car on a city road",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxWidth().height(150.dp)
                            .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
                    )
                    Column(Modifier.padding(16.dp)) {
                        Text("Vehicle Information", fontSize = 16.sp, color = Green)
                        InfoRow("Vehicle No.", v.rcNumber)
                        InfoRow("Vehicle Type", v.typeLabel)
                        InfoRow("Fuel Type", v.fuelType)
                        InfoRow("Seating", v.seating)
                        InfoRow("GVW", "${v.gvwKg} kg")
                        Text("Details Fetched Successfully (Demo)", color = Green)
                        Spacer(Modifier.height(12.dp))
                        PrimaryButton("Calculate Border Tax →") { onVehicleFound(v) }
                    }
                }
            }
        }
    }
}
