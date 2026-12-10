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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.bordertax.india.R
import com.bordertax.india.data.ReceiptStore
import com.bordertax.india.ui.components.DemoBanner
import com.bordertax.india.ui.components.ReceiptCard
import com.bordertax.india.ui.components.SectionSubtitle
import com.bordertax.india.ui.components.SectionTitle

@Composable
fun ReceiptsScreen() {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        DemoBanner()
        Spacer(Modifier.height(12.dp))
        SectionTitle("My Receipts")
        SectionSubtitle("Your past demo tax calculations and demo challan payments (stored on this phone only).")
        if (ReceiptStore.receipts.isEmpty()) {
            Text("No receipts yet. Calculate tax or pay a demo challan and the receipt will appear here.", color = Color.Gray)
        } else {
            ReceiptStore.receipts.forEach { r ->
                ReceiptCard(r)
                Spacer(Modifier.height(10.dp))
            }
        }
        Spacer(Modifier.height(16.dp))
        // Mockup wala highway photo, list ke neeche.
        Image(
            painter = painterResource(R.drawable.highway),
            contentDescription = "White car driving on a highway towards a city at sunset",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxWidth().height(150.dp).clip(RoundedCornerShape(12.dp))
        )
    }
}
